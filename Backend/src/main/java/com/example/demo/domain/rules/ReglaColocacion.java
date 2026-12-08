package com.example.demo.domain.rules;

import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Patrón GoF: Strategy.
 * Cada regla del juego es una estrategia de validación intercambiable.
 * {@code ValidadorMovimiento} actúa como contexto y las ejecuta a todas.
 */
public interface ReglaColocacion {

    /** Valida la colocación propuesta sobre la torre; lanza excepción si la infringe. */
    void validar(Torre torre, Colocacion propuesta);

    /** Nombre legible de la regla (para mensajes de error). */
    String nombre();
}
