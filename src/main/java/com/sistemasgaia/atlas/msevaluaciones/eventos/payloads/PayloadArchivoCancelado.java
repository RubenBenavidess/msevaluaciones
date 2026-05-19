package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento ARCHIVO_CANCELADO.
 * <p>
 * Publicado por el microservicio de evaluaciones para notificar
 * al microservicio de indexación que debe eliminar el contenido indexado del archivo.
 */
public class PayloadArchivoCancelado {

    private UUID idNorma;
    private UUID idArchivo;
    private String razon;

    public PayloadArchivoCancelado() {
    }

    public PayloadArchivoCancelado(UUID idNorma, UUID idArchivo, String razon) {
        this.idNorma = idNorma;
        this.idArchivo = idArchivo;
        this.razon = razon;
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

    public String getRazon() {
        return razon;
    }

    public void setRazon(String razon) {
        this.razon = razon;
    }
}
