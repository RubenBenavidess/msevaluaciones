package com.sistemasgaia.atlas.msevaluaciones.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de respuesta tras la carga exitosa de un archivo a una norma.
 */
public class RespuestaCargaArchivoANormaDTO {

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
