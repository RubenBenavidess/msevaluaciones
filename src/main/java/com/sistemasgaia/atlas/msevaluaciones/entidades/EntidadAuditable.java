package com.sistemasgaia.atlas.msevaluaciones.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Equivalente a EntidadAuditable en .NET.
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadAuditable {

    @CreatedDate
    @Column(name = "creado_el", nullable = false, updatable = false)
    private LocalDateTime creadoEl;

    @LastModifiedDate
    @Column(name = "actualizado_el", nullable = false)
    private LocalDateTime actualizadoEl;

    @Column(name = "esta_activo", nullable = false)
    private boolean estaActivo = true;
}
