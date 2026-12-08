package com.example.demo.interfaces.dto;

import com.example.demo.domain.model.EstadoPartida;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Resumen liviano de una partida para el historial. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartidaResumenDto {
    private Long id;
    private EstadoPartida estado;
    private int altura;
}
