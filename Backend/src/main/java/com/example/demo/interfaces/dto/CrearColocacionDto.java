package com.example.demo.interfaces.dto;

import com.example.demo.domain.model.Posicion;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo de la jugada. El Controller lo valida con @Valid y lo descompone en un
 * {@code ColocarMonolitoCommand} de dominio antes de llamar al servicio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrearColocacionDto {

    @NotNull
    private Long monolitoId;

    @NotNull
    private Posicion caraArriba;

    @NotNull
    private Posicion caraFrente;
}
