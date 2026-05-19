package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento ARCHIVO_INDEXADO.
 * <p>
 * Publicado por el microservicio de indexación como respuesta exitosa
 * tras procesar el archivo PDF y extraer su contenido para Qdrant.
 */
public class PayloadArchivoIndexado {

    private UUID idNorma;
    private UUID idArchivo;
    private boolean exito;

    public PayloadArchivoIndexado() {
    }

    public PayloadArchivoIndexado(UUID idNorma, UUID idArchivo, boolean exito) {
        this.idNorma = idNorma;
        this.idArchivo = idArchivo;
        this.exito = exito;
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

    public boolean isExito() {
        return exito;
    }

    public void setExito(boolean exito) {
        this.exito = exito;
    }
}
