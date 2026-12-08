package com.example.demo.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.infrastructure.persistence.entity.UsuarioEntity;
import com.example.demo.infrastructure.persistence.jpa.UsuarioJpaRepository;

/**
 * Crea un usuario por defecto para poder autenticarse en el examen.
 * Credenciales configurables por properties (por defecto jugador / jugador123).
 */
@Component
public class SeedUsuarios implements CommandLineRunner {

    private final UsuarioJpaRepository repo;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public SeedUsuarios(UsuarioJpaRepository repo,
                        PasswordEncoder encoder,
                        @Value("${app.seed.username:jugador}") String username,
                        @Value("${app.seed.password:jugador123}") String password) {
        this.repo = repo;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!repo.existsByUsername(username)) {
            repo.save(UsuarioEntity.builder()
                .username(username)
                .password(encoder.encode(password))
                .rol("JUGADOR")
                .build());
        }
    }
}
