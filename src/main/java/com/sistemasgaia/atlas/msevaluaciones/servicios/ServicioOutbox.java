package com.sistemasgaia.atlas.msevaluaciones.servicios;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoOutboxEvento;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.OutboxEvento;
import com.sistemasgaia.atlas.msevaluaciones.repositorios.OutboxEventoRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de outbox para la publicación confiable de eventos a RabbitMQ.
 * <p>
 * Los eventos se registran en la base de datos dentro de la misma transacción JPA
 * que la operación de negocio. Este servicio lee los eventos pendientes y los publica
 * a RabbitMQ mediante un poller programado.
 */
@Service
public class ServicioOutbox {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServicioOutbox.class);

    private final OutboxEventoRepositorio outboxRepositorio;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${outbox.max-intentos:3}")
    private int maxIntentos;

    public ServicioOutbox(
            OutboxEventoRepositorio outboxRepositorio,
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper
    ) {
        this.outboxRepositorio = outboxRepositorio;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Registra un evento en la tabla outbox dentro de la transacción actual.
     *
     * @param tipoEvento el tipo de evento (ej. NORMA_CREADA)
     * @param payload    el objeto payload a serializar a JSON
     */
    @Transactional
    public void registrarEvento(String tipoEvento, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);

            OutboxEvento evento = new OutboxEvento();
            evento.setTipoEvento(tipoEvento);
            evento.setPayload(json);
            evento.setEstado(EstadoOutboxEvento.PENDIENTE);
            evento.setIntentos(0);

            outboxRepositorio.save(evento);
            LOGGER.info("Evento registrado en outbox: tipo={}, id={}", tipoEvento, evento.getId());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Error al serializar payload del evento outbox: " + e.getMessage(), e);
        }
    }

    /**
     * Poller que lee eventos pendientes y los publica a RabbitMQ.
     * Se ejecuta según el intervalo configurado (por defecto cada 5 segundos).
     */
    @Scheduled(fixedDelayString = "${outbox.poll-interval-ms:5000}")
    @Transactional
    public void procesarEventosPendientes() {
        List<OutboxEvento> pendientes = outboxRepositorio.findTop10ByEstadoOrderByCreadoElAsc(EstadoOutboxEvento.PENDIENTE);

        if (pendientes.isEmpty()) return;

        LOGGER.debug("Procesando {} eventos outbox pendientes", pendientes.size());

        for (OutboxEvento evento : pendientes) {
            try {
                String routingKey = evento.getTipoEvento().toLowerCase().replace("_", ".");
                rabbitTemplate.convertAndSend("atlas.evaluaciones", routingKey, evento.getPayload());

                evento.setEstado(EstadoOutboxEvento.ENVIADO);
                evento.setUltimoIntentoEl(LocalDateTime.now());
                outboxRepositorio.save(evento);

                LOGGER.info("Evento outbox publicado exitosamente: id={}, tipo={}, routing={}",
                        evento.getId(), evento.getTipoEvento(), routingKey);
            } catch (Exception e) {
                LOGGER.error("Error al publicar evento outbox: id={}, tipo={}, error={}",
                        evento.getId(), evento.getTipoEvento(), e.getMessage());

                evento.setIntentos(evento.getIntentos() + 1);
                evento.setUltimoIntentoEl(LocalDateTime.now());

                if (evento.getIntentos() >= maxIntentos) {
                    evento.setEstado(EstadoOutboxEvento.FALLIDO);
                    LOGGER.error("Evento outbox marcado como FALLIDO tras {} intentos: id={}",
                            maxIntentos, evento.getId());
                }

                outboxRepositorio.save(evento);
            }
        }
    }
}
