package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtro que intercepta cada petición HTTP, extrae el JWT del encabezado Authorization,
 * lo valida con la clave pública RSA y establece el contexto de seguridad
 * con las authorities derivadas del rol y las políticas del usuario.
 * <p>
 * El token es emitido por el microservicio de autenticación (.NET) y contiene:
 * - sub: ID del usuario (UUID)
 * - rol: rol del usuario (ej. GESTOR_NORMA, CONSULTOR, ADMIN, ANALISYA)
 * - politicas: lista de políticas asignadas (ej. CARGAR_NORMAS, CARGAR_ARCHIVO_A_NORMA)
 */
@Component
public class FiltroJwt extends OncePerRequestFilter {

    private final ProveedorJwt proveedorJwt;

    public FiltroJwt(ProveedorJwt proveedorJwt) {
        this.proveedorJwt = proveedorJwt;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String encabezadoAuth = request.getHeader("Authorization");

        if (encabezadoAuth == null || !encabezadoAuth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = encabezadoAuth.substring(7);

        if (!proveedorJwt.esTokenValido(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims = proveedorJwt.validarToken(token);
        String idUsuario = proveedorJwt.extraerIdUsuario(claims);
        String rol = proveedorJwt.extraerRol(claims);
        List<String> politicas = proveedorJwt.extraerPoliticas(claims);

        // Construir authorities: prefijo ROLE_ para el rol, POLITICA_ para cada política
        List<GrantedAuthority> authorities = new ArrayList<>();

        if (rol != null && !rol.isBlank()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase()));
        }

        for (String politica : politicas) {
            if (politica != null && !politica.isBlank()) {
                authorities.add(new SimpleGrantedAuthority("POLITICA_" + politica.toUpperCase()));
            }
        }

        UsernamePasswordAuthenticationToken autenticacion =
                new UsernamePasswordAuthenticationToken(idUsuario, null, authorities);

        SecurityContextHolder.getContext().setAuthentication(autenticacion);
        filterChain.doFilter(request, response);
    }
}
