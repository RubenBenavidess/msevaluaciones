package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;
import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoEvaluacion;

@Getter
@Setter
@Entity
@Table(name = "evaluaciones", schema = "eval")
public class Evaluacion extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_evaluacion", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "id_norma", nullable = false)
    private UUID normaId;

    /** ID del Consultor */
    @Column(name = "id_usuario", nullable = false)
    private UUID usuarioId;

    @Column(name = "fecha_evaluacion", nullable = false)
    private LocalDateTime fechaEvaluacion;

    @Column(name = "es_extensible", nullable = false)
    private boolean esExtensible;

    @Column(name = "hash_documento_evidencia", length = 255)
    private String hashDocumentoEvidencia;

    @Column(name = "ruta_archivo", length = 255)
    private String rutaArchivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_evaluacion", nullable = false)
    private EstadoEvaluacion estadoEvaluacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_norma", insertable = false, updatable = false)
    private Norma norma;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consulta> consultas;
}
