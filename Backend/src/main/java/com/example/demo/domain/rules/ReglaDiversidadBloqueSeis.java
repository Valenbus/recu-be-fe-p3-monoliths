package com.example.demo.domain.rules;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Torre;

/**
 * Regla 5 — Diversidad en bloques de seis: todo grupo consecutivo de 6 monolitos
 * debe exhibir, entre sus caras visibles hacia el exterior, al menos una
 * aparición de cada una de las 6 figuras.
 */
public class ReglaDiversidadBloqueSeis extends ReglaBase {

    private static final int BLOQUE = 6;

    @Override
    protected boolean cumple(Torre torre, Colocacion propuesta) {
        int alturaResultante = torre.altura() + 1;
        if (alturaResultante < BLOQUE) {
            return true; // aún no hay un bloque completo de 6 que validar
        }
        List<Colocacion> ventana = new ArrayList<>(torre.ultimas(BLOQUE - 1));
        ventana.add(propuesta);

        Set<Figura> figuras = EnumSet.noneOf(Figura.class);
        for (Colocacion c : ventana) {
            for (Cara cara : c.carasExteriores()) {
                figuras.add(cara.figura());
            }
        }
        return figuras.size() == Figura.values().length;
    }

    @Override
    protected String mensajeError() {
        return "Cada bloque de 6 niveles debe mostrar las 6 figuras en sus caras exteriores";
    }

    @Override
    public String nombre() {
        return "DIVERSIDAD_BLOQUE_SEIS";
    }
}
