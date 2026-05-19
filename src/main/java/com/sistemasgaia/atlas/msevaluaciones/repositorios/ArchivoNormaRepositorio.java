package com.sistemasgaia.atlas.msevaluaciones.repositorios;

import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.ArchivoNorma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio JPA para la entidad {@link ArchivoNorma}.
 */
@Repository
public interface ArchivoNormaRepositorio extends JpaRepository<ArchivoNorma, UUID> {

    /**
     * Verifica si ya existe un archivo con el mismo hash para una norma dada.
     *
     * @param normaId el identificador de la norma
     * @param hashArchivo el hash SHA-256 del archivo
     * @return true si existe duplicado, false en caso contrario
     */
    boolean existsByNormaIdAndHashArchivo(UUID normaId, String hashArchivo);
}
