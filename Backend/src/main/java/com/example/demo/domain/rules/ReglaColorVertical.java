package com.example.demo.domain.rules;

import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Regla 2 — Límite de color vertical: en la sucesión de caras superiores,
 * ningún color puede repetirse más de dos veces consecutivas.
 */
public class ReglaColorVertical extends ReglaBase {

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        int altura = torre.altura();
        if (altura < 2) {
            return true;
        }
        Color nuevo = propuesta.caraSuperior().color();
        Color c1 = torre.enNivel(altura - 1).caraSuperior().color();
        Color c2 = torre.enNivel(altura - 2).caraSuperior().color();
        // Colocar formaría una racha de 3 iguales -> inválido
        return !(nuevo == c1 && nuevo == c2);
    }

    @Override
    protected String mensajeError() {
        return "Un color no puede repetirse más de dos veces consecutivas en las caras superiores";
    }

    @Override
    public String nombre() {
        return "COLOR_VERTICAL";
    }
}
