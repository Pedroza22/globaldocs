package com.globaldocs.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa el resultado del procesamiento de un documento
 * Contiene información sobre el éxito o fallo del procesamiento
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ProcessingResult {
    
    public enum Status {
        SUCCESS("Éxito"),
        FAILED("Fallido"),
        PARTIAL("Parcial"),
        PENDING("Pendiente"),
        CANCELLED("Cancelado");
        
        private final String displayName;
        
        Status(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    private final String documentId;
    private final String fileName;
    private final Status status;
    private final String message;
    private final LocalDateTime processingDate;
    private final long processingTimeMs;
    private final List<String> errors;
    private final List<String> warnings;
    private final String processedContent;
    private final String metadata;
    
    /**
     * Constructor para resultado exitoso
     */
    public ProcessingResult(String documentId, String fileName, String processedContent, 
                           long processingTimeMs, String metadata) {
        this(documentId, fileName, Status.SUCCESS, "Procesamiento completado exitosamente", 
             processingTimeMs, processedContent, metadata);
    }
    
    /**
     * Constructor para resultado con errores
     */
    public ProcessingResult(String documentId, String fileName, String errorMessage, 
                           long processingTimeMs) {
        this(documentId, fileName, Status.FAILED, errorMessage, processingTimeMs, null, null);
    }
    
    /**
     * Constructor completo
     */
    public ProcessingResult(String documentId, String fileName, Status status, String message, 
                           long processingTimeMs, String processedContent, String metadata) {
        this.documentId = Objects.requireNonNull(documentId, "El ID del documento no puede ser nulo");
        this.fileName = Objects.requireNonNull(fileName, "El nombre del archivo no puede ser nulo");
        this.status = Objects.requireNonNull(status, "El estado no puede ser nulo");
        this.message = message != null ? message : "";
        this.processingDate = LocalDateTime.now();
        this.processingTimeMs = processingTimeMs;
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.processedContent = processedContent;
        this.metadata = metadata;
    }
    
    // Getters
    public String getDocumentId() {
        return documentId;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public LocalDateTime getProcessingDate() {
        return processingDate;
    }
    
    public long getProcessingTimeMs() {
        return processingTimeMs;
    }
    
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }
    
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }
    
    public String getProcessedContent() {
        return processedContent;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    /**
     * Verifica si el procesamiento fue exitoso
     */
    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }
    
    /**
     * Verifica si el procesamiento falló
     */
    public boolean isFailed() {
        return status == Status.FAILED;
    }
    
    /**
     * Verifica si el procesamiento fue parcial
     */
    public boolean isPartial() {
        return status == Status.PARTIAL;
    }
    
    /**
     * Agrega un error a la lista de errores
     */
    public void addError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            errors.add(error.trim());
        }
    }
    
    /**
     * Agrega una advertencia a la lista de advertencias
     */
    public void addWarning(String warning) {
        if (warning != null && !warning.trim().isEmpty()) {
            warnings.add(warning.trim());
        }
    }
    
    /**
     * Agrega múltiples errores
     */
    public void addErrors(List<String> errors) {
        if (errors != null) {
            errors.forEach(this::addError);
        }
    }
    
    /**
     * Agrega múltiples advertencias
     */
    public void addWarnings(List<String> warnings) {
        if (warnings != null) {
            warnings.forEach(this::addWarning);
        }
    }
    
    /**
     * Obtiene el tiempo de procesamiento formateado
     */
    public String getFormattedProcessingTime() {
        if (processingTimeMs < 1000) {
            return processingTimeMs + " ms";
        } else if (processingTimeMs < 60000) {
            return String.format("%.2f s", processingTimeMs / 1000.0);
        } else {
            long minutes = processingTimeMs / 60000;
            long seconds = (processingTimeMs % 60000) / 1000;
            return String.format("%d min %d s", minutes, seconds);
        }
    }
    
    /**
     * Obtiene un resumen del resultado
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(String.format("Documento: %s | Estado: %s | Tiempo: %s", 
                fileName, status.getDisplayName(), getFormattedProcessingTime()));
        
        if (!errors.isEmpty()) {
            summary.append(String.format(" | Errores: %d", errors.size()));
        }
        
        if (!warnings.isEmpty()) {
            summary.append(String.format(" | Advertencias: %d", warnings.size()));
        }
        
        return summary.toString();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ProcessingResult that = (ProcessingResult) obj;
        return Objects.equals(documentId, that.documentId) &&
               Objects.equals(fileName, that.fileName) &&
               status == that.status;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(documentId, fileName, status);
    }
    
    @Override
    public String toString() {
        return String.format("ProcessingResult{documentId='%s', fileName='%s', status=%s, " +
                           "processingTime=%s, errors=%d, warnings=%d}",
                documentId, fileName, status, getFormattedProcessingTime(), 
                errors.size(), warnings.size());
    }
}
