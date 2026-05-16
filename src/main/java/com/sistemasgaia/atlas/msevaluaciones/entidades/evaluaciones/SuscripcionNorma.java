package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

@Getter
@Setter
@Entity
@IdClass(SuscripcionNormaId.class)
@Table(name = "suscripciones_normas", schema = "eval")
public class SuscripcionNorma extends EntidadAuditable {

    /** ID del Consultor */
    @Id
    @Column(name = "id_usuario", nullable = false)
    private UUID usuarioId;

    @Id
    @Column(name = "id_norma", nullable = false)
    private UUID normaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_norma", insertable = false, updatable = false)
    private Norma norma;
}
