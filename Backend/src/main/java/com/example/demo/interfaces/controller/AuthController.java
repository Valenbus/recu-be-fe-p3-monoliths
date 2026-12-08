package com.example.demo.interfaces.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.service.AuthService;
import com.example.demo.interfaces.dto.LoginRequest;
import com.example.demo.interfaces.dto.TokenResponse;

import jakarta.validation.Valid;

/**
 * Endpoint de autenticación (abierto): valida credenciales y devuelve un JWT.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        return TokenResponse.builder().token(token).tipo("Bearer").build();
    }
}
