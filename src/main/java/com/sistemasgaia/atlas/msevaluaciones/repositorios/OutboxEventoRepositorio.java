package com.sistemasgaia.atlas.msevaluaciones.repositorios;

import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoOutboxEvento;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.OutboxEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio JPA para la entidad {@link OutboxEvento}.
 */
@Repository
public interface OutboxEventoRepositorio extends JpaRepository<OutboxEvento, UUID> {

    /**
     * Obtiene los eventos pendientes ordenados por fecha de creación ascendente.
     *
     * @param estado el estado a filtrar (generalmente PENDIENTE)
     * @return lista de eventos pendientes ordenados
     */
    List<OutboxEvento> findTop10ByEstadoOrderByCreadoElAsc(EstadoOutboxEvento estado);
}
