package com.example.demo.domain.rules;

import com.example.demo.domain.exception.MovimientoInvalidoException;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Patrón GoF: Template Method.
 * {@link #validar(Torre, Colocacion)} es el método plantilla que fija el
 * algoritmo común (evaluar y, si no se cumple, lanzar la excepción). Las
 * subclases sólo implementan el predicado {@link #cumple(Torre, Colocacion)}.
 */
public abstract class ReglaBase implements ReglaColocacion {

    @Override
    public final void validar(Torre torre, Colocacion propuesta) {
        if (!cumple(torre, propuesta)) {
            throw new MovimientoInvalidoException(nombre(), mensajeError());
        }
    }

    /** Predicado específico de cada regla: true si la colocación es válida. */
    protected abstract boolean cumple(Torre torre, Colocacion propuesta);

    /** Mensaje a informar cuando la regla se infringe. */
    protected abstract String mensajeError();
}
