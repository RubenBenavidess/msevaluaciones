package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Manejador para requests autenticados pero sin permisos suficientes (403).
 */
@Component
public class ManejadorAccesoDenegado implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> cuerpo = Map.of(
                "estado", HttpStatus.FORBIDDEN.value(),
                "error", "Acceso denegado",
                "mensaje", "No tiene los permisos necesarios para acceder a este recurso.",
                "ruta", request.getRequestURI(),
                "marca_temporal", LocalDateTime.now().toString()
        );

        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
