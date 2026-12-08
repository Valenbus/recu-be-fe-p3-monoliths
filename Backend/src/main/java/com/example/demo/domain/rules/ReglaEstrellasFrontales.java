package com.example.demo.domain.rules;

import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Torre;

/**
 * Regla 4 — Estrellas frontales: no pueden existir tres niveles consecutivos
 * cuyas caras frontales muestren una estrella.
 */
public class ReglaEstrellasFrontales extends ReglaBase {

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        int altura = torre.altura();
        if (altura < 2) {
            return true;
        }
        boolean actual = propuesta.caraFrontal().figura() == Figura.ESTRELLA;
        boolean debajo1 = torre.enNivel(altura - 1).caraFrontal().figura() == Figura.ESTRELLA;
        boolean debajo2 = torre.enNivel(altura - 2).caraFrontal().figura() == Figura.ESTRELLA;
        return !(actual && debajo1 && debajo2);
    }

    @Override
    protected String mensajeError() {
        return "No se permiten tres estrellas consecutivas en las caras frontales";
    }

    @Override
    public String nombre() {
        return "ESTRELLAS_FRONTALES";
    }
}
