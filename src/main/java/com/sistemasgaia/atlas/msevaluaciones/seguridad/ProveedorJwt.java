package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Proveedor de JWT asimétrico.
 * <p>
 * Solo carga la clave pública RSA para validar tokens emitidos por el microservicio de autenticación (.NET).
 * La clave pública se obtiene de la variable de entorno JWT_CLAVE_PUBLICA (vía application.properties).
 * <p>
 * Claims esperados en el token:
 * - sub: ID del usuario
 * - rol: rol del usuario
 * - politicas: lista de políticas
 * - iss: emisor (validado contra jwt.emisor)
 */
@Component
public class ProveedorJwt {

    @Value("${jwt.clave-publica}")
    private String clavePublicaPem;

    @Value("${jwt.emisor}")
    private String emisorEsperado;

    private PublicKey clavePublica;

    @PostConstruct
    public void init() throws Exception {
        if (clavePublicaPem == null || clavePublicaPem.isBlank()) {
            throw new IllegalStateException("La variable de entorno JWT_CLAVE_PUBLICA no está configurada. Es obligatoria para la validación de tokens JWT.");
        }

        // Normalizar posibles \n literales provenientes de variables de entorno
        String contenidoPem = clavePublicaPem.replace("\\n", "\n").trim();

        // Eliminar headers PEM y espacios
        String claveBase64 = contenidoPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");

        byte[] bytesDecodificados = Base64.getDecoder().decode(claveBase64);
        X509EncodedKeySpec especificacion = new X509EncodedKeySpec(bytesDecodificados);
        KeyFactory fabricaClave = KeyFactory.getInstance("RSA");
        this.clavePublica = fabricaClave.generatePublic(especificacion);
    }

    /**
     * Valida el token y retorna los claims si es válido.
     *
     * @param token el JWT a validar
     * @return los claims del token
     * @throws JwtException si el token es inválido o está expirado
     */
    public Claims validarToken(String token) {
        return Jwts.parser()
                .verifyWith(clavePublica)
                .requireIssuer(emisorEsperado)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Verifica si un token es válido sin lanzar excepción.
     *
     * @param token el JWT a verificar
     * @return true si es válido, false en caso contrario
     */
    public boolean esTokenValido(String token) {
        try {
            validarToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Extrae el rol del token (claim "rol").
     *
     * @param claims los claims del token
     * @return el rol del usuario, o null si no está presente
     */
    public String extraerRol(Claims claims) {
        return claims.get("rol", String.class);
    }

    /**
     * Extrae las políticas del token (claim "politicas").
     *
     * @param claims los claims del token
     * @return lista de políticas, o lista vacía si no están presentes
     */
    @SuppressWarnings("unchecked")
    public List<String> extraerPoliticas(Claims claims) {
        Object politicas = claims.get("politicas");
        if (politicas instanceof List<?>) {
            return (List<String>) politicas;
        }
        return Collections.emptyList();
    }

    /**
     * Extrae el ID de usuario del token (subject).
     *
     * @param claims los claims del token
     * @return el ID del usuario
     */
    public String extraerIdUsuario(Claims claims) {
        return claims.getSubject();
    }

    /**
     * Extrae el nombre de usuario del token (claim "nombre_usuario").
     *
     * @param claims los claims del token
     * @return el nombre de usuario, o null si no está presente
     */
    public String extraerNombreUsuario(Claims claims) {
        return claims.get("nombre_usuario", String.class);
    }
}
