package com.example.demo.domain.repository;

import java.util.List;
import java.util.Optional;

import com.example.demo.domain.model.Partida;

/**
 * Puerto de salida (hexagonal): el dominio define la interfaz de persistencia
 * y la infraestructura la implementa (patrón Adapter en el impl).
 * Trabaja siempre con el modelo de dominio {@link Partida}, nunca con entities JPA.
 */
public interface PartidaRepositorio {

    Partida guardar(Partida partida);

    Optional<Partida> porId(Long id);

    List<Partida> listarPorPropietario(String propietario);
}
