package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * Clave compuesta para DetalleRequerimiento.
 * Equivalente a la clave primaria compuesta configurada en OnModelCreating:
 *   constructor.Entity<DetalleRequerimiento>().HasKey(dr => new { dr.TipoRequerimientoId, dr.RequerimientoId });
 */
@Getter
@Setter
@EqualsAndHashCode
public class DetalleRequerimientoId implements Serializable {
    private Integer tipoRequerimientoId;
    private Integer requerimientoId;
}
