package com.sistemasgaia.atlas.msevaluaciones.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Proveedor de JWT asimétrico.
 * Solo carga la clave pública RSA para validar tokens emitidos
 * por el microservicio de autenticación .NET.
 */
@Component
public class ProveedorJwt {

    @Value("${jwt.clave-publica}")
    private Resource recursoClavePublica;

    @Value("${jwt.emisor}")
    private String emisorEsperado;

    private PublicKey clavePublica;

    @PostConstruct
    public void init() throws Exception {
        String contenidoPem = new String(recursoClavePublica.getInputStream().readAllBytes());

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
     */
    public String extraerRol(Claims claims) {
        return claims.get("rol", String.class);
    }

    /**
     * Extrae las políticas del token (claim "politicas").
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
     */
    public String extraerIdUsuario(Claims claims) {
        return claims.getSubject();
    }

    /**
     * Extrae el nombre de usuario del token (claim "nombre_usuario").
     */
    public String extraerNombreUsuario(Claims claims) {
        return claims.get("nombre_usuario", String.class);
    }
}
