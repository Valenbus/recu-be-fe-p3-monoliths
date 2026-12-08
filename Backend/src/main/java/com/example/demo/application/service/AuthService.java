package com.example.demo.application.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.infrastructure.persistence.entity.UsuarioEntity;
import com.example.demo.infrastructure.persistence.jpa.UsuarioJpaRepository;
import com.example.demo.infrastructure.security.JwtService;

/**
 * Caso de uso de autenticación: valida credenciales y emite un JWT.
 */
@Service
public class AuthService {

    private final UsuarioJpaRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioJpaRepository usuarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public String login(String username, String password) {
        UsuarioEntity usuario = usuarios.findByUsername(username)
            .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        if (!encoder.matches(password, usuario.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        return jwtService.generarToken(usuario.getUsername(), usuario.getRol());
    }
}
