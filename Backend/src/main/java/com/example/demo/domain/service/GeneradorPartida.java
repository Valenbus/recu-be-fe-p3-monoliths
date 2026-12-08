package com.example.demo.domain.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Color;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Figura;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.model.Posicion;
import com.example.demo.domain.model.Torre;

/**
 * Patrón GoF: Factory Method — {@link #crear()} produce una {@link Partida}.
 *
 * Estrategia "construir la solución y mezclar": se arma nivel por nivel una torre
 * de 36 monolitos que respeta las 7 reglas (validadas por {@link ValidadorMovimiento}),
 * garantizando por construcción que la partida tiene solución. Luego los monolitos
 * se mezclan para presentarlos en el área de trabajo.
 *
 * La construcción usa elección local guiada (con respaldo de backtracking) para que
 * cada nivel sea casi siempre válido al primer intento.
 */
public class GeneradorPartida {

    /** Orientación de la solución: cara física SUPERIOR arriba, LATERAL_1 al frente. */
    private static final Orientacion IDENTIDAD = new Orientacion(Posicion.SUPERIOR, Posicion.LATERAL_1);
    private static final Posicion[] LATERALES = {
        Posicion.LATERAL_1, Posicion.LATERAL_2, Posicion.LATERAL_3,
        Posicion.LATERAL_4, Posicion.LATERAL_5, Posicion.LATERAL_6
    };
    /** Figuras admisibles en la cara superior (las 6 disponibles). */
    private static final List<Figura> FIGURAS_SUPERIOR = List.of(Figura.values());

    private final ValidadorMovimiento validador;
    private final MonolitoFactory factory;
    private final Random random;

    public GeneradorPartida(ValidadorMovimiento validador, MonolitoFactory factory, Random random) {
        this.validador = validador;
        this.factory = factory;
        this.random = random;
    }

    public Partida crear() {
        List<Monolito> solucion = construirSolucion();
        List<Monolito> mezclados = new ArrayList<>(solucion);
        Collections.shuffle(mezclados, random);
        for (int i = 0; i < mezclados.size(); i++) {
            mezclados.get(i).asignarOrden(i);
        }
        return new Partida(mezclados);
    }

    private List<Monolito> construirSolucion() {
        Torre torre = new Torre();
        List<Monolito> piezas = new ArrayList<>();
        Set<String> firmas = new HashSet<>();
        int backtracks = 0;

        while (torre.altura() < Partida.TOTAL_MONOLITOS) {
            Monolito pieza = generarPiezaValida(torre, firmas);
            if (pieza == null) {
                if (piezas.isEmpty() || ++backtracks > 200_000) {
                    throw new IllegalStateException("No se pudo generar una partida con solución");
                }
                Monolito ultima = piezas.remove(piezas.size() - 1);
                firmas.remove(ultima.firma());
                List<Colocacion> cols = torre.getColocaciones();
                cols.remove(cols.size() - 1);
                continue;
            }
            torre.apilar(new Colocacion(pieza, torre.altura(), IDENTIDAD));
            piezas.add(pieza);
            firmas.add(pieza.firma());
        }
        return piezas;
    }

    private Monolito generarPiezaValida(Torre torre, Set<String> firmas) {
        for (int intento = 0; intento < 300; intento++) {
            Map<Posicion, Cara> caras = intentarCaras(torre);
            if (caras == null) {
                continue;
            }
            Monolito m = factory.crear(0, caras);
            if (firmas.contains(m.firma())) {
                continue;
            }
            Colocacion c = new Colocacion(m, torre.altura(), IDENTIDAD);
            if (validador.esValida(torre, c)) {
                return m;
            }
        }
        return null;
    }

    private Map<Posicion, Cara> intentarCaras(Torre torre) {
        Map<Posicion, Cara> caras = new EnumMap<>(Posicion.class);

        Figura figSuperior = elegirFiguraSuperior(torre);
        Color colSuperior = elegirColorSuperior(torre, figSuperior);
        if (colSuperior == null) {
            return null;
        }
        caras.put(Posicion.SUPERIOR, new Cara(figSuperior, colSuperior));
        caras.put(Posicion.INFERIOR, elegirInferior(torre));

        List<Figura> frontales = permutacionConFrenteValido(torre);
        for (int i = 0; i < LATERALES.length; i++) {
            caras.put(LATERALES[i], new Cara(frontales.get(i), colorAleatorio()));
        }
        return caras;
    }

    private Figura elegirFiguraSuperior(Torre torre) {
        List<Figura> candidatas = new ArrayList<>(FIGURAS_SUPERIOR);
        if (!torre.estaVacia()) {
            candidatas.remove(torre.cima().caraSuperior().figura()); // regla 3
        }
        return candidatas.get(random.nextInt(candidatas.size()));
    }

    private Color elegirColorSuperior(Torre torre, Figura figSuperior) {
        Set<Color> prohibidos = EnumSet.noneOf(Color.class);
        int altura = torre.altura();
        // Regla 2: evitar racha de 3 colores iguales
        if (altura >= 2) {
            Color c1 = torre.enNivel(altura - 1).caraSuperior().color();
            Color c2 = torre.enNivel(altura - 2).caraSuperior().color();
            if (c1 == c2) {
                prohibidos.add(c1);
            }
        }
        // Regla 7: en múltiplos de 5, excluir los colores de los 4 niveles previos
        if (altura > 0 && altura % 5 == 0) {
            for (Colocacion c : torre.ultimas(4)) {
                prohibidos.add(c.caraSuperior().color());
            }
        }
        List<Color> candidatos = new ArrayList<>();
        for (Color c : Color.values()) {
            if (!prohibidos.contains(c)) {
                candidatos.add(c);
            }
        }
        if (candidatos.isEmpty()) {
            return null;
        }
        return candidatos.get(random.nextInt(candidatos.size()));
    }

    private Cara elegirInferior(Torre torre) {
        if (torre.estaVacia()) {
            return new Cara(figuraAleatoria(), colorAleatorio());
        }
        Cara superiorAbajo = torre.cima().caraSuperior();
        // Regla 1: misma figura, distinto color
        Color color;
        do {
            color = colorAleatorio();
        } while (color == superiorAbajo.color());
        return new Cara(superiorAbajo.figura(), color);
    }

    /** Permutación de las 6 figuras con la del frente (índice 0 = LATERAL_1) admisible. */
    private List<Figura> permutacionConFrenteValido(Torre torre) {
        List<Figura> figuras = new ArrayList<>(List.of(Figura.values()));
        Collections.shuffle(figuras, random);

        Set<Figura> prohibidasFrente = figurasFrontalesProhibidas(torre);
        if (prohibidasFrente.contains(figuras.get(0))) {
            for (int i = 1; i < figuras.size(); i++) {
                if (!prohibidasFrente.contains(figuras.get(i))) {
                    Collections.swap(figuras, 0, i);
                    break;
                }
            }
        }
        return figuras;
    }

    private Set<Figura> figurasFrontalesProhibidas(Torre torre) {
        Set<Figura> prohibidas = EnumSet.noneOf(Figura.class);
        int altura = torre.altura();
        // Regla 4: no una tercera estrella frontal consecutiva
        if (altura >= 2
            && torre.enNivel(altura - 1).caraFrontal().figura() == Figura.ESTRELLA
            && torre.enNivel(altura - 2).caraFrontal().figura() == Figura.ESTRELLA) {
            prohibidas.add(Figura.ESTRELLA);
        }
        // Regla 6: no una cuarta figura frontal consecutiva
        if (altura >= 3) {
            Figura f1 = torre.enNivel(altura - 1).caraFrontal().figura();
            Figura f2 = torre.enNivel(altura - 2).caraFrontal().figura();
            Figura f3 = torre.enNivel(altura - 3).caraFrontal().figura();
            if (f1 == f2 && f2 == f3) {
                prohibidas.add(f1);
            }
        }
        return prohibidas;
    }

    private Figura figuraAleatoria() {
        Figura[] valores = Figura.values();
        return valores[random.nextInt(valores.length)];
    }

    private Color colorAleatorio() {
        Color[] valores = Color.values();
        return valores[random.nextInt(valores.length)];
    }
}
