package com.example.demo.domain.service;

import java.util.List;

import com.example.demo.domain.exception.MovimientoInvalidoException;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Torre;
import com.example.demo.domain.rules.ReglaColocacion;
import com.example.demo.domain.rules.ReglaColorVertical;
import com.example.demo.domain.rules.ReglaConexion;
import com.example.demo.domain.rules.ReglaDiversidadBloqueSeis;
import com.example.demo.domain.rules.ReglaEstrellasFrontales;
import com.example.demo.domain.rules.ReglaFiguraVertical;
import com.example.demo.domain.rules.ReglaFiltroColorMultiploCinco;
import com.example.demo.domain.rules.ReglaLimiteFrontal;

/**
 * Contexto del patrón Strategy: agrupa las reglas de colocación y las ejecuta en
 * orden. La primera regla infringida corta con {@link MovimientoInvalidoException}.
 * Es un servicio de dominio puro (sin dependencias de framework).
 */
public class ValidadorMovimiento {

    private final List<ReglaColocacion> reglas;

    public ValidadorMovimiento() {
        this.reglas = List.of(
            new ReglaConexion(),
            new ReglaColorVertical(),
            new ReglaFiguraVertical(),
            new ReglaEstrellasFrontales(),
            new ReglaDiversidadBloqueSeis(),
            new ReglaLimiteFrontal(),
            new ReglaFiltroColorMultiploCinco()
        );
    }

    /** Inyección explícita de reglas (útil para tests). */
    public ValidadorMovimiento(List<ReglaColocacion> reglas) {
        this.reglas = List.copyOf(reglas);
    }

    /** Valida la colocación contra todas las reglas; lanza excepción en la primera violación. */
    public void validar(Torre torre, Colocacion propuesta) {
        for (ReglaColocacion regla : reglas) {
            regla.validar(torre, propuesta);
        }
    }

    /** Versión sin excepción, para el generador de soluciones. */
    public boolean esValida(Torre torre, Colocacion propuesta) {
        try {
            validar(torre, propuesta);
            return true;
        } catch (MovimientoInvalidoException e) {
            return false;
        }
    }

    public List<ReglaColocacion> getReglas() {
        return reglas;
    }
}
