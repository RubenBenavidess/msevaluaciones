package com.sistemasgaia.atlas.msevaluaciones.utilidades;

import org.springframework.web.multipart.MultipartFile;

/**
 * Parseador y validador de documentos PDF.
 * <p>
 * Realiza validaciones de Content-Type, extensión y tamaño máximo permitido.
 * En un entorno productivo se podría leer la cabecera (magic numbers) del archivo
 * para asegurar que realmente es un PDF válido.
 */
public class ParseadorDocumentosPDF implements IParseadorDocumentos {

    /** Tamaño máximo permitido: 50 MB. */
    private static final long TAMANIO_MAXIMO_BYTES = 50L * 1024 * 1024;

    @Override
    public void esValido(MultipartFile archivo) {
        // Validación de Content-Type y extensión
        if (
                !"application/pdf".equals(archivo.getContentType()) ||
                !".pdf".equalsIgnoreCase(obtenerExtension(archivo.getOriginalFilename()))
        ) {
            throw new IllegalArgumentException("El archivo debe ser un PDF válido.");
        }

        // Validación de tamaño máximo
        if (archivo.getSize() > TAMANIO_MAXIMO_BYTES) {
            throw new IllegalArgumentException(
                    "El archivo PDF es demasiado grande. El tamaño máximo permitido es de 50 MB."
            );
        }
    }

    /**
     * Obtiene la extensión de un nombre de archivo.
     *
     * @param nombreArchivo el nombre del archivo
     * @return la extensión incluyendo el punto, o cadena vacía si no tiene extensión
     */
    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) {
            return "";
        }
        int ultimoPunto = nombreArchivo.lastIndexOf('.');
        return nombreArchivo.substring(ultimoPunto);
    }
}
