package com.sistemasgaia.atlas.msevaluaciones.configuraciones;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración del cliente MinIO para almacenamiento de objetos.
 * <p>
 * Los valores se resuelven desde variables de entorno con defaults para desarrollo.
 */
@Configuration
public class ConfiguracionMinio {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    /**
     * Bean del cliente MinIO para inyección en servicios.
     *
     * @return instancia configurada de {@link MinioClient}
     */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
