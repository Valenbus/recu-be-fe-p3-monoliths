package com.example.demo.domain.command;

import com.example.demo.domain.model.Posicion;

/**
 * Patrón GoF: Command.
 * Encapsula una jugada como objeto de dominio. El Controller lo arma a partir
 * del DTO validado y {@code PartidaService} lo ejecuta, manteniendo al servicio
 * desacoplado de la capa de presentación.
 */
public record ColocarMonolitoCommand(
    Long monolitoId,
    Posicion caraArriba,
    Posicion caraFrente
) {}
