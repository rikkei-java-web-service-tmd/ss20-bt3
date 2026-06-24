package com.rk.bt3.service;

import com.rk.bt3.dto.AuthRequest;
import com.rk.bt3.dto.AuthResponse;
import com.rk.bt3.model.AppUser;
import com.rk.bt3.model.UserToken;
import com.rk.bt3.repository.AppUserRepository;
import com.rk.bt3.repository.UserTokenRepository;
import com.rk.bt3.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserTokenRepository userTokenRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtService jwtService,
                                 UserTokenRepository userTokenRepository, AppUserRepository userRepository,
                                 PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userTokenRepository = userTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = jwtService.generateAccessToken(request.getUsername());
        String refreshToken = jwtService.generateRefreshToken(request.getUsername());

        // persist refresh token
        AppUser user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        UserToken token = new UserToken();
        token.setRefreshToken(refreshToken);
        token.setRevoked(false);
        token.setExpired(false);
        token.setExpiresAt(Instant.now().plus(3, ChronoUnit.DAYS));
        token.setUser(user);
        userTokenRepository.save(token);

        return new AuthResponse(accessToken, refreshToken);
    }

    public Optional<String> refresh(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) return Optional.empty();
        String username = jwtService.extractUsername(refreshToken);
        Optional<UserToken> stored = userTokenRepository.findByRefreshToken(refreshToken);
        if (stored.isEmpty()) return Optional.empty();
        UserToken tok = stored.get();
        if (tok.isRevoked() || tok.isExpired() || tok.getExpiresAt().isBefore(Instant.now())) return Optional.empty();
        // issue new access token
        String access = jwtService.generateAccessToken(username);
        return Optional.of(access);
    }

    public void logoutCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return;
        String username = auth.getName();
        AppUser user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return;
        userTokenRepository.findByUser(user).forEach(t -> {
            t.setRevoked(true);
            userTokenRepository.save(t);
        });
    }
}

