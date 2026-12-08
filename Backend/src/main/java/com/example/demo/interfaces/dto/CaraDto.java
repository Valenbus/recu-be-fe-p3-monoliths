package com.example.demo.interfaces.dto;

import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Posicion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaraDto {
    private Posicion posicion;
    private Figura figura;
    private Color color;
}
