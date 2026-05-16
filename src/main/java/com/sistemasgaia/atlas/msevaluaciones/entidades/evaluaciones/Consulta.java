package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

@Getter
@Setter
@Entity
@Table(name = "consultas", schema = "eval")
public class Consulta extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_consulta", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "id_evaluacion", nullable = false)
    private UUID evaluacionId;

    @Column(name = "fecha_consulta", nullable = false)
    private LocalDateTime fechaConsulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evaluacion", insertable = false, updatable = false)
    private Evaluacion evaluacion;

    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Requerimiento> requerimientos;

    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Respuesta> respuestas;
}
