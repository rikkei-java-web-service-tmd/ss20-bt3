package com.rk.bt3.controller;

import com.rk.bt3.dto.AuthRequest;
import com.rk.bt3.dto.AuthResponse;
import com.rk.bt3.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        AuthResponse resp = authenticationService.login(request);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refresh = body.get("refreshToken");
        return authenticationService.refresh(refresh)
                .map(token -> ResponseEntity.ok(Map.of("accessToken", token)))
                .orElseGet(() -> ResponseEntity.badRequest().body(Map.of("error", "Invalid refresh token")));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authenticationService.logoutCurrentUser();
        return ResponseEntity.ok().build();
    }
}

