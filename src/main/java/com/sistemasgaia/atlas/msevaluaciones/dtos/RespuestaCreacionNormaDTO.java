package com.sistemasgaia.atlas.msevaluaciones.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de respuesta tras la creación exitosa de una norma.
 */
public class RespuestaCreacionNormaDTO {

    private UUID idNorma;
    private LocalDateTime normaCreadaEl;

    public UUID getIdNorma() {
        return idNorma;
    }

    public void setIdNorma(UUID idNorma) {
        this.idNorma = idNorma;
    }

    public LocalDateTime getNormaCreadaEl() {
        return normaCreadaEl;
    }

    public void setNormaCreadaEl(LocalDateTime normaCreadaEl) {
        this.normaCreadaEl = normaCreadaEl;
    }
}
