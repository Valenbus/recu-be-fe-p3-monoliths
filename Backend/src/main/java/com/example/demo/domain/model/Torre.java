package com.example.demo.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.Getter;

/**
 * La torre en construcción: pila ordenada de colocaciones (nivel 0 = base).
 */
@Getter
public class Torre {

    private final List<Colocacion> colocaciones = new ArrayList<>();

    public int altura() {
        return colocaciones.size();
    }

    public boolean estaVacia() {
        return colocaciones.isEmpty();
    }

    /** Colocación en la cima (o null si está vacía). */
    public Colocacion cima() {
        return colocaciones.isEmpty() ? null : colocaciones.get(colocaciones.size() - 1);
    }

    public Colocacion enNivel(int nivel) {
        if (nivel < 0 || nivel >= colocaciones.size()) {
            return null;
        }
        return colocaciones.get(nivel);
    }

    public void apilar(Colocacion colocacion) {
        colocaciones.add(colocacion);
    }

    /** Las últimas k colocaciones (de más abajo a más arriba), como máximo altura(). */
    public List<Colocacion> ultimas(int k) {
        int desde = Math.max(0, colocaciones.size() - k);
        return Collections.unmodifiableList(colocaciones.subList(desde, colocaciones.size()));
    }
}
