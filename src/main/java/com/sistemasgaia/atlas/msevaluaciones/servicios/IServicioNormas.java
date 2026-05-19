package com.sistemasgaia.atlas.msevaluaciones.servicios;

import com.sistemasgaia.atlas.msevaluaciones.dtos.CargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.CreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.Norma;

import java.util.List;
import java.util.UUID;

/**
 * Contrato de servicio para la gestión de normas.
 */
public interface IServicioNormas {

    /**
     * Obtiene todas las normas registradas en el sistema.
     *
     * @return lista de DTOs de respuesta
     */
    List<RespuestaCreacionNormaDTO> obtenerTodasLasNormas();

    /**
     * Obtiene una norma por su identificador único.
     *
     * @param id el UUID de la norma
     * @return DTO de respuesta con los datos básicos de la norma
     */
    RespuestaCreacionNormaDTO obtenerNormaPorId(UUID id);

    /**
     * Crea una nueva norma en el sistema, incluyendo su bucket en MinIO.
     *
     * @param normaDTO datos de la norma a crear
     * @return DTO de respuesta con el ID generado
     */
    RespuestaCreacionNormaDTO crearNorma(CreacionNormaDTO normaDTO);

    /**
     * Carga un archivo PDF a una norma existente y lo almacena en MinIO.
     *
     * @param idNorma el UUID de la norma destino
     * @param cargaDTO datos del archivo a cargar
     * @return DTO de respuesta con el ID de la norma
     */
    RespuestaCargaArchivoANormaDTO cargarArchivoANorma(UUID idNorma, CargaArchivoANormaDTO cargaDTO);

    /**
     * Obtiene una norma completa con todas sus relaciones cargadas.
     *
     * @param id el UUID de la norma
     * @return la entidad {@link Norma} completa
     */
    Norma obtenerNormaPorIdCompleta(UUID id);
}
