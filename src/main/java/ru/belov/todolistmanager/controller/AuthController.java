package ru.belov.todolistmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.auth.JwtService;
import ru.belov.todolistmanager.dto.JwtTokenResponse;
import ru.belov.todolistmanager.dto.SignInRequest;
import ru.belov.todolistmanager.service.AuthenticationService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;

    @PostMapping("/auth/login")
    public ResponseEntity<JwtTokenResponse> login(@RequestBody SignInRequest request) {
        boolean ok = authenticationService.checkPassword(request.login(), request.password());
        if (!ok) {
            throw new IllegalArgumentException("invalid credentials");
        }
        String token = jwtService.generateAccessToken(request.login());
        return ResponseEntity.ok(new JwtTokenResponse(token));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> profile() {
        return ResponseEntity.ok(Map.of("page", "profile"));
    }

    @PreAuthorize("hasAuthority('READ_PRIVILEGE')")
    @GetMapping("/docs")
    public ResponseEntity<Map<String, String>> docs() {
        return ResponseEntity.ok(Map.of("page", "docs"));
    }
}
