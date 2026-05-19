package com.sistemasgaia.atlas.msevaluaciones.entidades.enums;

/**
 * Estados posibles de un evento almacenado en la tabla outbox.
 */
public enum EstadoOutboxEvento {
    PENDIENTE,
    ENVIADO,
    FALLIDO
}
