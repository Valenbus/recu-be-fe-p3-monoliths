package com.example.demo.domain.rules;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Regla 1 — Conexión: la cara inferior de la pieza a colocar y la cara superior
 * de la que está debajo deben tener la MISMA figura y DISTINTO color.
 */
public class ReglaConexion extends ReglaBase {

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        if (torre.estaVacia()) {
            return true; // el nivel base no se conecta con nada
        }
        Cara inferior = propuesta.caraInferior();
        Cara superiorAbajo = torre.cima().caraSuperior();
        return inferior.figura() == superiorAbajo.figura()
            && inferior.color() != superiorAbajo.color();
    }

    @Override
    protected String mensajeError() {
        return "Las caras enfrentadas deben tener la misma figura y distinto color";
    }

    @Override
    public String nombre() {
        return "CONEXION";
    }
}
