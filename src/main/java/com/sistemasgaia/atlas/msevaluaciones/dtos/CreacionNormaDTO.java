package com.sistemasgaia.atlas.msevaluaciones.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO para la creación de una nueva norma en el sistema.
 * <p>
 * El nombre de la colección se sanitiza para ser compatible con MinIO (bucket) y Qdrant (colección),
 * permitiendo solo letras minúsculas, números, guiones bajos y guiones medios.
 */
public class CreacionNormaDTO {

    @NotBlank(message = "El nombre de la norma es obligatorio.")
    private String nombreNorma;

    @NotBlank(message = "El nombre de la colección es obligatorio.")
    @Pattern(
            regexp = "^[a-z0-9_-]+$",
            message = "El nombre de la colección solo puede contener letras minúsculas, números, guiones bajos y guiones medios."
    )
    private String nombreColeccion;

    public String getNombreNorma() {
        return nombreNorma;
    }

    public void setNombreNorma(String nombreNorma) {
        this.nombreNorma = nombreNorma;
    }

    public String getNombreColeccion() {
        return nombreColeccion;
    }

    public void setNombreColeccion(String nombreColeccion) {
        this.nombreColeccion = nombreColeccion;
    }
}
