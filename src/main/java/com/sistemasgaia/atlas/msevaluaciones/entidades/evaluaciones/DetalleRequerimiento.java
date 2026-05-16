package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Clave compuesta: {tipoRequerimientoId, requerimientoId}
 * Usa @IdClass en lugar de @EmbeddedId para mantener los campos planos
 * y compatibles con la navegación @ManyToOne.
 */
@Getter
@Setter
@Entity
@IdClass(DetalleRequerimientoId.class)
@Table(name = "detalles_requerimientos", schema = "eval")
public class DetalleRequerimiento extends EntidadAuditable {

    @Id
    @Column(name = "id_tipo_requerimiento", nullable = false)
    private Integer tipoRequerimientoId;

    @Id
    @Column(name = "id_requerimiento", nullable = false)
    private Integer requerimientoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_requerimiento", insertable = false, updatable = false)
    private TipoRequerimiento tipoRequerimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_requerimiento", insertable = false, updatable = false)
    private Requerimiento requerimiento;
}
