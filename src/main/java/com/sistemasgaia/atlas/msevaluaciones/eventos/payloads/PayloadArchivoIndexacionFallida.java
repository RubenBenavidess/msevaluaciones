package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento ARCHIVO_INDEXACION_FALLIDA.
 * <p>
 * Publicado por el microservicio de indexación cuando no puede procesar
 * el archivo PDF, para que el microservicio de evaluaciones cancele el archivo.
 */
public class PayloadArchivoIndexacionFallida {

    private UUID idNorma;
    private UUID idArchivo;
    private String razon;

    public PayloadArchivoIndexacionFallida() {
    }

    public PayloadArchivoIndexacionFallida(UUID idNorma, UUID idArchivo, String razon) {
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
