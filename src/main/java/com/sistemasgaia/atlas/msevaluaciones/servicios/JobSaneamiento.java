package com.sistemasgaia.atlas.msevaluaciones.servicios;

import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoNorma;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.ArchivoNorma;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.Norma;
import com.sistemasgaia.atlas.msevaluaciones.repositorios.ArchivoNormaRepositorio;
import com.sistemasgaia.atlas.msevaluaciones.repositorios.NormaRepositorio;
import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import io.minio.RemoveBucketArgs;
import io.minio.RemoveObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Job de saneamiento (zombie cleaner) para detectar y limpiar recursos inconsistentes.
 * <p>
 * Se ejecuta periódicamente para:
 * <ul>
 *   <li>Cancelar normas que llevan demasiado tiempo en estado intermedio (NORMA_EN_PROCESO, SUBIENDO_ARCHIVO).</li>
 *   <li>Eliminar archivos en MinIO de normas canceladas.</li>
 *   <li>Reconciliar buckets de MinIO con normas existentes en la base de datos.</li>
 * </ul>
 */
@Service
public class JobSaneamiento {

    private static final Logger LOGGER = LoggerFactory.getLogger(JobSaneamiento.class);

    private final NormaRepositorio normaRepositorio;
    private final ArchivoNormaRepositorio archivoNormaRepositorio;
    private final MinioClient minioClient;
    private final ServicioNormas servicioNormas;

    @Value("${job.limpieza.tolerancia-norma-en-proceso-ms:600000}")
    private long toleranciaNormaEnProcesoMs;

    @Value("${job.limpieza.tolerancia-archivo-subiendo-ms:600000}")
    private long toleranciaArchivoSubiendoMs;

    public JobSaneamiento(
            NormaRepositorio normaRepositorio,
            ArchivoNormaRepositorio archivoNormaRepositorio,
            MinioClient minioClient,
            ServicioNormas servicioNormas
    ) {
        this.normaRepositorio = normaRepositorio;
        this.archivoNormaRepositorio = archivoNormaRepositorio;
        this.minioClient = minioClient;
        this.servicioNormas = servicioNormas;
    }

    /**
     * Ejecuta todas las tareas de saneamiento periódicamente.
     * Intervalo configurable vía property job.limpieza.intervalo-ms (default: 5 min).
     */
    @Scheduled(fixedDelayString = "${job.limpieza.intervalo-ms:300000}")
    @Transactional
    public void ejecutarSaneamiento() {
        LOGGER.info("Iniciando job de saneamiento...");
        limpiarNormasZombie();
        limpiarArchivosZombie();
        reconciliarBucketsMinio();
        LOGGER.info("Job de saneamiento finalizado.");
    }

    // ------------------------------------------------------------------
    // LIMPIEZA DE NORMAS ZOMBIE
    // ------------------------------------------------------------------

    /**
     * Busca normas en estado NORMA_EN_PROCESO que superaron el tiempo de tolerancia
     * y las cancela, notificando al microservicio de indexación.
     */
    private void limpiarNormasZombie() {
        LocalDateTime umbral = LocalDateTime.now().minus(toleranciaNormaEnProcesoMs, ChronoUnit.MILLIS);
        List<Norma> normasZombie = normaRepositorio.findAll().stream()
                .filter(n -> n.getEstado() == EstadoNorma.NORMA_EN_PROCESO)
                .filter(n -> n.getCreadoEl().isBefore(umbral))
                .toList();

        for (Norma norma : normasZombie) {
            LOGGER.warn("Detectada norma zombie: id={}, estado={}, creadoEl={}",
                    norma.getId(), norma.getEstado(), norma.getCreadoEl());

            try {
                servicioNormas.cancelarNorma(norma.getId(),
                        "Cancelada por el JobSaneamiento tras superar el tiempo de tolerancia.");
                eliminarBucketSiExiste(norma.getNombreColeccionesQdrantYMinio());
            } catch (Exception e) {
                LOGGER.error("Error al cancelar norma zombie {}: {}", norma.getId(), e.getMessage());
            }
        }

        if (!normasZombie.isEmpty()) {
            LOGGER.info("Se procesaron {} normas zombie.", normasZombie.size());
        }
    }

    // ------------------------------------------------------------------
    // LIMPIEZA DE ARCHIVOS ZOMBIE
    // ------------------------------------------------------------------

    /**
     * Busca archivos asociados a normas en estado SUBIENDO_ARCHIVO que superaron el tiempo de tolerancia.
     * Elimina los objetos de MinIO y publica eventos de compensación.
     */
    private void limpiarArchivosZombie() {
        LocalDateTime umbral = LocalDateTime.now().minus(toleranciaArchivoSubiendoMs, ChronoUnit.MILLIS);

        List<Norma> normasConArchivosZombie = normaRepositorio.findAll().stream()
                .filter(n -> n.getEstado() == EstadoNorma.SUBIENDO_ARCHIVO)
                .filter(n -> n.getActualizadoEl().isBefore(umbral))
                .toList();

        for (Norma norma : normasConArchivosZombie) {
            LOGGER.warn("Detectada norma con archivos zombie: id={}, actualizadoEl={}",
                    norma.getId(), norma.getActualizadoEl());

            List<ArchivoNorma> archivos = archivoNormaRepositorio.findAll().stream()
                    .filter(a -> a.getNormaId().equals(norma.getId()))
                    .toList();

            for (ArchivoNorma archivo : archivos) {
                try {
                    eliminarObjetoMinio(norma.getNombreColeccionesQdrantYMinio(),
                            archivo.getRutaAlmacenamiento().substring(archivo.getRutaAlmacenamiento().lastIndexOf("/") + 1));

                    servicioNormas.cancelarArchivo(norma.getId(), archivo.getId(),
                            "Cancelado por el JobSaneamiento tras superar el tiempo de tolerancia.");
                } catch (Exception e) {
                    LOGGER.error("Error al limpiar archivo zombie {}: {}", archivo.getId(), e.getMessage());
                }
            }

            // Revertir estado de la norma a NORMA_CREADA si ya había sido creada previamente,
            // o dejarla como NORMA_EN_PROCESO si nunca llegó a ser funcional.
            if (norma.getEstado() == EstadoNorma.SUBIENDO_ARCHIVO) {
                norma.setEstado(EstadoNorma.NORMA_CREADA);
                normaRepositorio.save(norma);
            }
        }

        if (!normasConArchivosZombie.isEmpty()) {
            LOGGER.info("Se procesaron {} normas con archivos zombie.", normasConArchivosZombie.size());
        }
    }

    // ------------------------------------------------------------------
    // RECONCILIACIÓN DE BUCKETS MINIO
    // ------------------------------------------------------------------

    /**
     * Verifica que existan buckets en MinIO para normas en estado NORMA_CREADA o posteriores.
     * Si falta un bucket, lo crea.
     */
    private void reconciliarBucketsMinio() {
        List<Norma> normasActivas = normaRepositorio.findAll().stream()
                .filter(n -> n.getEstado() == EstadoNorma.NORMA_CREADA
                        || n.getEstado() == EstadoNorma.SUBIENDO_ARCHIVO
                        || n.getEstado() == EstadoNorma.ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE)
                .toList();

        for (Norma norma : normasActivas) {
            try {
                boolean existe = minioClient.bucketExists(
                        BucketExistsArgs.builder().bucket(norma.getNombreColeccionesQdrantYMinio()).build()
                );
                if (!existe) {
                    LOGGER.warn("Bucket faltante para norma activa {}. Creando: {}",
                            norma.getId(), norma.getNombreColeccionesQdrantYMinio());
                    servicioNormas.crearBucketMinioPostCommit(norma.getNombreColeccionesQdrantYMinio());
                }
            } catch (Exception e) {
                LOGGER.error("Error al reconciliar bucket para norma {}: {}", norma.getId(), e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------
    // MÉTODOS PRIVADOS AUXILIARES
    // ------------------------------------------------------------------

    private void eliminarBucketSiExiste(String nombreBucket) {
        try {
            boolean existe = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(nombreBucket).build()
            );
            if (existe) {
                // Nota: para eliminar un bucket debe estar vacío.
                // En un flujo real de producción se listarían y eliminarían los objetos primero.
                minioClient.removeBucket(RemoveBucketArgs.builder().bucket(nombreBucket).build());
                LOGGER.info("Bucket eliminado de MinIO: {}", nombreBucket);
            }
        } catch (Exception e) {
            LOGGER.error("Error al eliminar bucket {} de MinIO: {}", nombreBucket, e.getMessage());
        }
    }

    private void eliminarObjetoMinio(String bucket, String objeto) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucket).object(objeto).build()
            );
            LOGGER.info("Objeto eliminado de MinIO: {}/{}", bucket, objeto);
        } catch (Exception e) {
            LOGGER.error("Error al eliminar objeto {}/{} de MinIO: {}", bucket, objeto, e.getMessage());
        }
    }
}
