package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.model.ProcessingResult;
import com.globaldocs.exceptions.ProcessingException;

/**
 * Clase abstracta base para todos los procesadores de documentos
 * Define la interfaz común y funcionalidad base para el procesamiento
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public abstract class DocumentProcessor {
    
    protected String country;
    protected String taxAuthority;
    protected String validationLevel;
    protected String additionalConfig;
    protected String creatorName;
    protected String creatorVersion;
    
    /**
     * Procesa un documento y retorna el resultado
     * 
     * @param document Documento a procesar
     * @return ProcessingResult con el resultado del procesamiento
     * @throws ProcessingException Si ocurre un error durante el procesamiento
     */
    public final ProcessingResult processDocument(Document document) throws ProcessingException {
        if (document == null) {
            throw new ProcessingException("El documento no puede ser nulo", 
                "DOCUMENT_NULL", getProcessorType());
        }
        
        long startTime = System.currentTimeMillis();
        String documentId = generateDocumentId(document);
        
        try {
            // Validar documento antes del procesamiento
            validateDocument(document);
            
            // Procesar el documento
            String processedContent = doProcess(document);
            
            // Generar metadatos
            String metadata = generateMetadata(document, processedContent);
            
            long processingTime = System.currentTimeMillis() - startTime;
            
            return new ProcessingResult(documentId, document.getFileName(), 
                processedContent, processingTime, metadata);
            
        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            
            ProcessingResult errorResult = new ProcessingResult(documentId, document.getFileName(), 
                "Error durante el procesamiento: " + e.getMessage(), processingTime);
            errorResult.addError(e.getMessage());
            
            throw new ProcessingException(
                "Error procesando documento: " + e.getMessage(),
                e);
        }
    }
    
    /**
     * Método abstracto que debe ser implementado por las subclases
     * Realiza el procesamiento específico del tipo de documento
     * 
     * @param document Documento a procesar
     * @return Contenido procesado
     * @throws ProcessingException Si ocurre un error durante el procesamiento
     */
    protected abstract String doProcess(Document document) throws ProcessingException;
    
    /**
     * Valida el documento antes del procesamiento
     * 
     * @param document Documento a validar
     * @throws ProcessingException Si el documento no es válido
     */
    protected void validateDocument(Document document) throws ProcessingException {
        if (document.getContent() == null || document.getContent().trim().isEmpty()) {
            throw new ProcessingException("El contenido del documento está vacío", 
                "VALIDATION", getProcessorType());
        }
        
        if (!document.isValid()) {
            throw new ProcessingException("El documento no es válido", 
                "VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Genera un ID único para el documento
     * 
     * @param document Documento para el cual generar el ID
     * @return ID único del documento
     */
    protected String generateDocumentId(Document document) {
        return String.format("%s_%s_%d", 
            document.getType().getCode(),
            document.getCountry().getCode(),
            System.currentTimeMillis());
    }
    
    /**
     * Genera metadatos del procesamiento
     * 
     * @param document Documento original
     * @param processedContent Contenido procesado
     * @return Metadatos en formato JSON
     */
    protected String generateMetadata(Document document, String processedContent) {
        StringBuilder metadata = new StringBuilder();
        metadata.append("{");
        metadata.append("\"processor\": \"").append(getProcessorType()).append("\", ");
        metadata.append("\"country\": \"").append(country != null ? country : "N/A").append("\", ");
        metadata.append("\"taxAuthority\": \"").append(taxAuthority != null ? taxAuthority : "N/A").append("\", ");
        metadata.append("\"validationLevel\": \"").append(validationLevel != null ? validationLevel : "N/A").append("\", ");
        metadata.append("\"originalSize\": ").append(document.getFileSize()).append(", ");
        metadata.append("\"processedSize\": ").append(processedContent != null ? processedContent.length() : 0).append(", ");
        metadata.append("\"processingDate\": \"").append(java.time.LocalDateTime.now()).append("\"");
        
        if (additionalConfig != null) {
            metadata.append(", \"additionalConfig\": \"").append(additionalConfig).append("\"");
        }
        
        metadata.append("}");
        return metadata.toString();
    }
    
    /**
     * Obtiene el tipo de procesador
     * 
     * @return Tipo de procesador
     */
    public abstract String getProcessorType();
    
    /**
     * Obtiene el nombre del procesador
     * 
     * @return Nombre descriptivo del procesador
     */
    public abstract String getProcessorName();
    
    /**
     * Obtiene la versión del procesador
     * 
     * @return Versión del procesador
     */
    public abstract String getVersion();
    
    /**
     * Obtiene la descripción del procesador
     * 
     * @return Descripción del procesador
     */
    public abstract String getDescription();
    
    // Getters y Setters
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getTaxAuthority() {
        return taxAuthority;
    }
    
    public void setTaxAuthority(String taxAuthority) {
        this.taxAuthority = taxAuthority;
    }
    
    public String getValidationLevel() {
        return validationLevel;
    }
    
    public void setValidationLevel(String validationLevel) {
        this.validationLevel = validationLevel;
    }
    
    public String getAdditionalConfig() {
        return additionalConfig;
    }
    
    public void setAdditionalConfig(String additionalConfig) {
        this.additionalConfig = additionalConfig;
    }
    
    public String getCreatorName() {
        return creatorName;
    }
    
    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }
    
    public String getCreatorVersion() {
        return creatorVersion;
    }
    
    public void setCreatorVersion(String creatorVersion) {
        this.creatorVersion = creatorVersion;
    }
    
    /**
     * Obtiene información completa del procesador
     * 
     * @return String con información completa
     */
    public String getProcessorInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información del Procesador ===\n");
        info.append("Tipo: ").append(getProcessorType()).append("\n");
        info.append("Nombre: ").append(getProcessorName()).append("\n");
        info.append("Versión: ").append(getVersion()).append("\n");
        info.append("Descripción: ").append(getDescription()).append("\n");
        info.append("País: ").append(country != null ? country : "N/A").append("\n");
        info.append("Autoridad Tributaria: ").append(taxAuthority != null ? taxAuthority : "N/A").append("\n");
        info.append("Nivel de Validación: ").append(validationLevel != null ? validationLevel : "N/A").append("\n");
        
        if (creatorName != null) {
            info.append("Creado por: ").append(creatorName);
            if (creatorVersion != null) {
                info.append(" v").append(creatorVersion);
            }
            info.append("\n");
        }
        
        if (additionalConfig != null) {
            info.append("Configuración Adicional: ").append(additionalConfig).append("\n");
        }
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
