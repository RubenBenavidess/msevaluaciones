package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.util.UUID;

/**
 * Payload del evento NORMA_INDEXACION_FALLIDA.
 * <p>
 * Publicado por el microservicio de indexación cuando no puede crear
 * la colección en Qdrant, para que el microservicio de evaluaciones cancele la norma.
 */
public class PayloadNormaIndexacionFallida {

    private UUID idNorma;
    private String razon;

    public PayloadNormaIndexacionFallida() {
    }

    public PayloadNormaIndexacionFallida(UUID idNorma, String razon) {
        this.idNorma = idNorma;
        this.razon = razon;
    }

    public UUID getIdNorma() {
        return idNorma;
    }

    public void setIdNorma(UUID idNorma) {
        this.idNorma = idNorma;
    }

    public String getRazon() {
        return razon;
    }

    public void setRazon(String razon) {
        this.razon = razon;
    }
}
