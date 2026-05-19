package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento NORMA_INDEXADA.
 * <p>
 * Publicado por el microservicio de indexación como respuesta exitosa
 * tras crear la colección en Qdrant.
 */
public class PayloadNormaIndexada {

    private UUID idNorma;
    private boolean exito;
    private String mensaje;

    public PayloadNormaIndexada() {
    }

    public PayloadNormaIndexada(UUID idNorma, boolean exito, String mensaje) {
        this.idNorma = idNorma;
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public UUID getIdNorma() {
        return idNorma;
    }

    public void setIdNorma(UUID idNorma) {
        this.idNorma = idNorma;
    }

    public boolean isExito() {
        return exito;
    }

    public void setExito(boolean exito) {
        this.exito = exito;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
