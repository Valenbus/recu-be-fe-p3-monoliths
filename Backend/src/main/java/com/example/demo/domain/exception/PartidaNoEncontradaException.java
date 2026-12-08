package com.example.demo.domain.exception;

/**
 * Se lanza cuando se pide una partida inexistente. La capa web la traduce a HTTP 404.
 */
public class PartidaNoEncontradaException extends RuntimeException {

    public PartidaNoEncontradaException(Long id) {
        super("Partida con id " + id + " no encontrada");
    }
}
