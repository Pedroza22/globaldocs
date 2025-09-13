package com.globaldocs.adapter;
import com.globaldocs.model.Document;
import com.globaldocs.exceptions.DocumentParseException;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Implementación del lector para archivos de texto plano
 * Maneja archivos .txt, .md, .csv
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class PlainTextReader implements DocumentReader {
    
    private static final String[] SUPPORTED_FORMATS = {"txt", "md", "csv"};
    private static final String READER_NAME = "Plain Text Reader";
    private static final String VERSION = "1.0";
    
    // Patrones para validación básica
    private static final Pattern CSV_PATTERN = Pattern.compile(".*,.*");
    
    @Override
    public String readDocument(Document document) throws DocumentParseException {
        if (document == null) {
            throw new DocumentParseException("El documento no puede ser nulo");
        }
        
        if (document.getContent() == null || document.getContent().trim().isEmpty()) {
            throw new DocumentParseException("El contenido del documento está vacío");
        }
        
        // Validar estructura antes de procesar
        validateStructure(document);
        
        String content = document.getContent();
        String extension = document.getFileExtension();
        
        // Procesar según el tipo de archivo
        switch (extension.toLowerCase()) {
            case "csv":
                return processCsvContent(content);
            case "md":
                return processMarkdownContent(content);
            case "txt":
            default:
                return processPlainTextContent(content);
        }
    }
    
    @Override
    public boolean canHandle(String fileExtension) {
        if (fileExtension == null || fileExtension.trim().isEmpty()) {
            return false;
        }
        
        String normalizedExtension = fileExtension.toLowerCase().trim();
        return Arrays.stream(SUPPORTED_FORMATS)
                .anyMatch(format -> format.equals(normalizedExtension));
    }
    
    @Override
    public String[] getSupportedFormats() {
        return SUPPORTED_FORMATS.clone();
    }
    
    @Override
    public boolean validateStructure(Document document) throws DocumentParseException {
        if (document == null) {
            throw new DocumentParseException("El documento no puede ser nulo");
        }
        
        String content = document.getContent();
        if (content == null || content.trim().isEmpty()) {
            throw new DocumentParseException("El contenido del documento está vacío");
        }
        
        String extension = document.getFileExtension();
        
        // Validaciones específicas por tipo
        switch (extension.toLowerCase()) {
            case "csv":
                return validateCsvStructure(content);
            case "md":
                return validateMarkdownStructure(content);
            case "txt":
                return validateTextStructure(content);
            default:
                return true; // Para otros formatos de texto, validación básica
        }
    }
    
    @Override
    public String extractMetadata(Document document) throws DocumentParseException {
        if (document == null) {
            throw new DocumentParseException("El documento no puede ser nulo");
        }
        
        StringBuilder metadata = new StringBuilder();
        metadata.append("{");
        metadata.append("\"reader\": \"").append(getReaderName()).append("\", ");
        metadata.append("\"version\": \"").append(getVersion()).append("\", ");
        metadata.append("\"fileExtension\": \"").append(document.getFileExtension()).append("\", ");
        metadata.append("\"fileSize\": ").append(document.getFileSize()).append(", ");
        metadata.append("\"lineCount\": ").append(countLines(document.getContent())).append(", ");
        metadata.append("\"wordCount\": ").append(countWords(document.getContent()));
        
        // Metadatos específicos por tipo
        String extension = document.getFileExtension();
        switch (extension.toLowerCase()) {
            case "csv":
                metadata.append(", ").append(extractCsvMetadata(document.getContent()));
                break;
            case "md":
                metadata.append(", ").append(extractMarkdownMetadata(document.getContent()));
                break;
        }
        
        metadata.append("}");
        return metadata.toString();
    }
    
    @Override
    public String getReaderName() {
        return READER_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    /**
     * Procesa contenido CSV
     */
    private String processCsvContent(String content) {
        // Limpiar y normalizar el contenido CSV
        return content.trim()
                .replaceAll("\\r\\n", "\n")  // Normalizar saltos de línea
                .replaceAll("\\r", "\n");    // Normalizar saltos de línea
    }
    
    /**
     * Procesa contenido Markdown
     */
    private String processMarkdownContent(String content) {
        // Limpiar y normalizar el contenido Markdown
        return content.trim()
                .replaceAll("\\r\\n", "\n")  // Normalizar saltos de línea
                .replaceAll("\\r", "\n");    // Normalizar saltos de línea
    }
    
    /**
     * Procesa contenido de texto plano
     */
    private String processPlainTextContent(String content) {
        // Limpiar y normalizar el contenido de texto
        return content.trim()
                .replaceAll("\\r\\n", "\n")  // Normalizar saltos de línea
                .replaceAll("\\r", "\n");    // Normalizar saltos de línea
    }
    
    /**
     * Valida estructura CSV
     */
    private boolean validateCsvStructure(String content) throws DocumentParseException {
        String[] lines = content.split("\n");
        if (lines.length < 1) {
            throw new DocumentParseException("El archivo CSV debe tener al menos una línea");
        }
        
        // Verificar que la primera línea tenga comas (header)
        if (!CSV_PATTERN.matcher(lines[0]).matches()) {
            throw new DocumentParseException("El archivo CSV debe tener un formato válido con comas");
        }
        
        return true;
    }
    
    /**
     * Valida estructura Markdown
     */
    private boolean validateMarkdownStructure(String content) throws DocumentParseException {
        // Validación básica de Markdown
        if (content.trim().isEmpty()) {
            throw new DocumentParseException("El archivo Markdown no puede estar vacío");
        }
        
        return true;
    }
    
    /**
     * Valida estructura de texto plano
     */
    private boolean validateTextStructure(String content) throws DocumentParseException {
        if (content.trim().isEmpty()) {
            throw new DocumentParseException("El archivo de texto no puede estar vacío");
        }
        
        return true;
    }
    
    /**
     * Cuenta las líneas del contenido
     */
    private int countLines(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        return content.split("\n").length;
    }
    
    /**
     * Cuenta las palabras del contenido
     */
    private int countWords(String content) {
        if (content == null || content.trim().isEmpty()) {
            return 0;
        }
        return content.trim().split("\\s+").length;
    }
    
    /**
     * Extrae metadatos específicos de CSV
     */
    private String extractCsvMetadata(String content) {
        String[] lines = content.split("\n");
        int columnCount = lines.length > 0 ? lines[0].split(",").length : 0;
        
        return "\"csvColumns\": " + columnCount + ", \"csvRows\": " + lines.length;
    }
    
    /**
     * Extrae metadatos específicos de Markdown
     */
    private String extractMarkdownMetadata(String content) {
        int headerCount = (int) content.lines()
                .filter(line -> line.trim().startsWith("#"))
                .count();
        
        int linkCount = (int) content.lines()
                .filter(line -> line.contains("[") && line.contains("]"))
                .count();
        
        return "\"markdownHeaders\": " + headerCount + ", \"markdownLinks\": " + linkCount;
    }
}
