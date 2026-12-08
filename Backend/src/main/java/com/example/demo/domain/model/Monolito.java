package com.example.demo.domain.model;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Prisma hexagonal con 8 caras (SUPERIOR, INFERIOR y 6 laterales).
 * La combinación de sus 8 caras es única dentro de la partida.
 *
 * Patrón GoF: Builder (construcción legible de las 8 caras vía Lombok @Builder).
 */
@Getter
@Builder
@AllArgsConstructor
public class Monolito {

    private Long id;
    /** Posición en el área de trabajo tras la mezcla. */
    private int orden;
    /** Las 8 caras indexadas por su posición física. */
    private Map<Posicion, Cara> caras;

    public Cara cara(Posicion posicion) {
        return caras.get(posicion);
    }

    public Collection<Cara> todasLasCaras() {
        return caras.values();
    }

    public void asignarOrden(int orden) {
        this.orden = orden;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    /** Clave de unicidad: el conjunto ordenado de sus 8 (figura,color). */
    public String firma() {
        StringBuilder sb = new StringBuilder();
        for (Posicion p : Posicion.values()) {
            Cara c = caras.get(p);
            sb.append(p).append('=').append(c.figura()).append(':').append(c.color()).append(';');
        }
        return sb.toString();
    }

    /** Copia defensiva con un EnumMap (garantiza las 8 posiciones). */
    public static Map<Posicion, Cara> mapaVacio() {
        return new EnumMap<>(Posicion.class);
    }
}
