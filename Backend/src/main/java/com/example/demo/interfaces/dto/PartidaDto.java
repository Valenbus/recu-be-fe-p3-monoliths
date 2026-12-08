package com.example.demo.interfaces.dto;

import java.util.List;

import com.example.demo.domain.model.EstadoPartida;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartidaDto {
    private Long id;
    private EstadoPartida estado;
    private int altura;
    /** Monolitos aún en el área de trabajo (no colocados). */
    private List<MonolitoDto> disponibles;
    /** Torre en construcción, de la base a la cima. */
    private List<ColocacionDto> torre;
}
