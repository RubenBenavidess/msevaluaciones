package com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones;

import com.sistemasgaia.atlas.msevaluaciones.entidades.EntidadAuditable;
import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoOutboxEvento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Tabla outbox para garantizar atomicidad entre la base de datos y RabbitMQ.
 * <p>
 * Los eventos se registran dentro de la misma transacción JPA que la operación de negocio.
 * Un poller asíncrono lee los eventos pendientes y los publica a RabbitMQ.
 */
@Getter
@Setter
@Entity
@Table(name = "outbox_eventos", schema = "eval")
public class OutboxEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_evento", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "tipo_evento", nullable = false, length = 50)
    private String tipoEvento;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoOutboxEvento estado = EstadoOutboxEvento.PENDIENTE;

    @Column(name = "intentos", nullable = false)
    private Integer intentos = 0;

    @Column(name = "ultimo_intento_el")
    private LocalDateTime ultimoIntentoEl;

    @Column(name = "creado_el", nullable = false, updatable = false)
    private LocalDateTime creadoEl;

    @PrePersist
    public void prePersist() {
        if (this.creadoEl == null) {
            this.creadoEl = LocalDateTime.now();
        }
    }
}
