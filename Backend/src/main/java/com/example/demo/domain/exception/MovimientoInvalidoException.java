package com.example.demo.domain.exception;

import lombok.Getter;

/**
 * Se lanza cuando una jugada viola alguna regla del juego.
 * Lleva el nombre de la regla infringida para que la capa web lo traduzca a HTTP 422.
 */
@Getter
public class MovimientoInvalidoException extends RuntimeException {

    private final String regla;

    public MovimientoInvalidoException(String regla, String mensaje) {
        super(mensaje);
        this.regla = regla;
    }
}
