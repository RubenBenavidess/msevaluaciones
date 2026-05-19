package com.sistemasgaia.atlas.msevaluaciones.middlewares;

/**
 * Excepción personalizada para operaciones no válidas.
 * <p>
 * Permite lanzar errores semánticos desde la capa de servicios.
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String mensaje) {
        super(mensaje);
    }

    public InvalidOperationException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
