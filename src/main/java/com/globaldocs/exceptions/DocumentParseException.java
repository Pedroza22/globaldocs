package com.globaldocs.exceptions;

/**
 * Excepción base para errores de parseo de documentos
 * Extiende RuntimeException para permitir propagación automática
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class DocumentParseException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    private final String documentId;
    private final String fileName;
    private final String errorCode;
    
    /**
     * Constructor básico con mensaje
     * 
     * @param message Mensaje descriptivo del error
     */
    public DocumentParseException(String message) {
        super(message);
        this.documentId = null;
        this.fileName = null;
        this.errorCode = null;
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     */
    public DocumentParseException(String message, Throwable cause) {
        super(message, cause);
        this.documentId = null;
        this.fileName = null;
        this.errorCode = null;
    }
    
    /**
     * Constructor completo con información del documento
     * 
     * @param message Mensaje descriptivo del error
     * @param documentId ID del documento que causó el error
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     */
    public DocumentParseException(String message, String documentId, String fileName, String errorCode) {
        super(message);
        this.documentId = documentId;
        this.fileName = fileName;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor completo con causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     * @param documentId ID del documento que causó el error
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     */
    public DocumentParseException(String message, Throwable cause, String documentId, 
                                 String fileName, String errorCode) {
        super(message, cause);
        this.documentId = documentId;
        this.fileName = fileName;
        this.errorCode = errorCode;
    }
    
    /**
     * Obtiene el ID del documento
     */
    public String getDocumentId() {
        return documentId;
    }
    
    /**
     * Obtiene el nombre del archivo
     */
    public String getFileName() {
        return fileName;
    }
    
    /**
     * Obtiene el código de error
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Verifica si la excepción tiene información del documento
     */
    public boolean hasDocumentInfo() {
        return documentId != null || fileName != null;
    }
    
    /**
     * Obtiene un resumen del error
     */
    public String getErrorSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Error de parseo de documento");
        
        if (fileName != null) {
            summary.append(" en archivo: ").append(fileName);
        }
        
        if (errorCode != null) {
            summary.append(" [Código: ").append(errorCode).append("]");
        }
        
        if (getMessage() != null) {
            summary.append(" - ").append(getMessage());
        }
        
        return summary.toString();
    }
    
    @Override
    public String toString() {
        return getErrorSummary();
    }
}
