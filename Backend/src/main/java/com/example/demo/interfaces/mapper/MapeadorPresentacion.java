package com.example.demo.interfaces.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.model.Posicion;
import com.example.demo.interfaces.dto.CaraDto;
import com.example.demo.interfaces.dto.ColocacionDto;
import com.example.demo.interfaces.dto.MonolitoDto;
import com.example.demo.interfaces.dto.PartidaDto;
import com.example.demo.interfaces.dto.PartidaResumenDto;
import tools.jackson.databind.ObjectMapper;

/**
 * Mapper de presentación: traduce el modelo de DOMINIO a DTOs de salida usando
 * estrictamente el {@link ObjectMapper} de Jackson (nunca ModelMapper). Mantiene
 * la capa de persistencia desacoplada de la de presentación.
 */
@Component
public class MapeadorPresentacion {

    private final ObjectMapper objectMapper;

    public MapeadorPresentacion(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public CaraDto aDto(Posicion posicion, Cara cara) {
        // Jackson serializa el record Cara y lo enlaza al DTO (figura, color).
        CaraDto dto = objectMapper.convertValue(cara, CaraDto.class);
        dto.setPosicion(posicion);
        return dto;
    }

    public MonolitoDto aDto(Monolito monolito) {
        List<CaraDto> caras = monolito.getCaras().entrySet().stream()
            .map(e -> aDto(e.getKey(), e.getValue()))
            .toList();
        return MonolitoDto.builder()
            .id(monolito.getId())
            .orden(monolito.getOrden())
            .caras(caras)
            .build();
    }

    public ColocacionDto aDto(Colocacion colocacion) {
        return ColocacionDto.builder()
            .nivel(colocacion.getNivel())
            .monolito(aDto(colocacion.getMonolito()))
            .caraArriba(colocacion.getOrientacion().caraArriba())
            .caraFrente(colocacion.getOrientacion().caraFrente())
            .build();
    }

    public PartidaDto aDto(Partida partida) {
        List<MonolitoDto> disponibles = partida.disponibles().stream()
            .map(this::aDto)
            .toList();
        List<ColocacionDto> torre = partida.getTorre().getColocaciones().stream()
            .map(this::aDto)
            .toList();
        return PartidaDto.builder()
            .id(partida.getId())
            .estado(partida.getEstado())
            .altura(partida.getTorre().altura())
            .disponibles(disponibles)
            .torre(torre)
            .build();
    }

    public PartidaResumenDto aResumen(Partida partida) {
        return PartidaResumenDto.builder()
            .id(partida.getId())
            .estado(partida.getEstado())
            .altura(partida.getTorre().altura())
            .build();
    }
}
