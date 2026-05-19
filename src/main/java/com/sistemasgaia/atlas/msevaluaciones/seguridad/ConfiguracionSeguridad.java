package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración central de Spring Security.
 * <p>
 * - JWT asimétrico (solo clave pública RSA) para validar tokens emitidos por el microservicio de autenticación.
 * - CORS configurable vía variable de entorno CORS_ORIGENES_PERMITIDOS.
 * - Sesión stateless: no se mantienen sesiones de servidor.
 * - Method security habilitada para @PreAuthorize.
 * <p>
 * Todos los endpoints requieren autenticación; no hay rutas públicas.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class ConfiguracionSeguridad {

    private final FiltroJwt filtroJwt;
    private final PuntoEntradaNoAutorizado puntoEntradaNoAutorizado;
    private final ManejadorAccesoDenegado manejadorAccesoDenegado;

    @Value("${cors.origenes-permitidos}")
    private String origenesPermitidosCrudo;

    public ConfiguracionSeguridad(
            FiltroJwt filtroJwt,
            PuntoEntradaNoAutorizado puntoEntradaNoAutorizado,
            ManejadorAccesoDenegado manejadorAccesoDenegado
    ) {
        this.filtroJwt = filtroJwt;
        this.puntoEntradaNoAutorizado = puntoEntradaNoAutorizado;
        this.manejadorAccesoDenegado = manejadorAccesoDenegado;
    }

    /**
     * Configura la cadena de filtros de seguridad.
     */
    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(fuenteConfiguracionCors()))
                .sessionManagement(sesion ->
                        sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(puntoEntradaNoAutorizado)
                        .accessDeniedHandler(manejadorAccesoDenegado)
                )
                .authorizeHttpRequests(auth -> auth
                        // Todo requiere autenticación; incluso Swagger y docs
                        .anyRequest().authenticated()
                )
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configura CORS a partir de la variable de entorno CORS_ORIGENES_PERMITIDOS.
     * Si la variable está vacía, se permite cualquier origen en desarrollo
     * (fallback seguro: lista con "*" solo si no hay configuración explícita).
     */
    @Bean
    public CorsConfigurationSource fuenteConfiguracionCors() {
        CorsConfiguration configuracion = new CorsConfiguration();

        List<String> origenes = parsearOrigenes(origenesPermitidosCrudo);
        configuracion.setAllowedOrigins(origenes);
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuracion.setExposedHeaders(List.of("Authorization"));
        configuracion.setAllowCredentials(true);
        configuracion.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }

    /**
     * Parsea la cadena de orígenes permitidos separados por comas.
     */
    private List<String> parsearOrigenes(String crudo) {
        if (crudo == null || crudo.isBlank()) {
            return List.of("*");
        }
        return Arrays.asList(crudo.split(","));
    }
}
