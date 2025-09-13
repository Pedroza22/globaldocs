package com.globaldocs.validators;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ValidationException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Implementación del validador para documentos de Colombia
 * Aplica las regulaciones específicas de la DIAN
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ColombiaValidator implements DocumentValidator {
    
    private static final String VALIDATOR_NAME = "Colombia Validator";
    private static final String VERSION = "1.0";
    private static final String COUNTRY = "Colombia";
    private static final String TAX_AUTHORITY = "DIAN";
    private static final int VALIDATION_COMPLEXITY = 4;
    private static final boolean REQUIRES_SPECIAL_VALIDATION = true;
    
    private static final String REGULATION_INFO = 
        "Regulaciones DIAN - Resolución 000052 de 2019, Decreto 2242 de 2015";
    
    // Patrones de validación específicos para Colombia
    private static final Pattern NIT_PATTERN = Pattern.compile("^[0-9]{9,10}$");
    private static final Pattern CUFE_PATTERN = Pattern.compile("^[A-F0-9]{64}$");
    private static final Pattern NUMERATION_PATTERN = Pattern.compile("^[0-9]{1,20}$");
    
    private final List<String> validationErrors;
    private final List<String> validationWarnings;
    
    public ColombiaValidator() {
        this.validationErrors = new ArrayList<>();
        this.validationWarnings = new ArrayList<>();
    }
    
    @Override
    public boolean validateDocument(Document document) throws ValidationException {
        clearValidationResults();
        
        if (document == null) {
            throw new ValidationException("El documento no puede ser nulo", 
                "DOCUMENT_NULL", COUNTRY);
        }
        
        boolean isValid = true;
        
        try {
            // Validar estructura
            if (!validateStructure(document)) {
                isValid = false;
            }
            
            // Validar formato
            if (!validateFormat(document)) {
                isValid = false;
            }
            
            // Validar contenido
            if (!validateContent(document)) {
                isValid = false;
            }
            
            // Validar metadatos
            if (!validateMetadata(document)) {
                isValid = false;
            }
            
        } catch (Exception e) {
            addValidationError("Error durante la validación: " + e.getMessage());
            isValid = false;
        }
        
        if (!isValid) {
            throw new ValidationException(
                "El documento no cumple con las regulaciones de Colombia", 
                validationErrors, 
                "COLOMBIA_VALIDATION", 
                COUNTRY);
        }
        
        return isValid;
    }
    
    @Override
    public boolean validateStructure(Document document) throws ValidationException {
        boolean isValid = true;
        
        // Validar campos obligatorios
        if (document.getFileName() == null || document.getFileName().trim().isEmpty()) {
            addValidationError("El nombre del archivo es obligatorio");
            isValid = false;
        }
        
        if (document.getType() == null) {
            addValidationError("El tipo de documento es obligatorio");
            isValid = false;
        }
        
        if (document.getContent() == null || document.getContent().trim().isEmpty()) {
            addValidationError("El contenido del documento es obligatorio");
            isValid = false;
        }
        
        // Validar tamaño del archivo
        if (document.getFileSize() > 10 * 1024 * 1024) { // 10 MB
            addValidationError("El archivo excede el tamaño máximo permitido (10 MB)");
            isValid = false;
        }
        
        return isValid;
    }
    
    @Override
    public boolean validateContent(Document document) throws ValidationException {
        boolean isValid = true;
        String content = document.getContent();
        
        // Validaciones específicas por tipo de documento
        switch (document.getType()) {
            case ELECTRONIC_INVOICE:
                isValid &= validateElectronicInvoiceContent(content);
                break;
            case LEGAL_CONTRACT:
                isValid &= validateLegalContractContent(content);
                break;
            case FINANCIAL_REPORT:
                isValid &= validateFinancialReportContent(content);
                break;
            case DIGITAL_CERTIFICATE:
                isValid &= validateDigitalCertificateContent(content);
                break;
            case TAX_DECLARATION:
                isValid &= validateTaxDeclarationContent(content);
                break;
            default:
                addValidationError("Tipo de documento no soportado: " + document.getType());
                isValid = false;
        }
        
        return isValid;
    }
    
    @Override
    public boolean validateMetadata(Document document) throws ValidationException {
        boolean isValid = true;
        
        // Validar fecha de carga
        if (document.getUploadDate() == null) {
            addValidationError("La fecha de carga es obligatoria");
            isValid = false;
        }
        
        // Validar que la fecha no sea futura
        if (document.getUploadDate().isAfter(java.time.LocalDateTime.now())) {
            addValidationError("La fecha de carga no puede ser futura");
            isValid = false;
        }
        
        return isValid;
    }
    
    @Override
    public boolean validateFormat(Document document) throws ValidationException {
        boolean isValid = true;
        String extension = document.getFileExtension();
        
        // Validar que el formato esté soportado para el tipo de documento
        if (!document.getType().supportsFormat(extension)) {
            addValidationError(String.format("El formato %s no está soportado para el tipo de documento %s", 
                extension, document.getType().getDisplayName()));
            isValid = false;
        }
        
        return isValid;
    }
    
    @Override
    public List<String> getValidationErrors() {
        return new ArrayList<>(validationErrors);
    }
    
    @Override
    public List<String> getValidationWarnings() {
        return new ArrayList<>(validationWarnings);
    }
    
    @Override
    public void clearValidationResults() {
        validationErrors.clear();
        validationWarnings.clear();
    }
    
    @Override
    public String getCountry() {
        return COUNTRY;
    }
    
    @Override
    public String getTaxAuthority() {
        return TAX_AUTHORITY;
    }
    
    @Override
    public int getValidationComplexity() {
        return VALIDATION_COMPLEXITY;
    }
    
    @Override
    public boolean requiresSpecialValidation() {
        return REQUIRES_SPECIAL_VALIDATION;
    }
    
    @Override
    public String getRegulationInfo() {
        return REGULATION_INFO;
    }
    
    @Override
    public String getValidatorName() {
        return VALIDATOR_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    /**
     * Valida contenido de factura electrónica
     */
    private boolean validateElectronicInvoiceContent(String content) {
        boolean isValid = true;
        
        // Validar que contenga elementos básicos de factura electrónica
        if (!content.contains("CUFE") && !content.contains("cufe")) {
            addValidationError("La factura electrónica debe contener un CUFE válido");
            isValid = false;
        }
        
        if (!content.contains("NIT") && !content.contains("nit")) {
            addValidationError("La factura electrónica debe contener un NIT válido");
            isValid = false;
        }
        
        // Validar formato de CUFE (simulado)
        if (content.contains("CUFE")) {
            // En una implementación real, se extraería y validaría el CUFE
            addValidationWarning("Se recomienda validar el formato del CUFE");
        }
        
        return isValid;
    }
    
    /**
     * Valida contenido de contrato legal
     */
    private boolean validateLegalContractContent(String content) {
        boolean isValid = true;
        
        // Validar elementos básicos de contrato
        if (!content.toLowerCase().contains("contrato")) {
            addValidationError("El documento debe ser un contrato válido");
            isValid = false;
        }
        
        if (!content.contains("fecha") && !content.contains("Fecha")) {
            addValidationWarning("Se recomienda incluir la fecha del contrato");
        }
        
        return isValid;
    }
    
    /**
     * Valida contenido de reporte financiero
     */
    private boolean validateFinancialReportContent(String content) {
        boolean isValid = true;
        
        // Validar elementos básicos de reporte financiero
        if (!content.toLowerCase().contains("balance") && 
            !content.toLowerCase().contains("estado") &&
            !content.toLowerCase().contains("resultado")) {
            addValidationError("El reporte financiero debe contener información contable válida");
            isValid = false;
        }
        
        return isValid;
    }
    
    /**
     * Valida contenido de certificado digital
     */
    private boolean validateDigitalCertificateContent(String content) {
        boolean isValid = true;
        
        // Validar elementos básicos de certificado digital
        if (!content.toLowerCase().contains("certificado") && 
            !content.toLowerCase().contains("certificate")) {
            addValidationError("El documento debe ser un certificado digital válido");
            isValid = false;
        }
        
        return isValid;
    }
    
    /**
     * Valida contenido de declaración tributaria
     */
    private boolean validateTaxDeclarationContent(String content) {
        boolean isValid = true;
        
        // Validar elementos básicos de declaración tributaria
        if (!content.toLowerCase().contains("declaración") && 
            !content.toLowerCase().contains("declaracion") &&
            !content.toLowerCase().contains("impuesto")) {
            addValidationError("El documento debe ser una declaración tributaria válida");
            isValid = false;
        }
        
        return isValid;
    }
    
    /**
     * Agrega un error de validación
     */
    private void addValidationError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            validationErrors.add(error.trim());
        }
    }
    
    /**
     * Agrega una advertencia de validación
     */
    private void addValidationWarning(String warning) {
        if (warning != null && !warning.trim().isEmpty()) {
            validationWarnings.add(warning.trim());
        }
    }
    
    /**
     * Valida un NIT colombiano
     */
    public boolean validateNIT(String nit) {
        if (nit == null || nit.trim().isEmpty()) {
            return false;
        }
        
        String cleanNIT = nit.replaceAll("[^0-9]", "");
        return NIT_PATTERN.matcher(cleanNIT).matches();
    }
    
    /**
     * Valida un CUFE (Código Único de Facturación Electrónica)
     */
    public boolean validateCUFE(String cufe) {
        if (cufe == null || cufe.trim().isEmpty()) {
            return false;
        }
        
        String cleanCUFE = cufe.replaceAll("[^A-F0-9]", "").toUpperCase();
        return CUFE_PATTERN.matcher(cleanCUFE).matches();
    }
    
    /**
     * Valida numeración consecutiva
     */
    public boolean validateNumeration(String numeration) {
        if (numeration == null || numeration.trim().isEmpty()) {
            return false;
        }
        
        return NUMERATION_PATTERN.matcher(numeration.trim()).matches();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s - Complejidad: %d/5", 
            getValidatorName(), getVersion(), getTaxAuthority(), getValidationComplexity());
    }
}
