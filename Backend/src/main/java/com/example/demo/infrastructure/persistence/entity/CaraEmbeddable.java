package com.example.demo.infrastructure.persistence.entity;

import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Posicion;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cara persistida de un monolito. Guarda la posición física para poder
 * reconstruir el mapa de caras del modelo de dominio.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaraEmbeddable {

    @Enumerated(EnumType.STRING)
    private Posicion posicion;

    @Enumerated(EnumType.STRING)
    private Figura figura;

    @Enumerated(EnumType.STRING)
    private Color color;
}
