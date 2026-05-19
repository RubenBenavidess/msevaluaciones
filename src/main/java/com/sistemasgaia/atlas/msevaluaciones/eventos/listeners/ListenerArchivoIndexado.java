package com.sistemasgaia.atlas.msevaluaciones.eventos.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sistemasgaia.atlas.msevaluaciones.eventos.payloads.PayloadArchivoIndexado;
import com.sistemasgaia.atlas.msevaluaciones.servicios.ServicioNormas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener para el evento ARCHIVO_INDEXADO.
 * <p>
 * Consume mensajes de la cola "archivo.indexado" provenientes del microservicio de indexación.
 * Cuando un archivo fue procesado exitosamente, actualiza el estado de la norma.
 */
@Component
public class ListenerArchivoIndexado {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerArchivoIndexado.class);

    private final ServicioNormas servicioNormas;
    private final ObjectMapper objectMapper;

    public ListenerArchivoIndexado(ServicioNormas servicioNormas, ObjectMapper objectMapper) {
        this.servicioNormas = servicioNormas;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "archivo.indexado")
    public void recibir(String mensajeJson) {
        try {
            PayloadArchivoIndexado payload = objectMapper.readValue(mensajeJson, PayloadArchivoIndexado.class);
            LOGGER.info("Recibido evento ARCHIVO_INDEXADO para archivo {} de norma {}",
                    payload.getIdArchivo(), payload.getIdNorma());

            if (payload.isExito()) {
                servicioNormas.marcarArchivoComoIndexado(payload.getIdNorma());
            } else {
                LOGGER.warn("El microservicio de indexación reportó éxito=false para archivo {} de norma {}",
                        payload.getIdArchivo(), payload.getIdNorma());
                servicioNormas.cancelarArchivo(payload.getIdNorma(), payload.getIdArchivo(),
                        "Indexación de archivo reportada como fallida");
            }
        } catch (Exception e) {
            LOGGER.error("Error al procesar evento ARCHIVO_INDEXADO: {}", mensajeJson, e);
            throw new RuntimeException(e);
        }
    }
}
