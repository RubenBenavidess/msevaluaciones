package com.sistemasgaia.atlas.msevaluaciones.eventos.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemasgaia.atlas.msevaluaciones.eventos.payloads.PayloadNormaIndexacionFallida;
import com.sistemasgaia.atlas.msevaluaciones.servicios.ServicioNormas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener para el evento NORMA_INDEXACION_FALLIDA.
 * <p>
 * Consume mensajes de la cola "norma.indexacion.fallida" provenientes del microservicio de indexación.
 * Cuando la indexación de una norma falla, cancela la norma y publica un evento de compensación.
 */
@Component
public class ListenerNormaIndexacionFallida {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerNormaIndexacionFallida.class);

    private final ServicioNormas servicioNormas;
    private final ObjectMapper objectMapper;

    public ListenerNormaIndexacionFallida(ServicioNormas servicioNormas, ObjectMapper objectMapper) {
        this.servicioNormas = servicioNormas;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "norma.indexacion.fallida")
    public void recibir(String mensajeJson) {
        try {
            PayloadNormaIndexacionFallida payload = objectMapper.readValue(mensajeJson, PayloadNormaIndexacionFallida.class);
            LOGGER.error("Recibido evento NORMA_INDEXACION_FALLIDA para norma {}. Razon: {}",
                    payload.getIdNorma(), payload.getRazon());

            servicioNormas.cancelarNorma(payload.getIdNorma(),
                    "Fallo de indexación reportado: " + payload.getRazon());
        } catch (Exception e) {
            LOGGER.error("Error al procesar evento NORMA_INDEXACION_FALLIDA: {}", mensajeJson, e);
            throw new RuntimeException(e);
        }
    }
}
