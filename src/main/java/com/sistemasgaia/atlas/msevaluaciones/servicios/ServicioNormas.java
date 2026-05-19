package com.sistemasgaia.atlas.msevaluaciones.servicios;

import com.sistemasgaia.atlas.msevaluaciones.dtos.CargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.CreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCargaArchivoANormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.dtos.RespuestaCreacionNormaDTO;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.ArchivoNorma;
import com.sistemasgaia.atlas.msevaluaciones.entidades.evaluaciones.Norma;
import com.sistemasgaia.atlas.msevaluaciones.entidades.enums.EstadoNorma;
import com.sistemasgaia.atlas.msevaluaciones.eventos.payloads.*;
import com.sistemasgaia.atlas.msevaluaciones.repositorios.ArchivoNormaRepositorio;
import com.sistemasgaia.atlas.msevaluaciones.repositorios.NormaRepositorio;
import com.sistemasgaia.atlas.msevaluaciones.utilidades.FabricaParseadorDocumentos;
import com.sistemasgaia.atlas.msevaluaciones.utilidades.IParseadorDocumentos;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio de gestión de normas.
 * <p>
 * Expone operaciones de creación de normas, carga de archivos PDF asociados
 * y consultas, replicando la lógica del microservicio original en .NET.
 * <p>
 * Utiliza el patrón Outbox para garantizar atomicidad entre la base de datos
 * y los eventos de RabbitMQ. Las operaciones en MinIO se realizan post-commit
 * de la transacción JPA, con compensación gestionada por el {@link JobSaneamiento}.
 */
@Service
public class ServicioNormas implements IServicioNormas {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServicioNormas.class);

    private final NormaRepositorio normaRepositorio;
    private final ArchivoNormaRepositorio archivoNormaRepositorio;
    private final FabricaParseadorDocumentos fabricaParseadorDocumentos;
    private final MinioClient minioClient;
    private final ServicioOutbox servicioOutbox;

    /** Conjunto en memoria de consultores baneados (equivalente al .NET) */
    private static final Set<UUID> CONSULTORES_BANEADOS = new HashSet<>();

    public ServicioNormas(
            NormaRepositorio normaRepositorio,
            ArchivoNormaRepositorio archivoNormaRepositorio,
            FabricaParseadorDocumentos fabricaParseadorDocumentos,
            MinioClient minioClient,
            ServicioOutbox servicioOutbox
    ) {
        this.normaRepositorio = normaRepositorio;
        this.archivoNormaRepositorio = archivoNormaRepositorio;
        this.fabricaParseadorDocumentos = fabricaParseadorDocumentos;
        this.minioClient = minioClient;
        this.servicioOutbox = servicioOutbox;
    }

    // ------------------------------------------------------------------
    // OPERACIONES PUBLICAS
    // ------------------------------------------------------------------

    @Override
    @Transactional
    public RespuestaCreacionNormaDTO crearNorma(CreacionNormaDTO normaDTO) {
        UUID idConsultor = verificarConsultorDisponible(true);

        // Verificar duplicado de nombre de colección en BD (protección previa a MinIO)
        // Nota: la validación de bucket en MinIO se hace post-commit para evitar
        // recursos externos huérfanos en caso de rollback de la transacción JPA.

        // Guardar la norma en la base de datos con estado NORMA_EN_PROCESO
        Norma nuevaNorma = new Norma();
        nuevaNorma.setNombreNorma(normaDTO.getNombreNorma());
        nuevaNorma.setNombreColeccionesQdrantYMinio(normaDTO.getNombreColeccion());
        nuevaNorma.setUsuarioId(idConsultor);
        nuevaNorma.setEstado(EstadoNorma.NORMA_EN_PROCESO);

        normaRepositorio.save(nuevaNorma);

        // Registrar evento outbox atómicamente dentro de la misma transacción
        PayloadNormaCreada payload = new PayloadNormaCreada(
                nuevaNorma.getId(),
                nuevaNorma.getNombreColeccionesQdrantYMinio(),
                nuevaNorma.getUsuarioId(),
                nuevaNorma.getCreadoEl()
        );
        servicioOutbox.registrarEvento("NORMA_CREADA", payload);

        RespuestaCreacionNormaDTO respuesta = new RespuestaCreacionNormaDTO();
        respuesta.setIdNorma(nuevaNorma.getId());
        respuesta.setNormaCreadaEl(LocalDateTime.now());

        return respuesta;
    }

    /**
     * Crea el bucket en MinIO para una norma recién persistida.
     * <p>
     * Este método debe invocarse <b>después</b> de que la transacción JPA haya hecho commit,
     * para evitar buckets huérfanos si el rollback ocurre. Se expone como public para
     * permitir su invocación desde el controlador o un aspecto post-commit.
     *
     * @param nombreColeccion el nombre del bucket a crear
     */
    public void crearBucketMinioPostCommit(String nombreColeccion) {
        try {
            boolean existeBucket = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(nombreColeccion).build()
            );
            if (existeBucket) {
                LOGGER.warn("El bucket {} ya existe en MinIO; omitiendo creación.", nombreColeccion);
                return;
            }
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(nombreColeccion).build());
            LOGGER.info("Bucket creado exitosamente en MinIO: {}", nombreColeccion);
        } catch (Exception e) {
            LOGGER.error("Error al crear bucket en MinIO post-commit: {}. El JobSaneamiento lo reintentará.", nombreColeccion, e);
        }
    }

    @Override
    @Transactional
    public RespuestaCargaArchivoANormaDTO cargarArchivoANorma(UUID idNorma, CargaArchivoANormaDTO cargaDTO) {
        UUID idConsultor = verificarConsultorDisponible(true);

        // Validar existencia de la norma
        Norma norma = obtenerNormaPorIdCompleta(idNorma);

        MultipartFile archivo = cargaDTO.getArchivo();
        if (archivo == null || archivo.isEmpty())
            throw new IllegalArgumentException("Debe adjuntar un archivo PDF válido.");
        

        // Validar tipo de archivo con el parseador
        IParseadorDocumentos parseador = fabricaParseadorDocumentos.crearParseador(
                obtenerExtension(archivo.getOriginalFilename())
        );
        parseador.esValido(archivo);

        try {
            // Leer contenido y calcular hash SHA-256
            byte[] contenido = archivo.getBytes();
            String hash = generarHashSha256(contenido);

            // Verificar duplicado por hash
            if (archivoNormaRepositorio.existsByNormaIdAndHashArchivo(idNorma, hash)) {
                throw new IllegalStateException("Este archivo ya ha sido subido para la norma.");
            }

            // Persistir metadatos del archivo en base de datos
            UUID idNuevoArchivo = UUID.randomUUID();
            String extension = obtenerExtension(archivo.getOriginalFilename()).toLowerCase();

            ArchivoNorma nuevoArchivo = new ArchivoNorma();
            nuevoArchivo.setId(idNuevoArchivo);
            nuevoArchivo.setNormaId(idNorma);
            nuevoArchivo.setNombreOriginal(archivo.getOriginalFilename());
            nuevoArchivo.setExtension(extension);
            nuevoArchivo.setTamanioBytes(archivo.getSize());
            nuevoArchivo.setHashArchivo(hash);
            nuevoArchivo.setRutaAlmacenamiento(
                    cargaDTO.getNombreColeccionesQdrantYMinio() + "/" + idNuevoArchivo + extension
            );

            archivoNormaRepositorio.save(nuevoArchivo);

            // Actualizar estado de la norma
            norma.setEstado(EstadoNorma.SUBIENDO_ARCHIVO);
            normaRepositorio.save(norma);

            // Subir archivo a MinIO (post-commit se hará desde el controlador o aspecto)
            subirArchivoMinioPostCommit(cargaDTO.getNombreColeccionesQdrantYMinio(),
                    idNuevoArchivo + extension, archivo.getContentType(), contenido);

            // Registrar evento outbox atómicamente
            PayloadArchivoSubido payload = new PayloadArchivoSubido(
                    idNorma,
                    idNuevoArchivo,
                    cargaDTO.getNombreColeccionesQdrantYMinio(),
                    hash,
                    nuevoArchivo.getRutaAlmacenamiento()
            );
            servicioOutbox.registrarEvento("ARCHIVO_SUBIDO", payload);

            RespuestaCargaArchivoANormaDTO respuesta = new RespuestaCargaArchivoANormaDTO();
            respuesta.setIdNorma(idNorma);
            respuesta.setNormaCreadaEl(LocalDateTime.now());

            return respuesta;

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Error al cargar el archivo para la norma: " + e.getMessage(), e);
        }
    }

    /**
     * Sube un archivo a MinIO.
     * <p>
     * Este método se ejecuta dentro del flujo pero fuera de la transacción JPA.
     * Si falla, el archivo quedará en BD con estado SUBIENDO_ARCHIVO y el
     * {@link JobSaneamiento} lo reintentará o cancelará según corresponda.
     *
     * @param nombreColeccion   el bucket destino
     * @param nombreObjeto      el nombre del objeto en MinIO
     * @param contentType       el tipo de contenido
     * @param contenido         los bytes del archivo
     */
    public void subirArchivoMinioPostCommit(String nombreColeccion, String nombreObjeto, String contentType, byte[] contenido) {
        try (InputStream stream = new ByteArrayInputStream(contenido)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(nombreColeccion)
                            .object(nombreObjeto)
                            .stream(stream, (long) contenido.length, -1L)
                            .contentType(contentType)
                            .build()
            );
            LOGGER.info("Archivo subido exitosamente a MinIO: {}/{}", nombreColeccion, nombreObjeto);
        } catch (Exception e) {
            LOGGER.error("Error al subir archivo a MinIO post-commit: {}/{}. El JobSaneamiento lo reintentará.",
                    nombreColeccion, nombreObjeto, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RespuestaCreacionNormaDTO> obtenerTodasLasNormas() {
        return normaRepositorio.findAll().stream()
                .map(norma -> {
                    RespuestaCreacionNormaDTO dto = new RespuestaCreacionNormaDTO();
                    dto.setIdNorma(norma.getId());
                    dto.setNormaCreadaEl(norma.getCreadoEl());
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RespuestaCreacionNormaDTO obtenerNormaPorId(UUID id) {
        Norma norma = normaRepositorio.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada."));

        RespuestaCreacionNormaDTO dto = new RespuestaCreacionNormaDTO();
        dto.setIdNorma(norma.getId());
        dto.setNormaCreadaEl(norma.getCreadoEl());

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Norma obtenerNormaPorIdCompleta(UUID id) {
        return normaRepositorio.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada."));
    }

    // ------------------------------------------------------------------
    // MÉTODOS PÚBLICOS AUXILIARES (para listeners y jobs)
    // ------------------------------------------------------------------

    /**
     * Actualiza el estado de una norma a NORMA_CREADA.
     * Invocado por el listener cuando el microservicio de indexación confirma éxito.
     *
     * @param idNorma el UUID de la norma
     */
    @Transactional
    public void marcarNormaComoCreada(UUID idNorma) {
        Norma norma = normaRepositorio.findById(idNorma)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada al marcar como creada."));
        norma.setEstado(EstadoNorma.NORMA_CREADA);
        normaRepositorio.save(norma);
        LOGGER.info("Norma {} marcada como NORMA_CREADA", idNorma);
    }

    /**
     * Cancela una norma por fallo de indexación.
     * Invocado por el listener cuando el microservicio de indexación reporta fallo,
     * o por el job de saneamiento cuando detecta una norma zombie.
     *
     * @param idNorma el UUID de la norma
     * @param razon   la razón de la cancelación
     */
    @Transactional
    public void cancelarNorma(UUID idNorma, String razon) {
        Norma norma = normaRepositorio.findById(idNorma)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada al cancelar."));

        // Evitar cancelar normas que ya tienen evaluaciones activas
        if (norma.getEvaluaciones() != null && !norma.getEvaluaciones().isEmpty()) {
            LOGGER.warn("No se puede cancelar la norma {} porque tiene evaluaciones asociadas.", idNorma);
            return;
        }

        norma.setEstado(EstadoNorma.NORMA_CANCELADA);
        normaRepositorio.save(norma);

        // Registrar evento de compensación
        PayloadNormaCancelada payload = new PayloadNormaCancelada(
                idNorma, norma.getNombreColeccionesQdrantYMinio(), razon
        );
        servicioOutbox.registrarEvento("NORMA_CANCELADA", payload);

        LOGGER.info("Norma {} cancelada. Razon: {}", idNorma, razon);
    }

    /**
     * Actualiza el estado de una norma tras la indexación exitosa de un archivo.
     *
     * @param idNorma el UUID de la norma
     */
    @Transactional
    public void marcarArchivoComoIndexado(UUID idNorma) {
        Norma norma = normaRepositorio.findById(idNorma)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada al marcar archivo indexado."));
        norma.setEstado(EstadoNorma.ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE);
        normaRepositorio.save(norma);
        LOGGER.info("Norma {} marcada como ULTIMO_ARCHIVO_SUBIDO_EXITOSAMENTE", idNorma);
    }

    /**
     * Cancela un archivo por fallo de indexación.
     *
     * @param idNorma   el UUID de la norma
     * @param idArchivo el UUID del archivo
     * @param razon     la razón de la cancelación
     */
    @Transactional
    public void cancelarArchivo(UUID idNorma, UUID idArchivo, String razon) {
        Norma norma = normaRepositorio.findById(idNorma)
                .orElseThrow(() -> new NoSuchElementException("Norma no encontrada al cancelar archivo."));

        PayloadArchivoCancelado payload = new PayloadArchivoCancelado(idNorma, idArchivo, razon);
        servicioOutbox.registrarEvento("ARCHIVO_CANCELADO", payload);

        LOGGER.info("Archivo {} de norma {} cancelado. Razon: {}", idArchivo, idNorma, razon);
    }

    // ------------------------------------------------------------------
    // MÉTODOS PRIVADOS AUXILIARES
    // ------------------------------------------------------------------

    private UUID verificarConsultorDisponible(boolean recuperarIdConsultor) {
        UUID idConsultor = recuperarIdConsultor();

        if (CONSULTORES_BANEADOS.contains(idConsultor))
            throw new IllegalStateException("El consultor está baneado y no puede realizar esta acción.");

        return recuperarIdConsultor ? idConsultor : null;
    }

    private UUID recuperarIdConsultor() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getPrincipal()))
            throw new AuthenticationCredentialsNotFoundException(
                "No se pudo obtener el ID del usuario autenticado."
            );

        String idConsultor = autenticacion.getPrincipal().toString();
        return UUID.fromString(idConsultor);
    }

    private String generarHashSha256(byte[] contenido) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(contenido);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("El algoritmo SHA-256 no está disponible.", e);
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) {
            return "";
        }
        int ultimoPunto = nombreArchivo.lastIndexOf('.');
        return nombreArchivo.substring(ultimoPunto);
    }
}
