package com.globaldocs.exceptions;

import java.util.List;
import java.util.ArrayList;

/**
 * Excepción para errores de validación de documentos
 * Permite acumular múltiples errores de validación
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ValidationException extends DocumentParseException {
    
    private static final long serialVersionUID = 1L;
    
    private final List<String> validationErrors;
    private final String validationType;
    private final String country;
    
    /**
     * Constructor básico con mensaje
     * 
     * @param message Mensaje descriptivo del error
     */
    public ValidationException(String message) {
        super(message);
        this.validationErrors = new ArrayList<>();
        this.validationType = null;
        this.country = null;
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = new ArrayList<>();
        this.validationType = null;
        this.country = null;
    }
    
    /**
     * Constructor con tipo de validación
     * 
     * @param message Mensaje descriptivo del error
     * @param validationType Tipo de validación que falló
     * @param country País donde se realizó la validación
     */
    public ValidationException(String message, String validationType, String country) {
        super(message);
        this.validationErrors = new ArrayList<>();
        this.validationType = validationType;
        this.country = country;
    }
    
    /**
     * Constructor completo
     * 
     * @param message Mensaje descriptivo del error
     * @param validationType Tipo de validación que falló
     * @param country País donde se realizó la validación
     * @param documentId ID del documento
     * @param fileName Nombre del archivo
     * @param errorCode Código de error específico
     */
    public ValidationException(String message, String validationType, String country,
                              String documentId, String fileName, String errorCode) {
        super(message, documentId, fileName, errorCode);
        this.validationErrors = new ArrayList<>();
        this.validationType = validationType;
        this.country = country;
    }
    
    /**
     * Constructor con lista de errores de validación
     * 
     * @param message Mensaje descriptivo del error
     * @param validationErrors Lista de errores específicos
     * @param validationType Tipo de validación que falló
     * @param country País donde se realizó la validación
     */
    public ValidationException(String message, List<String> validationErrors, 
                              String validationType, String country) {
        super(message);
        this.validationErrors = validationErrors != null ? new ArrayList<>(validationErrors) : new ArrayList<>();
        this.validationType = validationType;
        this.country = country;
    }
    
    /**
     * Obtiene la lista de errores de validación
     */
    public List<String> getValidationErrors() {
        return validationErrors;
    }
    
    /**
     * Obtiene el tipo de validación
     */
    public String getValidationType() {
        return validationType;
    }
    
    /**
     * Obtiene el país donde se realizó la validación
     */
    public String getCountry() {
        return country;
    }
    
    /**
     * Agrega un error de validación
     * 
     * @param error Error de validación específico
     */
    public void addValidationError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            validationErrors.add(error.trim());
        }
    }
    
    /**
     * Agrega múltiples errores de validación
     * 
     * @param errors Lista de errores de validación
     */
    public void addValidationErrors(List<String> errors) {
        if (errors != null) {
            errors.forEach(this::addValidationError);
        }
    }
    
    /**
     * Verifica si hay errores de validación
     */
    public boolean hasValidationErrors() {
        return !validationErrors.isEmpty();
    }
    
    /**
     * Obtiene el número de errores de validación
     */
    public int getValidationErrorCount() {
        return validationErrors.size();
    }
    
    /**
     * Obtiene un resumen detallado de los errores de validación
     */
    public String getValidationSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Error de validación");
        
        if (validationType != null) {
            summary.append(" (").append(validationType).append(")");
        }
        
        if (country != null) {
            summary.append(" para país: ").append(country);
        }
        
        if (getFileName() != null) {
            summary.append(" en archivo: ").append(getFileName());
        }
        
        if (hasValidationErrors()) {
            summary.append("\nErrores específicos:\n");
            for (int i = 0; i < validationErrors.size(); i++) {
                summary.append("  ").append(i + 1).append(". ").append(validationErrors.get(i)).append("\n");
            }
        }
        
        if (getMessage() != null) {
            summary.append("Mensaje: ").append(getMessage());
        }
        
        return summary.toString();
    }
    
    @Override
    public String toString() {
        return getValidationSummary();
    }
}
