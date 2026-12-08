package com.example.demo.domain.rules;

import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Regla 3 — Límite de figura vertical: dos piezas consecutivas no pueden
 * presentar la misma figura en sus caras superiores.
 */
public class ReglaFiguraVertical extends ReglaBase {

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        if (torre.estaVacia()) {
            return true;
        }
        return propuesta.caraSuperior().figura() != torre.cima().caraSuperior().figura();
    }

    @Override
    protected String mensajeError() {
        return "Dos piezas consecutivas no pueden tener la misma figura en la cara superior";
    }

    @Override
    public String nombre() {
        return "FIGURA_VERTICAL";
    }
}
