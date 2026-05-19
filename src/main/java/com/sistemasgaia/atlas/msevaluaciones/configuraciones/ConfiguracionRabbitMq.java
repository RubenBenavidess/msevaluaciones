package com.sistemasgaia.atlas.msevaluaciones.configuraciones;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de RabbitMQ para el microservicio de evaluaciones.
 * <p>
 * Define exchanges, colas, bindings y Dead Letter Exchange (DLX) para manejo
 * de reintentos y auditoría de mensajes fallidos.
 */
@Configuration
public class ConfiguracionRabbitMq {

    // ------------------------------------------------------------------
    // EXCHANGES
    // ------------------------------------------------------------------

    @Bean
    public TopicExchange exchangePrincipal() {
        return new TopicExchange("atlas.evaluaciones", true, false);
    }

    @Bean
    public TopicExchange exchangeDlx() {
        return new TopicExchange("atlas.evaluaciones.dlx", true, false);
    }

    // ------------------------------------------------------------------
    // COLAS PRINCIPALES CON DLX
    // ------------------------------------------------------------------

    @Bean
    public Queue colaNormaCreada() {
        return QueueBuilder.durable("norma.creada")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "norma.creada.dlq")
                .build();
    }

    @Bean
    public Queue colaNormaIndexada() {
        return QueueBuilder.durable("norma.indexada")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "norma.indexada.dlq")
                .build();
    }

    @Bean
    public Queue colaNormaIndexacionFallida() {
        return QueueBuilder.durable("norma.indexacion.fallida")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "norma.indexacion.fallida.dlq")
                .build();
    }

    @Bean
    public Queue colaNormaCancelada() {
        return QueueBuilder.durable("norma.cancelada")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "norma.cancelada.dlq")
                .build();
    }

    @Bean
    public Queue colaArchivoSubido() {
        return QueueBuilder.durable("archivo.subido")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "archivo.subido.dlq")
                .build();
    }

    @Bean
    public Queue colaArchivoIndexado() {
        return QueueBuilder.durable("archivo.indexado")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "archivo.indexado.dlq")
                .build();
    }

    @Bean
    public Queue colaArchivoIndexacionFallida() {
        return QueueBuilder.durable("archivo.indexacion.fallida")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "archivo.indexacion.fallida.dlq")
                .build();
    }

    @Bean
    public Queue colaArchivoCancelado() {
        return QueueBuilder.durable("archivo.cancelado")
                .withArgument("x-dead-letter-exchange", "atlas.evaluaciones.dlx")
                .withArgument("x-dead-letter-routing-key", "archivo.cancelado.dlq")
                .build();
    }

    // ------------------------------------------------------------------
    // COLAS DLQ (Dead Letter Queue)
    // ------------------------------------------------------------------

    @Bean
    public Queue dlqNormaCreada() {
        return new Queue("norma.creada.dlq", true);
    }

    @Bean
    public Queue dlqNormaIndexada() {
        return new Queue("norma.indexada.dlq", true);
    }

    @Bean
    public Queue dlqNormaIndexacionFallida() {
        return new Queue("norma.indexacion.fallida.dlq", true);
    }

    @Bean
    public Queue dlqNormaCancelada() {
        return new Queue("norma.cancelada.dlq", true);
    }

    @Bean
    public Queue dlqArchivoSubido() {
        return new Queue("archivo.subido.dlq", true);
    }

    @Bean
    public Queue dlqArchivoIndexado() {
        return new Queue("archivo.indexado.dlq", true);
    }

    @Bean
    public Queue dlqArchivoIndexacionFallida() {
        return new Queue("archivo.indexacion.fallida.dlq", true);
    }

    @Bean
    public Queue dlqArchivoCancelado() {
        return new Queue("archivo.cancelado.dlq", true);
    }

    // ------------------------------------------------------------------
    // BINDINGS PRINCIPALES
    // ------------------------------------------------------------------

    @Bean
    public Binding bindingNormaCreada() {
        return BindingBuilder.bind(colaNormaCreada()).to(exchangePrincipal()).with("norma.creada");
    }

    @Bean
    public Binding bindingNormaIndexada() {
        return BindingBuilder.bind(colaNormaIndexada()).to(exchangePrincipal()).with("norma.indexada");
    }

    @Bean
    public Binding bindingNormaIndexacionFallida() {
        return BindingBuilder.bind(colaNormaIndexacionFallida()).to(exchangePrincipal()).with("norma.indexacion.fallida");
    }

    @Bean
    public Binding bindingNormaCancelada() {
        return BindingBuilder.bind(colaNormaCancelada()).to(exchangePrincipal()).with("norma.cancelada");
    }

    @Bean
    public Binding bindingArchivoSubido() {
        return BindingBuilder.bind(colaArchivoSubido()).to(exchangePrincipal()).with("archivo.subido");
    }

    @Bean
    public Binding bindingArchivoIndexado() {
        return BindingBuilder.bind(colaArchivoIndexado()).to(exchangePrincipal()).with("archivo.indexado");
    }

    @Bean
    public Binding bindingArchivoIndexacionFallida() {
        return BindingBuilder.bind(colaArchivoIndexacionFallida()).to(exchangePrincipal()).with("archivo.indexacion.fallida");
    }

    @Bean
    public Binding bindingArchivoCancelado() {
        return BindingBuilder.bind(colaArchivoCancelado()).to(exchangePrincipal()).with("archivo.cancelado");
    }

    // ------------------------------------------------------------------
    // BINDINGS DLX → DLQ
    // ------------------------------------------------------------------

    @Bean
    public Binding bindingDlqNormaCreada() {
        return BindingBuilder.bind(dlqNormaCreada()).to(exchangeDlx()).with("norma.creada.dlq");
    }

    @Bean
    public Binding bindingDlqNormaIndexada() {
        return BindingBuilder.bind(dlqNormaIndexada()).to(exchangeDlx()).with("norma.indexada.dlq");
    }

    @Bean
    public Binding bindingDlqNormaIndexacionFallida() {
        return BindingBuilder.bind(dlqNormaIndexacionFallida()).to(exchangeDlx()).with("norma.indexacion.fallida.dlq");
    }

    @Bean
    public Binding bindingDlqNormaCancelada() {
        return BindingBuilder.bind(dlqNormaCancelada()).to(exchangeDlx()).with("norma.cancelada.dlq");
    }

    @Bean
    public Binding bindingDlqArchivoSubido() {
        return BindingBuilder.bind(dlqArchivoSubido()).to(exchangeDlx()).with("archivo.subido.dlq");
    }

    @Bean
    public Binding bindingDlqArchivoIndexado() {
        return BindingBuilder.bind(dlqArchivoIndexado()).to(exchangeDlx()).with("archivo.indexado.dlq");
    }

    @Bean
    public Binding bindingDlqArchivoIndexacionFallida() {
        return BindingBuilder.bind(dlqArchivoIndexacionFallida()).to(exchangeDlx()).with("archivo.indexacion.fallida.dlq");
    }

    @Bean
    public Binding bindingDlqArchivoCancelado() {
        return BindingBuilder.bind(dlqArchivoCancelado()).to(exchangeDlx()).with("archivo.cancelado.dlq");
    }

    // ------------------------------------------------------------------
    // RABBIT TEMPLATE CON CONFIRMACIONES
    // ------------------------------------------------------------------

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setExchange("atlas.evaluaciones");
        template.setConfirmCallback((correlation, ack, reason) -> {
            if (!ack) {
                // El poller de outbox maneja reintentos; aquí solo loggeamos.
                // El mecanismo de outbox no depende de este callback para funcionar
                // porque el poller lee la tabla y reintenta.
            }
        });
        return template;
    }
}
