package com.example.demo.domain.rules;

import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Torre;

/**
 * Regla 6 — Límite frontal consecutivo: ninguna figura puede aparecer cuatro
 * veces consecutivas sobre las caras frontales de la construcción.
 */
public class ReglaLimiteFrontal extends ReglaBase {

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        int altura = torre.altura();
        if (altura < 3) {
            return true;
        }
        Figura f = propuesta.caraFrontal().figura();
        Figura f1 = torre.enNivel(altura - 1).caraFrontal().figura();
        Figura f2 = torre.enNivel(altura - 2).caraFrontal().figura();
        Figura f3 = torre.enNivel(altura - 3).caraFrontal().figura();
        // Colocar formaría 4 figuras frontales iguales consecutivas -> inválido
        return !(f == f1 && f == f2 && f == f3);
    }

    @Override
    protected String mensajeError() {
        return "Una figura no puede aparecer cuatro veces consecutivas en las caras frontales";
    }

    @Override
    public String nombre() {
        return "LIMITE_FRONTAL";
    }
}
