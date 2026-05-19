package com.sistemasgaia.atlas.msevaluaciones.eventos.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener de la Dead Letter Queue (DLQ) para auditoría y alertas.
 * <p>
 * Consume mensajes que fueron rechazados por los listeners principales
 * tras agotar los reintentos configurados en RabbitMQ.
 * <p>
 * Este listener no reintenta el procesamiento; su propósito es:
 * - Registrar el evento fallido para auditoría.
 * - Permitir intervención manual o alertas de monitoreo.
 */
@Component
public class ListenerDeadLetterQueue {

    private static final Logger LOGGER = LoggerFactory.getLogger(ListenerDeadLetterQueue.class);

    @RabbitListener(queues = {
            "norma.creada.dlq",
            "norma.indexada.dlq",
            "norma.indexacion.fallida.dlq",
            "norma.cancelada.dlq",
            "archivo.subido.dlq",
            "archivo.indexado.dlq",
            "archivo.indexacion.fallida.dlq",
            "archivo.cancelado.dlq"
    })
    public void recibir(Message mensaje) {
        String routingKey = mensaje.getMessageProperties().getReceivedRoutingKey();
        String body = new String(mensaje.getBody());

        LOGGER.error("Mensaje enviado a DLQ. RoutingKey: {}, Body: {}", routingKey, body);

        // TODO: Integrar con sistema de alertas (email, Slack, PagerDuty, etc.)
        // TODO: Persistir en tabla de auditoría de DLQ para análisis posterior.
    }
}
