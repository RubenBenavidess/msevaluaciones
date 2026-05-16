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
import java.util.Map;

/**
 * Punto de entrada para requests no autenticados (401).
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

        Map<String, Object> cuerpo = Map.of(
                "estado", HttpStatus.UNAUTHORIZED.value(),
                "error", "No autorizado",
                "mensaje", "Se requiere autenticación para acceder a este recurso.",
                "ruta", request.getRequestURI(),
                "marca_temporal", LocalDateTime.now().toString()
        );

        objectMapper.writeValue(response.getOutputStream(), cuerpo);
    }
}
