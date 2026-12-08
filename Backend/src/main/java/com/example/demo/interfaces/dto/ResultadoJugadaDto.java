package com.example.demo.interfaces.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoJugadaDto {
    /** La jugada fue aceptada (las jugadas inválidas devuelven 422, no este DTO). */
    @Builder.Default
    private boolean valida = true;
    private boolean ganada;
    private PartidaDto partida;
}
