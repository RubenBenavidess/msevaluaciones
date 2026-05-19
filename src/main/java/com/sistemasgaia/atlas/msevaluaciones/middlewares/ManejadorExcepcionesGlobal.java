package com.sistemasgaia.atlas.msevaluaciones.middlewares;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Manejador global de excepciones.
 * <p>
 * Captura excepciones lanzadas desde cualquier controlador y devuelve
 * respuestas JSON estructuradas con el código de estado HTTP apropiado.
 */
@ControllerAdvice
public class ManejadorExcepcionesGlobal {

    /**
     * Maneja excepciones de argumentos inválidos o operaciones no permitidas (HTTP 400).
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, InvalidOperationException.class})
    public ResponseEntity<Map<String, Object>> manejarSolicitudIncorrecta(
            Exception excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, excepcion.getMessage(), request.getRequestURI());
    }

    /**
     * Maneja excepciones de recursos no encontrados (HTTP 404).
     */
    @ExceptionHandler({NoSuchElementException.class, jakarta.persistence.EntityNotFoundException.class})
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(
            Exception excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(HttpStatus.NOT_FOUND, excepcion.getMessage(), request.getRequestURI());
    }

    /**
     * Maneja excepciones de autenticación (HTTP 401).
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> manejarNoAutorizado(
            AuthenticationException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(
                HttpStatus.UNAUTHORIZED,
                "Se requiere autenticación para acceder a este recurso.",
                request.getRequestURI()
        );
    }

    /**
     * Maneja excepciones de acceso denegado (HTTP 403).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> manejarAccesoDenegado(
            AccessDeniedException excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(
                HttpStatus.FORBIDDEN,
                "No tiene los permisos necesarios para acceder a este recurso.",
                request.getRequestURI()
        );
    }

    /**
     * Maneja cualquier otra excepción no controlada (HTTP 500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarExcepcionGenerica(
            Exception excepcion,
            HttpServletRequest request
    ) {
        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ha ocurrido un error interno en el servidor.",
                request.getRequestURI()
        );
    }

    /**
     * Construye la respuesta JSON estructurada.
     */
    private ResponseEntity<Map<String, Object>> construirRespuesta(
            HttpStatus estado,
            String mensaje,
            String ruta
    ) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("ruta", ruta);
        cuerpo.put("marcaTemporal", LocalDateTime.now().toString());

        return new ResponseEntity<>(cuerpo, estado);
    }
}
