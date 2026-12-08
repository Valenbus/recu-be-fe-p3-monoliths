package com.example.demo.interfaces.dto;

import com.example.demo.domain.model.Posicion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColocacionDto {
    private int nivel;
    private MonolitoDto monolito;
    private Posicion caraArriba;
    private Posicion caraFrente;
}
