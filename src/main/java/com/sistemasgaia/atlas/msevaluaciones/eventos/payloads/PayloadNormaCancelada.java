package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento NORMA_CANCELADA.
 * <p>
 * Publicado por el microservicio de evaluaciones para notificar
 * al microservicio de indexación que debe eliminar la colección en Qdrant.
 */
public class PayloadNormaCancelada {

    private UUID idNorma;
    private String nombreColeccion;
    private String razon;

    public PayloadNormaCancelada() {
    }

    public PayloadNormaCancelada(UUID idNorma, String nombreColeccion, String razon) {
        this.idNorma = idNorma;
        this.nombreColeccion = nombreColeccion;
        this.razon = razon;
    }

    public UUID getIdNorma() {
        return idNorma;
    }

    public void setIdNorma(UUID idNorma) {
        this.idNorma = idNorma;
    }

    public String getNombreColeccion() {
        return nombreColeccion;
    }

    public void setNombreColeccion(String nombreColeccion) {
        this.nombreColeccion = nombreColeccion;
    }

    public String getRazon() {
        return razon;
    }

    public void setRazon(String razon) {
        this.razon = razon;
    }
}
