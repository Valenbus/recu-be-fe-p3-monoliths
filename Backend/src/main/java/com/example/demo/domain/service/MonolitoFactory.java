package com.example.demo.domain.service;

import java.util.Map;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Posicion;

/**
 * Patrón GoF: Factory (Factory Method).
 * Centraliza la creación de monolitos a partir de sus 8 caras, validando la
 * completitud del prisma.
 */
public class MonolitoFactory {

    public Monolito crear(int orden, Map<Posicion, Cara> caras) {
        if (caras.size() != Posicion.values().length) {
            throw new IllegalArgumentException("Un monolito debe tener exactamente 8 caras");
        }
        return Monolito.builder()
            .orden(orden)
            .caras(caras)
            .build();
    }
}
