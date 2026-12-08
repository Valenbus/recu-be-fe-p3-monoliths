package com.example.demo.domain.model;

/**
 * Posición física de una cara dentro del prisma hexagonal:
 * dos tapas (SUPERIOR / INFERIOR) y seis caras laterales.
 */
public enum Posicion {
    SUPERIOR,
    INFERIOR,
    LATERAL_1,
    LATERAL_2,
    LATERAL_3,
    LATERAL_4,
    LATERAL_5,
    LATERAL_6;

    /**
     * Cara diametralmente opuesta. Al colocar un monolito con una cara "arriba",
     * la opuesta queda "abajo" (toca al monolito inferior).
     * SUPERIOR↔INFERIOR y LATERAL_i↔LATERAL_(i+3).
     */
    public Posicion opuesta() {
        return switch (this) {
            case SUPERIOR -> INFERIOR;
            case INFERIOR -> SUPERIOR;
            case LATERAL_1 -> LATERAL_4;
            case LATERAL_2 -> LATERAL_5;
            case LATERAL_3 -> LATERAL_6;
            case LATERAL_4 -> LATERAL_1;
            case LATERAL_5 -> LATERAL_2;
            case LATERAL_6 -> LATERAL_3;
        };
    }

    public boolean esLateral() {
        return this != SUPERIOR && this != INFERIOR;
    }
}
