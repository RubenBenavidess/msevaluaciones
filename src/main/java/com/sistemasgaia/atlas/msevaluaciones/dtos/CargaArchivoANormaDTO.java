package com.sistemasgaia.atlas.msevaluaciones.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO para la carga de un archivo PDF asociado a una norma existente.
 */
public class CargaArchivoANormaDTO {

    @NotNull(message = "Debe adjuntar un archivo PDF.")
    private MultipartFile archivo;

    @NotBlank(message = "El nombre de la colección es obligatorio.")
    private String nombreColeccionesQdrantYMinio;

    public MultipartFile getArchivo() {
        return archivo;
    }

    public void setArchivo(MultipartFile archivo) {
        this.archivo = archivo;
    }

    public String getNombreColeccionesQdrantYMinio() {
        return nombreColeccionesQdrantYMinio;
    }

    public void setNombreColeccionesQdrantYMinio(String nombreColeccionesQdrantYMinio) {
        this.nombreColeccionesQdrantYMinio = nombreColeccionesQdrantYMinio;
    }
}
