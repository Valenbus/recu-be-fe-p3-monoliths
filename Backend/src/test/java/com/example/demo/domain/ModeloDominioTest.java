package com.example.demo.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.EstadoPartida;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.model.Posicion;
import com.example.demo.domain.model.Torre;
import com.example.demo.domain.rules.ReglaConexion;
import com.example.demo.domain.service.MonolitoFactory;
import com.example.demo.domain.service.ValidadorMovimiento;

/**
 * Cubre los value objects y servicios de dominio en aislamiento (sin Spring):
 * geometría del prisma, invariantes de construcción y ramas de error que el
 * flujo feliz del generador/juego no ejercita.
 */
class ModeloDominioTest {

    private static final Orientacion ID = new Orientacion(Posicion.SUPERIOR, Posicion.LATERAL_1);

    /** Mapa completo con las 8 caras (necesario para firma() y para MonolitoFactory). */
    private Map<Posicion, Cara> ochoCaras() {
        Map<Posicion, Cara> caras = new EnumMap<>(Posicion.class);
        Figura[] figs = Figura.values();
        Color[] cols = Color.values();
        Posicion[] pos = Posicion.values();
        for (int i = 0; i < pos.length; i++) {
            caras.put(pos[i], Cara.de(figs[i % figs.length], cols[i % cols.length]));
        }
        return caras;
    }

    private Monolito monoCompleto(long id) {
        return Monolito.builder().id(id).orden(0).caras(ochoCaras()).build();
    }

    @Test
    void posicion_opuestaEsInvolutiva_yEsLateral() {
        for (Posicion p : Posicion.values()) {
            assertEquals(p, p.opuesta().opuesta());
        }
        assertEquals(Posicion.INFERIOR, Posicion.SUPERIOR.opuesta());
        assertEquals(Posicion.SUPERIOR, Posicion.INFERIOR.opuesta());
        assertEquals(Posicion.LATERAL_4, Posicion.LATERAL_1.opuesta());
        assertEquals(Posicion.LATERAL_5, Posicion.LATERAL_2.opuesta());
        assertEquals(Posicion.LATERAL_6, Posicion.LATERAL_3.opuesta());
        assertFalse(Posicion.SUPERIOR.esLateral());
        assertFalse(Posicion.INFERIOR.esLateral());
        assertTrue(Posicion.LATERAL_3.esLateral());
    }

    @Test
    void orientacion_validaEInvalidas() {
        assertEquals(Posicion.INFERIOR, ID.caraAbajo());
        // frente == arriba
        assertThrows(IllegalArgumentException.class,
            () -> new Orientacion(Posicion.SUPERIOR, Posicion.SUPERIOR));
        // frente == opuesta de arriba (no perpendicular)
        assertThrows(IllegalArgumentException.class,
            () -> new Orientacion(Posicion.SUPERIOR, Posicion.INFERIOR));
        // nulos
        assertThrows(IllegalArgumentException.class,
            () -> new Orientacion(null, Posicion.LATERAL_1));
        assertThrows(IllegalArgumentException.class,
            () -> new Orientacion(Posicion.SUPERIOR, null));
    }

    @Test
    void cara_validaYNulosRechazados() {
        Cara c = Cara.de(Figura.CIRCULO, Color.ROJO);
        assertEquals(Figura.CIRCULO, c.figura());
        assertEquals(Color.ROJO, c.color());
        assertThrows(IllegalArgumentException.class, () -> Cara.de(null, Color.ROJO));
        assertThrows(IllegalArgumentException.class, () -> Cara.de(Figura.CIRCULO, null));
    }

    @Test
    void monolito_accesoresYFirma() {
        Monolito m = monoCompleto(7L);
        assertEquals(8, m.todasLasCaras().size());
        assertNotNull(m.cara(Posicion.SUPERIOR));
        assertNotNull(m.firma());
        m.asignarId(42L);
        assertEquals(42L, m.getId().longValue());
        m.asignarOrden(3);
        assertEquals(3, m.getOrden());
        assertTrue(Monolito.mapaVacio().isEmpty());
    }

    @Test
    void monolitoFactory_creaConOchoCarasYRechazaIncompleto() {
        MonolitoFactory factory = new MonolitoFactory();
        Monolito m = factory.crear(5, ochoCaras());
        assertEquals(5, m.getOrden());

        Map<Posicion, Cara> siete = ochoCaras();
        siete.remove(Posicion.LATERAL_6);
        assertThrows(IllegalArgumentException.class, () -> factory.crear(0, siete));
    }

    @Test
    void torre_vaciaDevuelveNullEnBordes() {
        Torre t = new Torre();
        assertTrue(t.estaVacia());
        assertEquals(0, t.altura());
        assertNull(t.cima());
        assertNull(t.enNivel(-1));
        assertNull(t.enNivel(5));
    }

    @Test
    void partida_estadoInicialYAccesores() {
        Partida p = new Partida(List.of(monoCompleto(1L), monoCompleto(2L)));
        assertEquals(EstadoPartida.EN_CURSO, p.getEstado());
        assertFalse(p.estaCompleta());
        assertEquals(2, p.disponibles().size());
        assertNotNull(p.monolitoPorId(1L));
        assertNull(p.monolitoPorId(999L));
        p.asignarId(11L);
        assertEquals(11L, p.getId().longValue());
        p.asignarPropietario("jugador");
        assertEquals("jugador", p.getPropietario());
    }

    @Test
    void validador_constructorConReglasYGetReglas() {
        ValidadorMovimiento v = new ValidadorMovimiento(List.of(new ReglaConexion()));
        assertEquals(1, v.getReglas().size());
    }

    @Test
    void validador_esValidaDevuelveFalseAnteViolacion() {
        // Base con cara superior (CIRCULO, ROJO); la propuesta tiene cara inferior
        // (TRIANGULO, AZUL) -> figura distinta -> ReglaConexion se infringe.
        Torre torre = new Torre();
        torre.apilar(new Colocacion(monoCompleto(1L), 0, ID));
        Colocacion propuesta = new Colocacion(monoCompleto(2L), 1, ID);

        ValidadorMovimiento v = new ValidadorMovimiento();
        assertFalse(v.esValida(torre, propuesta));
    }
}
