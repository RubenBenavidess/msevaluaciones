package com.sistemasgaia.atlas.msevaluaciones;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada del microservicio de evaluaciones de ATLAS.
 * <p>
 * Carga las variables de entorno desde el archivo <code>.env</code> en la raíz del proyecto
 * antes de inicializar el contexto de Spring Boot, permitiendo que las propiedades
 * definidas en <code>application.properties</code> resuelvan valores del sistema.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class MsevaluacionesApplication {

	public static void main(String[] args) {
		// Cargar variables de entorno desde el archivo .env antes de iniciar Spring Boot
		Dotenv dotenv = Dotenv.configure()
				.directory("./")
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(entry -> {
			if (System.getProperty(entry.getKey()) == null && System.getenv(entry.getKey()) == null) {
				System.setProperty(entry.getKey(), entry.getValue());
			}
		});

		SpringApplication.run(MsevaluacionesApplication.class, args);
	}

}
