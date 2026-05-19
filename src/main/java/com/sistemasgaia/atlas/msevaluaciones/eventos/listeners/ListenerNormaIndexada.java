package com.sistemasgaia.atlas.msevaluaciones.eventos.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemasgaia.atlas.msevaluaciones.eventos.payloads.PayloadNormaIndexada;
import com.sistemasgaia.atlas.msevaluaciones.servicios.ServicioNormas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener para el evento NORMA_INDEXADA.
 * <p>
 * Consume mensajes de la cola "norma.indexada" provenientes del microservicio de indexación.
 * Cuando una norma fue indexada exitosamente en Qdrant, actualiza su estado a NORMA_CREADA.
 */
@Component
public class ListenerNormaIndexada {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerNormaIndexada.class);

    private final ServicioNormas servicioNormas;
    private final ObjectMapper objectMapper;

    public ListenerNormaIndexada(ServicioNormas servicioNormas, ObjectMapper objectMapper) {
        this.servicioNormas = servicioNormas;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "norma.indexada")
    public void recibir(String mensajeJson) {
        try {
            PayloadNormaIndexada payload = objectMapper.readValue(mensajeJson, PayloadNormaIndexada.class);
            LOGGER.info("Recibido evento NORMA_INDEXADA para norma {}", payload.getIdNorma());

            if (payload.isExito()) {
                servicioNormas.marcarNormaComoCreada(payload.getIdNorma());
            } else {
                LOGGER.warn("El microservicio de indexación reportó éxito=false para norma {}: {}",
                        payload.getIdNorma(), payload.getMensaje());
                servicioNormas.cancelarNorma(payload.getIdNorma(),
                        "Indexación reportada como fallida: " + payload.getMensaje());
            }
        } catch (Exception e) {
            LOGGER.error("Error al procesar evento NORMA_INDEXADA: {}", mensajeJson, e);
            throw new RuntimeException(e); // Relanzar para que RabbitMQ maneje reintentos / DLQ
        }
    }
}
