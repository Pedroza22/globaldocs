package com.globaldocs.adapter;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.DocumentParseException;
import java.util.Arrays;

/**
 * Implementación del lector para archivos binarios genéricos
 * Maneja archivos .pdf, .doc, .docx, .xlsx
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class GenericBinaryReader implements DocumentReader {
    
    private static final String[] SUPPORTED_FORMATS = {"pdf", "doc", "docx", "xlsx"};
    private static final String READER_NAME = "Generic Binary Reader";
    private static final String VERSION = "1.0";
    
    // Tamaños mínimos y máximos para validación
    private static final long MIN_FILE_SIZE = 100; // 100 bytes
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50 MB
    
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
            case "pdf":
                return processPdfContent(content);
            case "doc":
            case "docx":
                return processWordContent(content);
            case "xlsx":
                return processExcelContent(content);
            default:
                return processGenericBinaryContent(content);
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
        
        // Validar tamaño del archivo
        long fileSize = document.getFileSize();
        if (fileSize < MIN_FILE_SIZE) {
            throw new DocumentParseException("El archivo es demasiado pequeño para ser válido");
        }
        
        if (fileSize > MAX_FILE_SIZE) {
            throw new DocumentParseException("El archivo es demasiado grande para procesar");
        }
        
        String extension = document.getFileExtension();
        
        // Validaciones específicas por tipo
        switch (extension.toLowerCase()) {
            case "pdf":
                return validatePdfStructure(content);
            case "doc":
            case "docx":
                return validateWordStructure(content);
            case "xlsx":
                return validateExcelStructure(content);
            default:
                return validateGenericBinaryStructure(content);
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
        metadata.append("\"contentLength\": ").append(document.getContent().length());
        
        // Metadatos específicos por tipo
        String extension = document.getFileExtension();
        switch (extension.toLowerCase()) {
            case "pdf":
                metadata.append(", ").append(extractPdfMetadata(document.getContent()));
                break;
            case "doc":
            case "docx":
                metadata.append(", ").append(extractWordMetadata(document.getContent()));
                break;
            case "xlsx":
                metadata.append(", ").append(extractExcelMetadata(document.getContent()));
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
     * Procesa contenido PDF
     */
    private String processPdfContent(String content) {
        // Simulación de procesamiento PDF
        // En una implementación real, se usaría una librería como Apache PDFBox
        return "[PDF Content] " + content.substring(0, Math.min(100, content.length())) + "...";
    }
    
    /**
     * Procesa contenido de Word
     */
    private String processWordContent(String content) {
        // Simulación de procesamiento Word
        // En una implementación real, se usaría Apache POI
        return "[Word Content] " + content.substring(0, Math.min(100, content.length())) + "...";
    }
    
    /**
     * Procesa contenido de Excel
     */
    private String processExcelContent(String content) {
        // Simulación de procesamiento Excel
        // En una implementación real, se usaría Apache POI
        return "[Excel Content] " + content.substring(0, Math.min(100, content.length())) + "...";
    }
    
    /**
     * Procesa contenido binario genérico
     */
    private String processGenericBinaryContent(String content) {
        return "[Binary Content] " + content.substring(0, Math.min(50, content.length())) + "...";
    }
    
    /**
     * Valida estructura PDF
     */
    private boolean validatePdfStructure(String content) throws DocumentParseException {
        // Validación básica de PDF (debe comenzar con %PDF)
        if (!content.startsWith("%PDF")) {
            throw new DocumentParseException("El archivo no parece ser un PDF válido");
        }
        
        return true;
    }
    
    /**
     * Valida estructura de Word
     */
    private boolean validateWordStructure(String content) throws DocumentParseException {
        // Validación básica de archivos Word
        if (content.length() < 100) {
            throw new DocumentParseException("El archivo Word parece estar corrupto o vacío");
        }
        
        return true;
    }
    
    /**
     * Valida estructura de Excel
     */
    private boolean validateExcelStructure(String content) throws DocumentParseException {
        // Validación básica de archivos Excel
        if (content.length() < 100) {
            throw new DocumentParseException("El archivo Excel parece estar corrupto o vacío");
        }
        
        return true;
    }
    
    /**
     * Valida estructura binaria genérica
     */
    private boolean validateGenericBinaryStructure(String content) throws DocumentParseException {
        // Validación básica para archivos binarios
        if (content.length() < 50) {
            throw new DocumentParseException("El archivo binario parece estar corrupto o vacío");
        }
        
        return true;
    }
    
    /**
     * Extrae metadatos específicos de PDF
     */
    private String extractPdfMetadata(String content) {
        // Simulación de extracción de metadatos PDF
        int pageCount = estimatePageCount(content);
        return "\"pdfPages\": " + pageCount + ", \"pdfVersion\": \"1.4\"";
    }
    
    /**
     * Extrae metadatos específicos de Word
     */
    private String extractWordMetadata(String content) {
        // Simulación de extracción de metadatos Word
        int wordCount = estimateWordCount(content);
        return "\"wordCount\": " + wordCount + ", \"documentType\": \"Word Document\"";
    }
    
    /**
     * Extrae metadatos específicos de Excel
     */
    private String extractExcelMetadata(String content) {
        // Simulación de extracción de metadatos Excel
        int sheetCount = estimateSheetCount(content);
        return "\"excelSheets\": " + sheetCount + ", \"documentType\": \"Excel Workbook\"";
    }
    
    /**
     * Estima el número de páginas en un PDF
     */
    private int estimatePageCount(String content) {
        // Simulación simple basada en el tamaño del contenido
        return Math.max(1, content.length() / 5000);
    }
    
    /**
     * Estima el número de palabras en un documento Word
     */
    private int estimateWordCount(String content) {
        // Simulación simple basada en el tamaño del contenido
        return Math.max(1, content.length() / 5);
    }
    
    /**
     * Estima el número de hojas en un Excel
     */
    private int estimateSheetCount(String content) {
        // Simulación simple basada en el tamaño del contenido
        return Math.max(1, content.length() / 10000);
    }
}
