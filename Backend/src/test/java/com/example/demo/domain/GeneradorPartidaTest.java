package com.example.demo.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.service.GeneradorPartida;
import com.example.demo.domain.service.MonolitoFactory;
import com.example.demo.domain.service.ValidadorMovimiento;

/**
 * Verifica que el generador produce partidas con solución garantizada:
 * si {@code crear()} retorna sin excepción, internamente construyó una torre de
 * 36 niveles que pasó las 7 reglas. Además comprueba unicidad de los monolitos.
 */
class GeneradorPartidaTest {

    private GeneradorPartida generador(long semilla) {
        return new GeneradorPartida(new ValidadorMovimiento(), new MonolitoFactory(), new Random(semilla));
    }

    @Test
    void generaTreintaYSeisMonolitosUnicos() {
        // Varias semillas para ejercitar el backtracking del generador.
        for (long semilla = 1; semilla <= 3; semilla++) {
            Partida partida = generador(semilla).crear();
            assertNotNull(partida);
            assertEquals(Partida.TOTAL_MONOLITOS, partida.getMonolitos().size(),
                "una partida tiene 36 monolitos (semilla " + semilla + ")");

            Set<String> firmas = partida.getMonolitos().stream()
                .map(Monolito::firma)
                .collect(Collectors.toSet());
            assertEquals(Partida.TOTAL_MONOLITOS, firmas.size(),
                "los 36 monolitos son únicos (semilla " + semilla + ")");
        }
    }

    @Test
    void partidaNuevaEnCursoConTorreVacia() {
        Partida partida = generador(7).crear();
        assertEquals(0, partida.getTorre().altura());
        assertEquals(Partida.TOTAL_MONOLITOS, partida.disponibles().size());
    }
}
