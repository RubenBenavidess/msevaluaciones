package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento ARCHIVO_SUBIDO.
 * <p>
 * Publicado por el microservicio de evaluaciones hacia el microservicio de indexación
 * para que procese y extraiga contenido del PDF subido a MinIO.
 */
public class PayloadArchivoSubido {

    private UUID idNorma;
    private UUID idArchivo;
    private String nombreColeccion;
    private String hashArchivo;
    private String rutaAlmacenamiento;

    public PayloadArchivoSubido() {
    }

    public PayloadArchivoSubido(UUID idNorma, UUID idArchivo, String nombreColeccion, String hashArchivo, String rutaAlmacenamiento) {
        this.idNorma = idNorma;
        this.idArchivo = idArchivo;
        this.nombreColeccion = nombreColeccion;
        this.hashArchivo = hashArchivo;
        this.rutaAlmacenamiento = rutaAlmacenamiento;
    }

    public UUID getIdNorma() {
        return idNorma;
    }

    public void setIdNorma(UUID idNorma) {
        this.idNorma = idNorma;
    }

    public UUID getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(UUID idArchivo) {
        this.idArchivo = idArchivo;
    }

    public String getNombreColeccion() {
        return nombreColeccion;
    }

    public void setNombreColeccion(String nombreColeccion) {
        this.nombreColeccion = nombreColeccion;
    }

    public String getHashArchivo() {
        return hashArchivo;
    }

    public void setHashArchivo(String hashArchivo) {
        this.hashArchivo = hashArchivo;
    }

    public String getRutaAlmacenamiento() {
        return rutaAlmacenamiento;
    }

    public void setRutaAlmacenamiento(String rutaAlmacenamiento) {
        this.rutaAlmacenamiento = rutaAlmacenamiento;
    }
}
