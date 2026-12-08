package com.example.demo.infrastructure.security;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Patrón GoF: Chain of Responsibility (eslabón en la filter chain de Spring Security).
 * Rate limiting por IP con Bucket4j para proteger el motor de backtracking de
 * ataques de denegación de servicio (DoS).
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final int capacidad;

    public RateLimitFilter(@Value("${app.rate-limit.peticiones-por-minuto:60}") int capacidad) {
        this.capacidad = capacidad;
    }

    private Bucket nuevoBucket() {
        Bandwidth limite = Bandwidth.classic(capacidad, Refill.greedy(capacidad, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limite).build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Bucket bucket = buckets.computeIfAbsent(clave(request), k -> nuevoBucket());
        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"status\":429,\"error\":\"Too Many Requests\","
                + "\"message\":\"Demasiadas peticiones, intente más tarde\"}");
        }
    }

    private String clave(HttpServletRequest request) {
        return request.getRemoteAddr();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Solo limitamos la API del juego/login, no la consola H2 ni estáticos.
        return !request.getRequestURI().startsWith("/api/");
    }
}
