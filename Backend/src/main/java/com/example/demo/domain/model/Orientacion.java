package com.example.demo.domain.model;

/**
 * Value Object inmutable que representa la rotación con la que un monolito se
 * coloca en la torre: qué cara física queda hacia arriba y cuál hacia el frente.
 * De ahí se derivan las caras superior/inferior/frontal necesarias para validar.
 */
public record Orientacion(Posicion caraArriba, Posicion caraFrente) {

    public Orientacion {
        if (caraArriba == null || caraFrente == null) {
            throw new IllegalArgumentException("La orientación requiere caraArriba y caraFrente");
        }
        if (caraFrente == caraArriba || caraFrente == caraArriba.opuesta()) {
            throw new IllegalArgumentException(
                "La cara del frente debe ser perpendicular a la cara de arriba");
        }
    }

    /** Posición física que, con esta orientación, queda abajo (toca al inferior). */
    public Posicion caraAbajo() {
        return caraArriba.opuesta();
    }
}
