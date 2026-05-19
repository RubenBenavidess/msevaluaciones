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
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador para peticiones autenticadas pero sin permisos suficientes (HTTP 403).
 * <p>
 * Devuelve una respuesta JSON estructurada cuando un usuario autenticado
 * intenta acceder a un recurso para el cual no tiene la autorización requerida.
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

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", HttpStatus.FORBIDDEN.value());
        cuerpo.put("error", "Acceso denegado");
        cuerpo.put("mensaje", "No tiene los permisos necesarios para acceder a este recurso.");
        cuerpo.put("ruta", request.getRequestURI());
        cuerpo.put("marcaTemporal", LocalDateTime.now().toString());

        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
