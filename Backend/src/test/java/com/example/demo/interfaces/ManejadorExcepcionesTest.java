package com.example.demo.interfaces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import com.example.demo.interfaces.exception.ManejadorExcepciones;

/**
 * Cubre en aislamiento los handlers de error que el flujo de integración no
 * dispara: 400 por argumento ilegal y 500 genérico (fallback).
 */
class ManejadorExcepcionesTest {

    private final ManejadorExcepciones handler = new ManejadorExcepciones();

    private MockHttpServletRequest req() {
        MockHttpServletRequest r = new MockHttpServletRequest();
        r.setRequestURI("/api/v1/test");
        return r;
    }

    @Test
    void handleIllegal_devuelve400() {
        var resp = handler.handleIllegal(new IllegalArgumentException("mal"), req());
        assertEquals(400, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }

    @Test
    void handleGeneral_devuelve500() {
        var resp = handler.handleGeneral(new RuntimeException("boom"), req());
        assertEquals(500, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
    }
}
