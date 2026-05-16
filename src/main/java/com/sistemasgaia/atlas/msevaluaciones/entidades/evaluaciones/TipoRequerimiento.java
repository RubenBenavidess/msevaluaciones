package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

@Getter
@Setter
@Entity
@Table(name = "tipos_requerimientos", schema = "eval")
public class TipoRequerimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_requerimiento", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "id_norma", nullable = false)
    private UUID normaId;

    @Column(name = "nombre_tipo_requerimiento", nullable = false, length = 24)
    private String nombreTipoRequerimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_norma", insertable = false, updatable = false)
    private Norma norma;

    @OneToMany(mappedBy = "tipoRequerimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleRequerimiento> detallesRequerimientos;
}
