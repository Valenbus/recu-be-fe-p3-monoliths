package com.example.demo.domain.model;

/**
 * Value Object inmutable: una cara del monolito, definida por su figura y color.
 */
public record Cara(Figura figura, Color color) {

    public Cara {
        if (figura == null || color == null) {
            throw new IllegalArgumentException("Una cara requiere figura y color no nulos");
        }
    }

    public static Cara de(Figura figura, Color color) {
        return new Cara(figura, color);
    }
}
