package com.example.demo.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.domain.command.ColocarMonolitoCommand;
import com.example.demo.domain.exception.MovimientoInvalidoException;
import com.example.demo.domain.exception.PartidaNoEncontradaException;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.EstadoPartida;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.repository.PartidaRepositorio;
import com.example.demo.domain.service.GeneradorPartida;
import com.example.demo.domain.service.ValidadorMovimiento;

/**
 * Patrón GoF: Facade.
 * Punto de entrada de los casos de uso del juego: unifica generación, validación
 * y persistencia. Trabaja SÓLO con conceptos de dominio; la traducción desde/hacia
 * la capa de presentación ocurre fuera (en el Controller).
 */
@Service
@Transactional(readOnly = true)
public class PartidaService {

    private final GeneradorPartida generador;
    private final ValidadorMovimiento validador;
    private final PartidaRepositorio repositorio;

    public PartidaService(GeneradorPartida generador,
                          ValidadorMovimiento validador,
                          PartidaRepositorio repositorio) {
        this.generador = generador;
        this.validador = validador;
        this.repositorio = repositorio;
    }

    @Transactional
    public Partida crearPartida(String propietario) {
        Partida partida = generador.crear();
        partida.asignarPropietario(propietario);
        return repositorio.guardar(partida);
    }

    /** Historial: partidas del jugador, de la más nueva a la más vieja. */
    public List<Partida> listar(String propietario) {
        return repositorio.listarPorPropietario(propietario);
    }

    public Partida obtenerPartida(Long id, String propietario) {
        Partida partida = repositorio.porId(id)
            .orElseThrow(() -> new PartidaNoEncontradaException(id));
        verificarPropiedad(partida, propietario, id);
        return partida;
    }

    /**
     * Ejecuta una jugada (patrón Command). Valida contra las 10 reglas; si alguna
     * se infringe lanza {@link MovimientoInvalidoException}. Si con la jugada se
     * completan los 36 niveles, marca la partida como ganada.
     */
    @Transactional
    public Partida ejecutar(Long partidaId, String propietario, ColocarMonolitoCommand command) {
        Partida partida = repositorio.porId(partidaId)
            .orElseThrow(() -> new PartidaNoEncontradaException(partidaId));
        verificarPropiedad(partida, propietario, partidaId);

        if (partida.getEstado() == EstadoPartida.GANADA) {
            throw new MovimientoInvalidoException("PARTIDA_FINALIZADA",
                "La partida ya fue ganada");
        }

        Monolito monolito = partida.monolitoPorId(command.monolitoId());
        if (monolito == null) {
            throw new MovimientoInvalidoException("MONOLITO_INEXISTENTE",
                "El monolito " + command.monolitoId() + " no pertenece a la partida");
        }
        if (partida.idsColocados().contains(command.monolitoId())) {
            throw new MovimientoInvalidoException("MONOLITO_YA_COLOCADO",
                "El monolito " + command.monolitoId() + " ya está en la torre");
        }

        Orientacion orientacion = new Orientacion(command.caraArriba(), command.caraFrente());
        Colocacion colocacion = new Colocacion(
            monolito, partida.getTorre().altura(), orientacion);

        validador.validar(partida.getTorre(), colocacion);

        partida.colocar(colocacion);
        if (partida.estaCompleta()) {
            partida.marcarGanada();
        }
        return repositorio.guardar(partida);
    }

    /** Impide que un usuario acceda a partidas de otro (responde 404 para no revelar existencia). */
    private void verificarPropiedad(Partida partida, String propietario, Long id) {
        // Deny-by-default: una partida sin propietario o de otro usuario responde 404.
        if (partida.getPropietario() == null || !partida.getPropietario().equals(propietario)) {
            throw new PartidaNoEncontradaException(id);
        }
    }
}
