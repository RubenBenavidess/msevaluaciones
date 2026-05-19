package com.sistemasgaia.atlas.msevaluaciones.utilidades;

import org.springframework.web.multipart.MultipartFile;

/**
 * Interfaz para parseadores de documentos.
 * <p>
 * Define el contrato para validar archivos antes de su procesamiento.
 */
public interface IParseadorDocumentos {

    /**
     * Valida que el archivo cumpla con los requisitos del formato soportado.
     *
     * @param archivo el archivo a validar
     * @throws IllegalArgumentException si el archivo no es válido
     */
    void esValido(MultipartFile archivo);
}
