package com.rk.bt3.security;

import com.rk.bt3.model.AppUser;
import com.rk.bt3.repository.AppUserRepository;
import com.rk.bt3.repository.UserTokenRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AppUserRepository userRepository;
    private final UserTokenRepository userTokenRepository;

    public JwtAuthFilter(JwtService jwtService, UserDetailsService userDetailsService,
                         AppUserRepository userRepository, UserTokenRepository userTokenRepository) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.userTokenRepository = userTokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtService.extractUsername(token);
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Ensure user exists
            AppUser appUser = userRepository.findByUsername(username).orElse(null);
            if (appUser == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Check DB for active (not revoked, not expired) tokens for this user
            List<?> activeTokens = userTokenRepository.findByUserAndIsRevokedFalseAndIsExpiredFalse(appUser);
            if (activeTokens == null || activeTokens.isEmpty()) {
                // no active session tokens => reject as logged out
                filterChain.doFilter(request, response);
                return;
            }

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // Exclude auth endpoints and H2 console
        return path.startsWith("/api/inventory/auth") || path.startsWith("/h2-console");
    }
}

