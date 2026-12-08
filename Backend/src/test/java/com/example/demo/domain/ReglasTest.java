package com.example.demo.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.demo.domain.exception.MovimientoInvalidoException;
import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Posicion;
import com.example.demo.domain.model.Torre;
import com.example.demo.domain.rules.ReglaColorVertical;
import com.example.demo.domain.rules.ReglaConexion;
import com.example.demo.domain.rules.ReglaDiversidadBloqueSeis;
import com.example.demo.domain.rules.ReglaEstrellasFrontales;
import com.example.demo.domain.rules.ReglaFiguraVertical;
import com.example.demo.domain.rules.ReglaFiltroColorMultiploCinco;
import com.example.demo.domain.rules.ReglaLimiteFrontal;

/**
 * Tests unitarios de las reglas de colocación, en aislamiento (patrón Strategy).
 */
class ReglasTest {

    private static final Orientacion ID = new Orientacion(Posicion.SUPERIOR, Posicion.LATERAL_1);
    private long seq = 1;

    /** Monolito con caras superior/inferior/frontal controladas; laterales cubren las 6 figuras. */
    private Monolito mono(Figura supF, Color supC, Figura infF, Color infC, Figura frenteF) {
        Map<Posicion, Cara> c = new EnumMap<>(Posicion.class);
        c.put(Posicion.SUPERIOR, Cara.de(supF, supC));
        c.put(Posicion.INFERIOR, Cara.de(infF, infC));
        c.put(Posicion.LATERAL_1, Cara.de(frenteF, Color.ROJO));
        Figura[] figs = Figura.values();
        Color[] cols = Color.values();
        Posicion[] lats = {Posicion.LATERAL_2, Posicion.LATERAL_3, Posicion.LATERAL_4,
            Posicion.LATERAL_5, Posicion.LATERAL_6};
        for (int i = 0; i < lats.length; i++) {
            c.put(lats[i], Cara.de(figs[i], cols[i]));
        }
        return Monolito.builder().id(seq++).orden(0).caras(c).build();
    }

    private Colocacion col(Torre torre, Monolito m) {
        return new Colocacion(m, torre.altura(), ID);
    }

    private Torre conCima(Figura supF, Color supC) {
        Torre t = new Torre();
        t.apilar(col(t, mono(supF, supC, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO)));
        return t;
    }

    @Test
    void conexion_mismaFiguraDistintoColor_esValida() {
        Torre t = conCima(Figura.CIRCULO, Color.ROJO);
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.VERDE, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO));
        assertDoesNotThrow(() -> new ReglaConexion().validar(t, p));
    }

    @Test
    void conexion_mismoColor_esInvalida() {
        Torre t = conCima(Figura.CIRCULO, Color.ROJO);
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.VERDE, Figura.CIRCULO, Color.ROJO, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaConexion().validar(t, p));
    }

    @Test
    void conexion_distintaFigura_esInvalida() {
        Torre t = conCima(Figura.CIRCULO, Color.ROJO);
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.VERDE, Figura.TRIANGULO, Color.AZUL, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaConexion().validar(t, p));
    }

    @Test
    void colorVertical_tresIguales_esInvalida() {
        Torre t = new Torre();
        t.apilar(col(t, mono(Figura.CIRCULO, Color.ROJO, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO)));
        t.apilar(col(t, mono(Figura.TRIANGULO, Color.ROJO, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO)));
        Colocacion p = col(t, mono(Figura.CUADRADO, Color.ROJO, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaColorVertical().validar(t, p));
    }

    @Test
    void figuraVertical_mismaFigura_esInvalida() {
        Torre t = conCima(Figura.CIRCULO, Color.ROJO);
        Colocacion p = col(t, mono(Figura.CIRCULO, Color.VERDE, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaFiguraVertical().validar(t, p));
    }

    @Test
    void estrellasFrontales_tresConsecutivas_esInvalida() {
        Torre t = new Torre();
        t.apilar(col(t, mono(Figura.CIRCULO, Color.ROJO, Figura.CIRCULO, Color.AZUL, Figura.ESTRELLA)));
        t.apilar(col(t, mono(Figura.TRIANGULO, Color.VERDE, Figura.CIRCULO, Color.AZUL, Figura.ESTRELLA)));
        Colocacion p = col(t, mono(Figura.CUADRADO, Color.AMARILLO, Figura.CIRCULO, Color.AZUL, Figura.ESTRELLA));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaEstrellasFrontales().validar(t, p));
    }

    @Test
    void limiteFrontal_cuatroFigurasConsecutivas_esInvalida() {
        Torre t = new Torre();
        // 3 niveles con CUADRADO al frente...
        for (int i = 0; i < 3; i++) {
            t.apilar(col(t, mono(Figura.CIRCULO, Color.values()[i], Figura.CIRCULO, Color.AZUL, Figura.CUADRADO)));
        }
        // ...la 4ta CUADRADO frontal consecutiva es inválida.
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.NARANJA, Figura.CIRCULO, Color.AZUL, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaLimiteFrontal().validar(t, p));
    }

    @Test
    void filtroColorMultiploCinco_colorRepetido_esInvalida() {
        Torre t = new Torre();
        Color[] cols = {Color.ROJO, Color.AZUL, Color.VERDE, Color.AMARILLO, Color.VIOLETA};
        for (int i = 0; i < 5; i++) {
            t.apilar(col(t, mono(Figura.CIRCULO, cols[i], Figura.CIRCULO, Color.NARANJA, Figura.CUADRADO)));
        }
        // altura=5 (múltiplo de 5); los 4 niveles previos usan AZUL,VERDE,AMARILLO,VIOLETA -> AZUL es inválido.
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.AZUL, Figura.CIRCULO, Color.NARANJA, Figura.CUADRADO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaFiltroColorMultiploCinco().validar(t, p));
    }

    @Test
    void diversidadBloqueSeis_faltaUnaFigura_esInvalida() {
        Torre t = new Torre();
        // 6 monolitos cuyas caras exteriores nunca muestran HEXAGONO (frente y laterales sin hexágono).
        for (int i = 0; i < 5; i++) {
            t.apilar(col(t, mono(Figura.CIRCULO, Color.values()[i], Figura.CIRCULO, Color.NARANJA, Figura.CIRCULO)));
        }
        Colocacion p = col(t, mono(Figura.TRIANGULO, Color.VIOLETA, Figura.CIRCULO, Color.NARANJA, Figura.CIRCULO));
        assertThrows(MovimientoInvalidoException.class, () -> new ReglaDiversidadBloqueSeis().validar(t, p));
    }
}
