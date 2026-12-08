package com.example.demo.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.demo.domain.model.Partida;
import com.example.demo.domain.repository.PartidaRepositorio;
import com.example.demo.infrastructure.persistence.entity.PartidaEntity;
import com.example.demo.infrastructure.persistence.jpa.PartidaJpaRepository;

/**
 * Patrón GoF: Adapter.
 * Adapta el {@link PartidaJpaRepository} (Spring Data JPA) al puerto de dominio
 * {@link PartidaRepositorio}, traduciendo dominio <-> entity con {@link MapeadorPersistencia}.
 */
@Repository
public class PartidaRepositorioImpl implements PartidaRepositorio {

    private final PartidaJpaRepository jpa;
    private final MapeadorPersistencia mapeador;

    public PartidaRepositorioImpl(PartidaJpaRepository jpa, MapeadorPersistencia mapeador) {
        this.jpa = jpa;
        this.mapeador = mapeador;
    }

    @Override
    public Partida guardar(Partida partida) {
        PartidaEntity entity = mapeador.aEntity(partida);
        PartidaEntity guardada = jpa.save(entity);
        return mapeador.aDominio(guardada);
    }

    @Override
    public Optional<Partida> porId(Long id) {
        return jpa.findById(id).map(mapeador::aDominio);
    }

    @Override
    public List<Partida> listarPorPropietario(String propietario) {
        return jpa.findByPropietarioOrderByIdDesc(propietario).stream()
            .map(mapeador::aDominio)
            .toList();
    }
}
