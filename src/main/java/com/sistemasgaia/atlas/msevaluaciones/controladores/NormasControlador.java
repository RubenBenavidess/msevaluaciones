package com.sistemasgaia.atlas.msevaluaciones.controladores;

import com.sistemasgaia.atlas.msevaluaciones.dtos.CargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.CreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.servicios.IServicioNormas;
import com.sistemasgaia.atlas.msevaluaciones.servicios.ServicioNormas;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controlador REST para la gestión de normas.
 * <p>
 * Expone endpoints para crear normas, cargar archivos PDF asociados y consultar normas existentes.
 * Todos los endpoints requieren autenticación JWT.
 * <p>
 * Las operaciones en MinIO se ejecutan post-commit de la transacción JPA desde el servicio,
 * para evitar recursos externos huérfanos en caso de rollback.
 */
@RestController
@RequestMapping("/api/normas")
public class NormasControlador {

    private final IServicioNormas servicioNormas;
    private final ServicioNormas servicioNormasImpl;

    public NormasControlador(IServicioNormas servicioNormas, ServicioNormas servicioNormasImpl) {
        this.servicioNormas = servicioNormas;
        this.servicioNormasImpl = servicioNormasImpl;
    }

    /**
     * Crea una nueva norma en el sistema.
     * Requiere la política POLITICA_CARGAR_NORMAS.
     *
     * @param normaDTO datos de la norma a crear
     * @return respuesta con el ID de la norma creada y marca temporal
     */
    @PostMapping("/crear")
    @PreAuthorize("hasAuthority('POLITICA_CARGAR_NORMAS')")
    public ResponseEntity<RespuestaCreacionNormaDTO> crear(
            @Valid @RequestBody CreacionNormaDTO normaDTO
    ) {
        RespuestaCreacionNormaDTO resultado = servicioNormas.crearNorma(normaDTO);

        // Crear bucket en MinIO post-commit (fuera de la transacción JPA)
        servicioNormasImpl.crearBucketMinioPostCommit(normaDTO.getNombreColeccion());

        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    /**
     * Carga un archivo PDF asociado a una norma existente.
     * Requiere la política POLITICA_CARGAR_ARCHIVO_A_NORMA.
     *
     * @param id el UUID de la norma destino
     * @param cargaDTO datos del archivo a cargar (multipart/form-data)
     * @return respuesta con el ID de la norma y marca temporal
     */
    @PostMapping(value = "/{id}/archivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('POLITICA_CARGAR_ARCHIVO_A_NORMA')")
    public ResponseEntity<RespuestaCargaArchivoANormaDTO> cargarArchivo(
            @PathVariable UUID id,
            @ModelAttribute CargaArchivoANormaDTO cargaDTO
    ) {
        RespuestaCargaArchivoANormaDTO resultado = servicioNormas.cargarArchivoANorma(id, cargaDTO);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Obtiene una norma por su identificador único.
     * Requiere autenticación (cualquier usuario autenticado).
     *
     * @param id el UUID de la norma
     * @return los datos básicos de la norma solicitada
     */
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCreacionNormaDTO> obtenerPorId(@PathVariable UUID id) {
        RespuestaCreacionNormaDTO resultado = servicioNormas.obtenerNormaPorId(id);
        return ResponseEntity.ok(resultado);
    }
}
