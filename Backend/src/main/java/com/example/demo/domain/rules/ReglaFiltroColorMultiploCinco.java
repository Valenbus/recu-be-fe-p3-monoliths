package com.example.demo.domain.rules;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;

/**
 * Regla 7 — Filtro de color en múltiplos de 5: cuando la altura de la torre es
 * múltiplo de 5, el siguiente monolito debe tener una cara superior cuyo color
 * no haya sido usado en los 4 niveles inmediatamente anteriores.
 */
public class ReglaFiltroColorMultiploCinco extends ReglaBase {

    private static final int VENTANA = 4;

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        int altura = torre.altura();
        if (altura == 0 || altura % 5 != 0) {
            return true;
        }
        Color nuevo = propuesta.caraSuperior().color();
        Set<Color> usados = EnumSet.noneOf(Color.class);
        List<Colocacion> ultimas = torre.ultimas(VENTANA);
        for (Colocacion c : ultimas) {
            usados.add(c.caraSuperior().color());
        }
        return !usados.contains(nuevo);
    }

    @Override
    protected String mensajeError() {
        return "En múltiplos de 5, el color superior no puede repetir el de los 4 niveles previos";
    }

    @Override
    public String nombre() {
        return "FILTRO_COLOR_MULTIPLO_CINCO";
    }
}
