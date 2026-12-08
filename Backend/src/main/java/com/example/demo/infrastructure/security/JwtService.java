package com.example.demo.infrastructure.security;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Emite JWT firmados (HS256) para el flujo de login auto-emitido.
 */
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long duracionMinutos;

    public JwtService(JwtEncoder encoder,
                      @Value("${app.jwt.duracion-minutos:120}") long duracionMinutos) {
        this.encoder = encoder;
        this.duracionMinutos = duracionMinutos;
    }

    public String generarToken(String username, String rol) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("monolitos-cromaticos")
            .issuedAt(ahora)
            .expiresAt(ahora.plus(Duration.ofMinutes(duracionMinutos)))
            .subject(username)
            .claim("rol", rol)
            .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
