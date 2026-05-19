package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;

@Getter
@Setter
@Entity
@Table(name = "respuestas", schema = "eval")
public class Respuesta extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_respuesta", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "id_consulta", nullable = false)
    private UUID consultaId;

    @Column(name = "resultado", nullable = false, columnDefinition = "TEXT")
    private String resultado;

    @Column(name = "recomendaciones", nullable = false, columnDefinition = "TEXT")
    private String recomendaciones;

    @Column(name = "fragmento_evidencia_usuario", nullable = false, columnDefinition = "TEXT")
    private String fragmentoEvidenciaUsuario;

    @Column(name = "nodo_norma_referencia", nullable = false, length = 255)
    private String nodoNormaReferencia;

    /**
     * Identificador del requerimiento específico que generó esta respuesta.
     * Permite la trazabilidad completa cuando una consulta contiene múltiples requerimientos.
     * Campo nullable para compatibilidad con respuestas previas.
     */
    @Column(name = "id_requerimiento", nullable = true)
    private Integer requerimientoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_consulta", insertable = false, updatable = false)
    private Consulta consulta;
}
