package com.example.demo.infrastructure.persistence;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.example.demo.domain.model.Cara;
import com.example.demo.domain.model.Colocacion;
import com.example.demo.domain.model.Monolito;
import com.example.demo.domain.model.Orientacion;
import com.example.demo.domain.model.Partida;
import com.example.demo.domain.model.Posicion;
import com.example.demo.domain.model.Torre;
import com.example.demo.infrastructure.persistence.entity.CaraEmbeddable;
import com.example.demo.infrastructure.persistence.entity.ColocacionEntity;
import com.example.demo.infrastructure.persistence.entity.MonolitoEntity;
import com.example.demo.infrastructure.persistence.entity.PartidaEntity;

/**
 * Traduce entre el modelo de dominio y las entities JPA.
 *
 * Responsabilidad EXCLUSIVA de persistencia: en el sentido Dominio -> Entity usa
 * {@link ModelMapper} (mapeo de las caras vía Converter registrado en BeansConfig).
 * Este mapper NUNCA toca DTOs de presentación (de eso se ocupa el ObjectMapper).
 */
@Component
public class MapeadorPersistencia {

    private final ModelMapper modelMapper;

    public MapeadorPersistencia(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    // ---------- Dominio -> Entity (persistir) : usa ModelMapper ----------

    public PartidaEntity aEntity(Partida partida) {
        PartidaEntity entity = new PartidaEntity();
        entity.setId(partida.getId());
        entity.setEstado(partida.getEstado());
        entity.setPropietario(partida.getPropietario());

        Map<Monolito, MonolitoEntity> referencias = new IdentityHashMap<>();
        List<MonolitoEntity> monolitos = new ArrayList<>();
        for (Monolito m : partida.getMonolitos()) {
            MonolitoEntity me = monolitoAEntity(m);
            referencias.put(m, me);
            monolitos.add(me);
        }
        entity.setMonolitos(monolitos);

        List<ColocacionEntity> colocaciones = new ArrayList<>();
        for (Colocacion c : partida.getTorre().getColocaciones()) {
            ColocacionEntity ce = new ColocacionEntity();
            ce.setNivel(c.getNivel());
            ce.setCaraArriba(c.getOrientacion().caraArriba());
            ce.setCaraFrente(c.getOrientacion().caraFrente());
            ce.setMonolito(referencias.get(c.getMonolito()));
            colocaciones.add(ce);
        }
        entity.setColocaciones(colocaciones);
        return entity;
    }

    private MonolitoEntity monolitoAEntity(Monolito m) {
        MonolitoEntity me = new MonolitoEntity();
        me.setId(m.getId());
        me.setOrden(m.getOrden());
        List<CaraEmbeddable> caras = new ArrayList<>();
        for (Map.Entry<Posicion, Cara> e : m.getCaras().entrySet()) {
            // ModelMapper: VO de dominio Cara -> CaraEmbeddable (Converter en BeansConfig)
            CaraEmbeddable ce = modelMapper.map(e.getValue(), CaraEmbeddable.class);
            ce.setPosicion(e.getKey());
            caras.add(ce);
        }
        me.setCaras(caras);
        return me;
    }

    // ---------- Entity -> Dominio (reconstruir) ----------

    public Partida aDominio(PartidaEntity entity) {
        List<Monolito> monolitos = new ArrayList<>();
        Map<Long, Monolito> porId = new HashMap<>();
        for (MonolitoEntity me : entity.getMonolitos()) {
            Monolito m = monolitoADominio(me);
            monolitos.add(m);
            porId.put(m.getId(), m);
        }

        Torre torre = new Torre();
        for (ColocacionEntity ce : entity.getColocaciones()) {
            Monolito m = porId.get(ce.getMonolito().getId());
            Orientacion orientacion = new Orientacion(ce.getCaraArriba(), ce.getCaraFrente());
            torre.apilar(new Colocacion(m, ce.getNivel(), orientacion));
        }
        Partida partida = new Partida(entity.getId(), entity.getEstado(), monolitos, torre);
        partida.asignarPropietario(entity.getPropietario());
        return partida;
    }

    private Monolito monolitoADominio(MonolitoEntity me) {
        Map<Posicion, Cara> caras = new EnumMap<>(Posicion.class);
        for (CaraEmbeddable ce : me.getCaras()) {
            caras.put(ce.getPosicion(), new Cara(ce.getFigura(), ce.getColor()));
        }
        return Monolito.builder()
            .id(me.getId())
            .orden(me.getOrden())
            .caras(caras)
            .build();
    }
}
