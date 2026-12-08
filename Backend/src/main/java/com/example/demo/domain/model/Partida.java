package com.example.demo.domain.model;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.Getter;

/**
 * Raíz del agregado: una partida con sus 36 monolitos y la torre en construcción.
 */
@Getter
public class Partida {

    public static final int TOTAL_MONOLITOS = 36;

    private Long id;
    private EstadoPartida estado;
    /** Username del jugador dueño de la partida (para historial y control de acceso). */
    private String propietario;
    private final List<Monolito> monolitos;
    private final Torre torre;

    public Partida(Long id, EstadoPartida estado, List<Monolito> monolitos, Torre torre) {
        this.id = id;
        this.estado = estado;
        this.monolitos = monolitos;
        this.torre = torre;
    }

    public Partida(List<Monolito> monolitos) {
        this(null, EstadoPartida.EN_CURSO, monolitos, new Torre());
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public void asignarPropietario(String propietario) {
        this.propietario = propietario;
    }

    public Monolito monolitoPorId(Long monolitoId) {
        return monolitos.stream()
            .filter(m -> m.getId() != null && m.getId().equals(monolitoId))
            .findFirst()
            .orElse(null);
    }

    /** Ids de monolitos ya colocados en la torre. */
    public Set<Long> idsColocados() {
        return torre.getColocaciones().stream()
            .map(c -> c.getMonolito().getId())
            .collect(Collectors.toSet());
    }

    /** Monolitos que siguen en el área de trabajo (no colocados). */
    public List<Monolito> disponibles() {
        Set<Long> colocados = idsColocados();
        return monolitos.stream()
            .filter(m -> !colocados.contains(m.getId()))
            .collect(Collectors.toList());
    }

    public void colocar(Colocacion colocacion) {
        torre.apilar(colocacion);
    }

    public boolean estaCompleta() {
        return torre.altura() == TOTAL_MONOLITOS;
    }

    public void marcarGanada() {
        this.estado = EstadoPartida.GANADA;
    }
}
