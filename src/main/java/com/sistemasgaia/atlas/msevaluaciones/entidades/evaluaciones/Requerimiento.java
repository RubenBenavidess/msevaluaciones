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
@Table(name = "requerimientos", schema = "eval")
public class Requerimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_requerimiento", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "id_consulta", nullable = false)
    private UUID consultaId;

    @Column(name = "descripcion_requerimiento", nullable = false, length = 100)
    private String descripcionRequerimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_consulta", insertable = false, updatable = false)
    private Consulta consulta;

    @OneToMany(mappedBy = "requerimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleRequerimiento> detallesRequerimientos;
}
