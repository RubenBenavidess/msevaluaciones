package com.sistemasgaia.atlas.msevaluaciones.eventos.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemasgaia.atlas.msevaluaciones.eventos.payloads.PayloadArchivoIndexacionFallida;
import com.sistemasgaia.atlas.msevaluaciones.servicios.ServicioNormas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener para el evento ARCHIVO_INDEXACION_FALLIDA.
 * <p>
 * Consume mensajes de la cola "archivo.indexacion.fallida" provenientes del microservicio de indexación.
 * Cuando la indexación de un archivo falla, cancela el archivo y publica un evento de compensación.
 */
@Component
public class ListenerArchivoIndexacionFallida {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerArchivoIndexacionFallida.class);

    private final ServicioNormas servicioNormas;
    private final ObjectMapper objectMapper;

    public ListenerArchivoIndexacionFallida(ServicioNormas servicioNormas, ObjectMapper objectMapper) {
        this.servicioNormas = servicioNormas;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "archivo.indexacion.fallida")
    public void recibir(String mensajeJson) {
        try {
            PayloadArchivoIndexacionFallida payload = objectMapper.readValue(mensajeJson, PayloadArchivoIndexacionFallida.class);
            LOGGER.error("Recibido evento ARCHIVO_INDEXACION_FALLIDA para archivo {} de norma {}. Razon: {}",
                    payload.getIdArchivo(), payload.getIdNorma(), payload.getRazon());

            servicioNormas.cancelarArchivo(payload.getIdNorma(), payload.getIdArchivo(),
                    "Fallo de indexación reportado: " + payload.getRazon());
        } catch (Exception e) {
            LOGGER.error("Error al procesar evento ARCHIVO_INDEXACION_FALLIDA: {}", mensajeJson, e);
            throw new RuntimeException(e);
        }
    }
}
