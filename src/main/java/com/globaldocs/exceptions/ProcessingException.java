package com.globaldocs.exceptions;

import java.time.LocalDateTime;

/**
 * Excepción para errores durante el procesamiento de documentos
 * Incluye información temporal y de contexto del procesamiento
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ProcessingException extends DocumentParseException {
    
    private static final long serialVersionUID = 1L;
    
    private final LocalDateTime processingTime;
    private final String processingStage;
    private final String processorType;
    private final long processingDurationMs;
    
    /**
     * Constructor básico con mensaje
     * 
     * @param message Mensaje descriptivo del error
     */
    public ProcessingException(String message) {
        super(message);
        this.processingTime = LocalDateTime.now();
        this.processingStage = null;
        this.processorType = null;
        this.processingDurationMs = 0;
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     */
    public ProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.processingTime = LocalDateTime.now();
        this.processingStage = null;
        this.processorType = null;
        this.processingDurationMs = 0;
    }
    
    /**
     * Constructor con información de procesamiento
     * 
     * @param message Mensaje descriptivo del error
     * @param processingStage Etapa del procesamiento donde ocurrió el error
     * @param processorType Tipo de procesador que causó el error
     */
    public ProcessingException(String message, String processingStage, String processorType) {
        super(message);
        this.processingTime = LocalDateTime.now();
        this.processingStage = processingStage;
        this.processorType = processorType;
        this.processingDurationMs = 0;
    }
    
    /**
     * Constructor completo
     * 
     * @param message Mensaje descriptivo del error
     * @param processingStage Etapa del procesamiento donde ocurrió el error
     * @param processorType Tipo de procesador que causó el error
     * @param documentId ID del documento
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     * @param processingDurationMs Duración del procesamiento en milisegundos
     */
    public ProcessingException(String message, String processingStage, String processorType,
                              String documentId, String fileName, String errorCode, 
                              long processingDurationMs) {
        super(message, documentId, fileName, errorCode);
        this.processingTime = LocalDateTime.now();
        this.processingStage = processingStage;
        this.processorType = processorType;
        this.processingDurationMs = processingDurationMs;
    }
    
    /**
     * Constructor con causa y información completa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     * @param processingStage Etapa del procesamiento donde ocurrió el error
     * @param processorType Tipo de procesador que causó el error
     * @param documentId ID del documento
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     * @param processingDurationMs Duración del procesamiento en milisegundos
     */
    public ProcessingException(String message, Throwable cause, String processingStage, 
                              String processorType, String documentId, String fileName, 
                              String errorCode, long processingDurationMs) {
        super(message, cause, documentId, fileName, errorCode);
        this.processingTime = LocalDateTime.now();
        this.processingStage = processingStage;
        this.processorType = processorType;
        this.processingDurationMs = processingDurationMs;
    }
    
    /**
     * Obtiene el tiempo cuando ocurrió el error
     */
    public LocalDateTime getProcessingTime() {
        return processingTime;
    }
    
    /**
     * Obtiene la etapa del procesamiento donde ocurrió el error
     */
    public String getProcessingStage() {
        return processingStage;
    }
    
    /**
     * Obtiene el tipo de procesador que causó el error
     */
    public String getProcessorType() {
        return processorType;
    }
    
    /**
     * Obtiene la duración del procesamiento en milisegundos
     */
    public long getProcessingDurationMs() {
        return processingDurationMs;
    }
    
    /**
     * Obtiene la duración formateada del procesamiento
     */
    public String getFormattedProcessingDuration() {
        if (processingDurationMs < 1000) {
            return processingDurationMs + " ms";
        } else if (processingDurationMs < 60000) {
            return String.format("%.2f s", processingDurationMs / 1000.0);
        } else {
            long minutes = processingDurationMs / 60000;
            long seconds = (processingDurationMs % 60000) / 1000;
            return String.format("%d min %d s", minutes, seconds);
        }
    }
    
    /**
     * Verifica si la excepción tiene información de procesamiento
     */
    public boolean hasProcessingInfo() {
        return processingStage != null || processorType != null;
    }
    
    /**
     * Obtiene un resumen del error de procesamiento
     */
    public String getProcessingSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Error de procesamiento");
        
        if (processingStage != null) {
            summary.append(" en etapa: ").append(processingStage);
        }
        
        if (processorType != null) {
            summary.append(" usando procesador: ").append(processorType);
        }
        
        if (getFileName() != null) {
            summary.append(" para archivo: ").append(getFileName());
        }
        
        if (processingDurationMs > 0) {
            summary.append(" (duración: ").append(getFormattedProcessingDuration()).append(")");
        }
        
        if (getMessage() != null) {
            summary.append(" - ").append(getMessage());
        }
        
        return summary.toString();
    }
    
    /**
     * Obtiene información detallada del error
     */
    public String getDetailedInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información Detallada del Error de Procesamiento ===\n");
        info.append("Tiempo: ").append(processingTime).append("\n");
        
        if (processingStage != null) {
            info.append("Etapa: ").append(processingStage).append("\n");
        }
        
        if (processorType != null) {
            info.append("Procesador: ").append(processorType).append("\n");
        }
        
        if (getFileName() != null) {
            info.append("Archivo: ").append(getFileName()).append("\n");
        }
        
        if (getDocumentId() != null) {
            info.append("ID Documento: ").append(getDocumentId()).append("\n");
        }
        
        if (getErrorCode() != null) {
            info.append("Código Error: ").append(getErrorCode()).append("\n");
        }
        
        if (processingDurationMs > 0) {
            info.append("Duración: ").append(getFormattedProcessingDuration()).append("\n");
        }
        
        if (getMessage() != null) {
            info.append("Mensaje: ").append(getMessage()).append("\n");
        }
        
        if (getCause() != null) {
            info.append("Causa: ").append(getCause().getMessage()).append("\n");
        }
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return getProcessingSummary();
    }
}
