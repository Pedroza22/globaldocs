package com.globaldocs.adapter;

import com.globaldocs.exceptions.UnsupportedFormatException;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory para crear lectores de documentos apropiados
 * Implementa el patrón Factory Method para la selección de lectores
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class DocumentReaderFactory {
    
    private static final Map<String, DocumentReader> READER_REGISTRY = new HashMap<>();
    
    // Registro estático de lectores disponibles
    static {
        PlainTextReader plainTextReader = new PlainTextReader();
        GenericBinaryReader binaryReader = new GenericBinaryReader();
        
        // Registrar lectores para formatos de texto
        for (String format : plainTextReader.getSupportedFormats()) {
            READER_REGISTRY.put(format.toLowerCase(), plainTextReader);
        }
        
        // Registrar lectores para formatos binarios
        for (String format : binaryReader.getSupportedFormats()) {
            READER_REGISTRY.put(format.toLowerCase(), binaryReader);
        }
    }
    
    /**
     * Crea un lector apropiado para el formato de archivo especificado
     * 
     * @param fileExtension Extensión del archivo (sin el punto)
     * @return DocumentReader apropiado para el formato
     * @throws UnsupportedFormatException Si el formato no está soportado
     */
    public static DocumentReader createReader(String fileExtension) throws UnsupportedFormatException {
        if (fileExtension == null || fileExtension.trim().isEmpty()) {
            throw new UnsupportedFormatException("La extensión del archivo no puede ser nula o vacía");
        }
        
        String normalizedExtension = fileExtension.toLowerCase().trim();
        DocumentReader reader = READER_REGISTRY.get(normalizedExtension);
        
        if (reader == null) {
            throw new UnsupportedFormatException(
                String.format("Formato de archivo no soportado: %s. Formatos soportados: %s", 
                    fileExtension, getSupportedFormats()));
        }
        
        return reader;
    }
    
    /**
     * Verifica si un formato está soportado
     * 
     * @param fileExtension Extensión del archivo
     * @return true si está soportado, false en caso contrario
     */
    public static boolean isFormatSupported(String fileExtension) {
        if (fileExtension == null || fileExtension.trim().isEmpty()) {
            return false;
        }
        
        String normalizedExtension = fileExtension.toLowerCase().trim();
        return READER_REGISTRY.containsKey(normalizedExtension);
    }
    
    /**
     * Obtiene todos los formatos soportados
     * 
     * @return Array de extensiones soportadas
     */
    public static String[] getSupportedFormats() {
        return READER_REGISTRY.keySet().toArray(new String[0]);
    }
    
    /**
     * Obtiene información sobre los lectores registrados
     * 
     * @return Map con información de cada lector
     */
    public static Map<String, String> getReaderInfo() {
        Map<String, String> readerInfo = new HashMap<>();
        
        // Obtener información única de cada lector
        READER_REGISTRY.values().stream()
            .distinct()
            .forEach(reader -> {
                String key = reader.getReaderName();
                String value = String.format("%s v%s - Formatos: %s", 
                    reader.getReaderName(), 
                    reader.getVersion(),
                    String.join(", ", reader.getSupportedFormats()));
                readerInfo.put(key, value);
            });
        
        return readerInfo;
    }
    
    /**
     * Registra un nuevo lector para formatos específicos
     * 
     * @param reader Lector a registrar
     * @param formats Formatos que maneja el lector
     */
    public static void registerReader(DocumentReader reader, String... formats) {
        if (reader == null) {
            throw new IllegalArgumentException("El lector no puede ser nulo");
        }
        
        if (formats == null || formats.length == 0) {
            throw new IllegalArgumentException("Debe especificar al menos un formato");
        }
        
        for (String format : formats) {
            if (format != null && !format.trim().isEmpty()) {
                READER_REGISTRY.put(format.toLowerCase().trim(), reader);
            }
        }
    }
    
    /**
     * Desregistra un lector para formatos específicos
     * 
     * @param formats Formatos a desregistrar
     */
    public static void unregisterReader(String... formats) {
        if (formats == null || formats.length == 0) {
            return;
        }
        
        for (String format : formats) {
            if (format != null && !format.trim().isEmpty()) {
                READER_REGISTRY.remove(format.toLowerCase().trim());
            }
        }
    }
    
    /**
     * Obtiene estadísticas de los lectores registrados
     * 
     * @return String con estadísticas
     */
    public static String getStatistics() {
        int totalFormats = READER_REGISTRY.size();
        int uniqueReaders = (int) READER_REGISTRY.values().stream().distinct().count();
        
        StringBuilder stats = new StringBuilder();
        stats.append("=== Estadísticas de DocumentReaderFactory ===\n");
        stats.append("Total formatos soportados: ").append(totalFormats).append("\n");
        stats.append("Total lectores únicos: ").append(uniqueReaders).append("\n");
        stats.append("Formatos: ").append(String.join(", ", getSupportedFormats())).append("\n");
        
        return stats.toString();
    }
    
    /**
     * Limpia el registro de lectores (útil para testing)
     */
    public static void clearRegistry() {
        READER_REGISTRY.clear();
    }
    
    /**
     * Reinicializa el registro con los lectores por defecto
     */
    public static void resetToDefaults() {
        clearRegistry();
        
        // Re-registrar lectores por defecto
        PlainTextReader plainTextReader = new PlainTextReader();
        GenericBinaryReader binaryReader = new GenericBinaryReader();
        
        for (String format : plainTextReader.getSupportedFormats()) {
            READER_REGISTRY.put(format.toLowerCase(), plainTextReader);
        }
        
        for (String format : binaryReader.getSupportedFormats()) {
            READER_REGISTRY.put(format.toLowerCase(), binaryReader);
        }
    }
}
