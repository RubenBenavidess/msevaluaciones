package com.sistemasgaia.atlas.msevaluaciones.eventos.payloads;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payload del evento NORMA_CREADA.
 * <p>
 * Publicado por el microservicio de evaluaciones hacia el microservicio de indexación
 * para que cree la colección correspondiente en Qdrant.
 */
public class PayloadNormaCreada {

    private UUID idNorma;
    private String nombreColeccion;
    private UUID usuarioId;
    private LocalDateTime creadoEl;

    public PayloadNormaCreada() {
    }

    public PayloadNormaCreada(UUID idNorma, String nombreColeccion, UUID usuarioId, LocalDateTime creadoEl) {
        this.idNorma = idNorma;
        this.nombreColeccion = nombreColeccion;
        this.usuarioId = usuarioId;
        this.creadoEl = creadoEl;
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

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getCreadoEl() {
        return creadoEl;
    }

    public void setCreadoEl(LocalDateTime creadoEl) {
        this.creadoEl = creadoEl;
    }
}
