package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

/**
 * Clave compuesta para SuscripcionNorma.
 */
@Getter
@Setter
@EqualsAndHashCode
public class SuscripcionNormaId implements Serializable {
    private UUID usuarioId;
    private UUID normaId;
}
