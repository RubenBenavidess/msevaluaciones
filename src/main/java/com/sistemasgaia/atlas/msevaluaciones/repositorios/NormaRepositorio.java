package com.sistemasgaia.atlas.msevaluaciones.repositorios;

import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.Norma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio JPA para la entidad {@link Norma}.
 */
@Repository
public interface NormaRepositorio extends JpaRepository<Norma, UUID> {
}
