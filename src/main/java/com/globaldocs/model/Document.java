package com.globaldocs.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Clase que representa un documento empresarial
 * Contiene toda la información necesaria para el procesamiento
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class Document {
    
    private String fileName;
    private DocumentType type;
    private Country country;
    private String content;
    private LocalDateTime uploadDate;
    private long fileSize;
    private String filePath;
    
    /**
     * Constructor principal para crear un documento
     * 
     * @param fileName Nombre del archivo
     * @param type Tipo de documento
     * @param country País de origen
     * @param content Contenido del documento
     */
    public Document(String fileName, DocumentType type, Country country, String content) {
        this.fileName = Objects.requireNonNull(fileName, "El nombre del archivo no puede ser nulo");
        this.type = Objects.requireNonNull(type, "El tipo de documento no puede ser nulo");
        this.country = Objects.requireNonNull(country, "El país no puede ser nulo");
        this.content = Objects.requireNonNull(content, "El contenido no puede ser nulo");
        this.uploadDate = LocalDateTime.now();
        this.fileSize = content.length();
    }
    
    /**
     * Constructor completo con todos los parámetros
     */
    public Document(String fileName, DocumentType type, Country country, String content, 
                   LocalDateTime uploadDate, long fileSize, String filePath) {
        this(fileName, type, country, content);
        this.uploadDate = uploadDate != null ? uploadDate : LocalDateTime.now();
        this.fileSize = fileSize;
        this.filePath = filePath;
    }
    
    // Getters
    public String getFileName() {
        return fileName;
    }
    
    public DocumentType getType() {
        return type;
    }
    
    public Country getCountry() {
        return country;
    }
    
    public String getContent() {
        return content;
    }
    
    public LocalDateTime getUploadDate() {
        return uploadDate;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    // Setters
    public void setFileName(String fileName) {
        this.fileName = Objects.requireNonNull(fileName, "El nombre del archivo no puede ser nulo");
    }
    
    public void setType(DocumentType type) {
        this.type = Objects.requireNonNull(type, "El tipo de documento no puede ser nulo");
    }
    
    public void setCountry(Country country) {
        this.country = Objects.requireNonNull(country, "El país no puede ser nulo");
    }
    
    public void setContent(String content) {
        this.content = Objects.requireNonNull(content, "El contenido no puede ser nulo");
        this.fileSize = content.length();
    }
    
    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    /**
     * Obtiene la extensión del archivo
     */
    public String getFileExtension() {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
    
    /**
     * Verifica si el documento es válido para procesamiento
     */
    public boolean isValid() {
        return fileName != null && !fileName.trim().isEmpty() &&
               type != null && country != null &&
               content != null && !content.trim().isEmpty();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Document document = (Document) obj;
        return Objects.equals(fileName, document.fileName) &&
               type == document.type &&
               country == document.country;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(fileName, type, country);
    }
    
    @Override
    public String toString() {
        return String.format("Document{fileName='%s', type=%s, country=%s, uploadDate=%s, fileSize=%d}",
                fileName, type, country, uploadDate, fileSize);
    }
}
