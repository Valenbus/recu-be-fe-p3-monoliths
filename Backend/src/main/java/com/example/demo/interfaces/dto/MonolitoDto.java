package com.example.demo.interfaces.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonolitoDto {
    private Long id;
    private int orden;
    private List<CaraDto> caras;
}
