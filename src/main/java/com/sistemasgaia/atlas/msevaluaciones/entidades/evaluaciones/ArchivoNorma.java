package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

@Getter
@Setter
@Entity
@Table(name = "archivos_norma", schema = "cat")
public class ArchivoNorma extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_archivo", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "id_norma", nullable = false)
    private UUID normaId;

    @Column(name = "nombre_original", nullable = false, length = 255)
    private String nombreOriginal;

    @Column(name = "ruta_almacenamiento", nullable = false, length = 500)
    private String rutaAlmacenamiento;

    /** Hash para detectar duplicados (e.g. SHA-256) */
    @Column(name = "hash_archivo", nullable = false, length = 255)
    private String hashArchivo;

    @Column(name = "extension", nullable = false, length = 10)
    private String extension;

    @Column(name = "tamanio_bytes", nullable = false)
    private long tamanioBytes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_norma", insertable = false, updatable = false)
    private Norma norma;
}
