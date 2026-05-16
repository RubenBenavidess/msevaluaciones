package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;
import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoNorma;

@Getter
@Setter
@Entity
@Table(name = "normas", schema = "cat")
public class Norma extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_norma", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "id_usuario", nullable = false)
    private UUID usuarioId;

    @Column(name = "nombre_norma", nullable = false, length = 100)
    private String nombreNorma;

    @Column(name = "fuente_oficial", length = 100)
    private String fuenteOficial;

    @Column(name = "nombre_coleccion_qdrant_y_minio", nullable = false, length = 100)
    private String nombreColeccionesQdrantYMinio;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_norma", nullable = false)
    private EstadoNorma estado;

    @OneToMany(mappedBy = "norma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TipoRequerimiento> tipoRequerimiento;

    @OneToMany(mappedBy = "norma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Evaluacion> evaluaciones;

    @OneToMany(mappedBy = "norma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SuscripcionNorma> suscripciones;

    @OneToMany(mappedBy = "norma", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArchivoNorma> archivos;
}
