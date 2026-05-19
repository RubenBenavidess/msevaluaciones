package com.sistemasgaia.atlas.msevaluaciones.utilidades;

/**
 * Fábrica de parseadores de documentos.
 * <p>
 * Crea instancias de parseadores según la extensión del archivo.
 * Actualmente soporta archivos PDF.
 */
public class FabricaParseadorDocumentos {

    /**
     * Crea un parseador apropiado según la extensión del archivo.
     *
     * @param extension la extensión del archivo (ej. ".pdf")
     * @return una instancia de {@link IParseadorDocumentos}
     * @throws UnsupportedOperationException si el formato no está soportado
     */
    public IParseadorDocumentos crearParseador(String extension) {
        return switch (extension.toLowerCase()) {
            case ".pdf" -> new ParseadorDocumentosPDF();
            // Aquí se pueden agregar otros formatos en el futuro:
            // case ".docx" -> new ParseadorDocumentosDOCX();
            // case ".txt" -> new ParseadorDocumentosTXT();
            default -> throw new UnsupportedOperationException(
                    "El formato " + extension + " no está soportado. Actualmente solo se admiten archivos PDF."
            );
        };
    }
}
