package com.example.demo.domain.model;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Un monolito colocado en un nivel de la torre con una orientación dada.
 * Expone las caras derivadas (superior/inferior/frontal/exteriores) que
 * consumen las reglas de validación.
 */
@Getter
@AllArgsConstructor
public class Colocacion {

    private final Monolito monolito;
    private final int nivel;
    private final Orientacion orientacion;

    /** Cara que queda hacia arriba (visible como "cara superior" del nivel). */
    public Cara caraSuperior() {
        return monolito.cara(orientacion.caraArriba());
    }

    /** Cara que queda hacia abajo y toca al monolito inferior. */
    public Cara caraInferior() {
        return monolito.cara(orientacion.caraAbajo());
    }

    /** Cara orientada hacia el frente. */
    public Cara caraFrontal() {
        return monolito.cara(orientacion.caraFrente());
    }

    /** Las 6 caras del anillo horizontal, visibles hacia el exterior. */
    public List<Cara> carasExteriores() {
        Posicion arriba = orientacion.caraArriba();
        Posicion abajo = orientacion.caraAbajo();
        return monolito.getCaras().entrySet().stream()
            .filter(e -> e.getKey() != arriba && e.getKey() != abajo)
            .map(Map.Entry::getValue)
            .toList();
    }
}
