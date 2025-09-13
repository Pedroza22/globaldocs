package com.globaldocs.exceptions;

/**
 * Excepción para formatos de archivo no soportados
 * Se lanza cuando se intenta procesar un formato no reconocido
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class UnsupportedFormatException extends DocumentParseException {
    
    private static final long serialVersionUID = 1L;
    
    private final String unsupportedFormat;
    private final String[] supportedFormats;
    
    /**
     * Constructor básico con formato no soportado
     * 
     * @param unsupportedFormat Formato que no está soportado
     */
    public UnsupportedFormatException(String unsupportedFormat) {
        super(String.format("Formato no soportado: %s", unsupportedFormat));
        this.unsupportedFormat = unsupportedFormat;
        this.supportedFormats = new String[0];
    }
    
    /**
     * Constructor con formato no soportado y formatos soportados
     * 
     * @param unsupportedFormat Formato que no está soportado
     * @param supportedFormats Lista de formatos soportados
     */
    public UnsupportedFormatException(String unsupportedFormat, String[] supportedFormats) {
        super(String.format("Formato no soportado: %s. Formatos soportados: %s", 
              unsupportedFormat, String.join(", ", supportedFormats)));
        this.unsupportedFormat = unsupportedFormat;
        this.supportedFormats = supportedFormats != null ? supportedFormats.clone() : new String[0];
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje descriptivo del error
     * @param unsupportedFormat Formato que no está soportado
     * @param supportedFormats Lista de formatos soportados
     */
    public UnsupportedFormatException(String message, String unsupportedFormat, String[] supportedFormats) {
        super(message);
        this.unsupportedFormat = unsupportedFormat;
        this.supportedFormats = supportedFormats != null ? supportedFormats.clone() : new String[0];
    }
    
    /**
     * Constructor completo con información del documento
     * 
     * @param message Mensaje descriptivo del error
     * @param unsupportedFormat Formato que no está soportado
     * @param supportedFormats Lista de formatos soportados
     * @param documentId ID del documento
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     */
    public UnsupportedFormatException(String message, String unsupportedFormat, String[] supportedFormats,
                                     String documentId, String fileName, String errorCode) {
        super(message, documentId, fileName, errorCode);
        this.unsupportedFormat = unsupportedFormat;
        this.supportedFormats = supportedFormats != null ? supportedFormats.clone() : new String[0];
    }
    
    /**
     * Constructor con causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     * @param unsupportedFormat Formato que no está soportado
     * @param supportedFormats Lista de formatos soportados
     */
    public UnsupportedFormatException(String message, Throwable cause, String unsupportedFormat, 
                                     String[] supportedFormats) {
        super(message, cause);
        this.unsupportedFormat = unsupportedFormat;
        this.supportedFormats = supportedFormats != null ? supportedFormats.clone() : new String[0];
    }
    
    /**
     * Obtiene el formato no soportado
     */
    public String getUnsupportedFormat() {
        return unsupportedFormat;
    }
    
    /**
     * Obtiene la lista de formatos soportados
     */
    public String[] getSupportedFormats() {
        return supportedFormats.clone();
    }
    
    /**
     * Verifica si hay formatos soportados disponibles
     */
    public boolean hasSupportedFormats() {
        return supportedFormats.length > 0;
    }
    
    /**
     * Obtiene el número de formatos soportados
     */
    public int getSupportedFormatCount() {
        return supportedFormats.length;
    }
    
    /**
     * Verifica si un formato específico está soportado
     * 
     * @param format Formato a verificar
     * @return true si está soportado, false en caso contrario
     */
    public boolean isFormatSupported(String format) {
        if (format == null || supportedFormats.length == 0) {
            return false;
        }
        
        String normalizedFormat = format.toLowerCase().trim();
        for (String supportedFormat : supportedFormats) {
            if (supportedFormat.toLowerCase().equals(normalizedFormat)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Obtiene una sugerencia de formato alternativo
     * 
     * @return Formato alternativo sugerido o null si no hay alternativas
     */
    public String getSuggestedAlternative() {
        if (supportedFormats.length == 0) {
            return null;
        }
        
        // Lógica simple para sugerir alternativas
        if (unsupportedFormat != null) {
            String normalizedUnsupported = unsupportedFormat.toLowerCase();
            
            // Sugerencias específicas basadas en el formato no soportado
            if (normalizedUnsupported.contains("doc")) {
                for (String format : supportedFormats) {
                    if (format.toLowerCase().contains("doc")) {
                        return format;
                    }
                }
            }
            
            if (normalizedUnsupported.contains("xls")) {
                for (String format : supportedFormats) {
                    if (format.toLowerCase().contains("xls")) {
                        return format;
                    }
                }
            }
            
            if (normalizedUnsupported.contains("txt")) {
                for (String format : supportedFormats) {
                    if (format.toLowerCase().contains("txt") || 
                        format.toLowerCase().contains("md") || 
                        format.toLowerCase().contains("csv")) {
                        return format;
                    }
                }
            }
        }
        
        // Si no hay sugerencia específica, retornar el primer formato soportado
        return supportedFormats[0];
    }
    
    /**
     * Obtiene un mensaje de ayuda con sugerencias
     */
    public String getHelpMessage() {
        StringBuilder help = new StringBuilder();
        help.append("Formato no soportado: ").append(unsupportedFormat).append("\n");
        
        if (hasSupportedFormats()) {
            help.append("Formatos soportados: ").append(String.join(", ", supportedFormats)).append("\n");
            
            String suggestion = getSuggestedAlternative();
            if (suggestion != null) {
                help.append("Sugerencia: Intente usar el formato ").append(suggestion);
            }
        } else {
            help.append("No hay formatos soportados disponibles.");
        }
        
        return help.toString();
    }
    
    @Override
    public String toString() {
        return getHelpMessage();
    }
}
