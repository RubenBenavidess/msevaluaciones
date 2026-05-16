package com.sistemasgaia.atlas.msevaluaciones.controladores;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador de normas.
 * Todos los endpoints requieren el rol GESTOR_NORMA y la política CARGAR_NORMAS.
 */
@RestController
@RequestMapping("/api/normas")
public class NormasControlador {

    /**
     * Crea una nueva norma en el sistema.
     * Requiere rol gestor_norma y política cargar_normas.
     */
    @PostMapping
    @PreAuthorize("hasRole('GESTOR_NORMA') and hasAuthority('POLITICA_CARGAR_NORMAS')")
    public ResponseEntity<Map<String, Object>> crearNorma(Authentication autenticacion) {
        // TODO: Implementar lógica de creación de norma
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mensaje", "Norma creada exitosamente.",
                "usuario", autenticacion.getName()
        ));
    }

    /**
     * Carga un archivo asociado a una norma existente.
     * Requiere rol gestor_norma y política cargar_normas.
     */
    @PostMapping("/{normaId}/archivos")
    @PreAuthorize("hasRole('GESTOR_NORMA') and hasAuthority('POLITICA_CARGAR_NORMAS')")
    public ResponseEntity<Map<String, Object>> cargarArchivoANorma(Authentication autenticacion) {
        // TODO: Implementar lógica de carga de archivo
        return ResponseEntity.ok(Map.of(
                "mensaje", "Archivo cargado exitosamente a la norma.",
                "usuario", autenticacion.getName()
        ));
    }
}
