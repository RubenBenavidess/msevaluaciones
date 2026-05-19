package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Punto de entrada para peticiones no autenticadas (HTTP 401).
 * <p>
 * Devuelve una respuesta JSON estructurada cuando un usuario intenta acceder
 * a un recurso protegido sin proporcionar un token JWT válido.
 */
@Component
public class PuntoEntradaNoAutorizado implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", HttpStatus.UNAUTHORIZED.value());
        cuerpo.put("error", "No autorizado");
        cuerpo.put("mensaje", "Se requiere autenticación para acceder a este recurso.");
        cuerpo.put("ruta", request.getRequestURI());
        cuerpo.put("marcaTemporal", LocalDateTime.now().toString());

        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
