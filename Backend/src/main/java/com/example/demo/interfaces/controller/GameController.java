package com.example.demo.interfaces.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.service.PartidaService;
import com.example.demo.domain.command.ColocarMonolitoCommand;
import com.example.demo.domain.model.EstadoPartida;
import com.example.demo.domain.model.Partida;
import com.example.demo.interfaces.dto.CrearColocacionDto;
import com.example.demo.interfaces.dto.MonolitoDto;
import com.example.demo.interfaces.dto.PartidaDto;
import com.example.demo.interfaces.dto.PartidaResumenDto;
import com.example.demo.interfaces.dto.ResultadoJugadaDto;
import com.example.demo.interfaces.mapper.MapeadorPresentacion;

import jakarta.validation.Valid;

/**
 * API REST del juego. El controller sólo hace HTTP: recibe/valida DTOs, los
 * descompone en conceptos de dominio (Command) y devuelve DTOs mapeados con
 * el ObjectMapper. El usuario se obtiene del JWT (subject).
 */
@RestController
@RequestMapping("/api/v1/games")
public class GameController {

    private final PartidaService service;
    private final MapeadorPresentacion mapper;

    public GameController(PartidaService service, MapeadorPresentacion mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PartidaDto> crear(@AuthenticationPrincipal Jwt jwt) {
        Partida partida = service.crearPartida(jwt.getSubject());
        PartidaDto dto = mapper.aDto(partida);
        return ResponseEntity
            .created(URI.create("/api/v1/games/" + dto.getId()))
            .body(dto);
    }

    /** Historial de partidas del usuario autenticado. */
    @GetMapping
    public List<PartidaResumenDto> historial(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(jwt.getSubject()).stream()
            .map(mapper::aResumen)
            .toList();
    }

    @GetMapping("/{id}")
    public PartidaDto obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return mapper.aDto(service.obtenerPartida(id, jwt.getSubject()));
    }

    @GetMapping("/{id}/monoliths")
    public List<MonolitoDto> disponibles(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return mapper.aDto(service.obtenerPartida(id, jwt.getSubject())).getDisponibles();
    }

    @PostMapping("/{id}/placements")
    public ResponseEntity<ResultadoJugadaDto> colocar(@PathVariable Long id,
                                                      @Valid @RequestBody CrearColocacionDto dto,
                                                      @AuthenticationPrincipal Jwt jwt) {
        // Descomposición del DTO en un Command de dominio (patrón GoF: Command).
        ColocarMonolitoCommand command = new ColocarMonolitoCommand(
            dto.getMonolitoId(),
            dto.getCaraArriba(),
            dto.getCaraFrente());

        Partida actualizada = service.ejecutar(id, jwt.getSubject(), command);

        ResultadoJugadaDto resultado = ResultadoJugadaDto.builder()
            .valida(true)
            .ganada(actualizada.getEstado() == EstadoPartida.GANADA)
            .partida(mapper.aDto(actualizada))
            .build();
        return ResponseEntity.ok(resultado);
    }
}
