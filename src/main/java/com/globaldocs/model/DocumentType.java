package com.globaldocs.model;

/**
 * Enum que define los tipos de documentos soportados por el sistema
 * Cada tipo tiene asociado un procesador específico
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public enum DocumentType {
    
    /**
     * Facturas Electrónicas - Documentos de facturación digital
     */
    ELECTRONIC_INVOICE("Factura Electrónica", "FE", new String[]{"pdf", "xml", "json"}),
    
    /**
     * Contratos Legales - Documentos contractuales
     */
    LEGAL_CONTRACT("Contrato Legal", "CL", new String[]{"pdf", "doc", "docx"}),
    
    /**
     * Reportes Financieros - Documentos de reportes contables y financieros
     */
    FINANCIAL_REPORT("Reporte Financiero", "RF", new String[]{"pdf", "xlsx", "csv"}),
    
    /**
     * Certificados Digitales - Documentos de certificación
     */
    DIGITAL_CERTIFICATE("Certificado Digital", "CD", new String[]{"pdf", "p12", "cer"}),
    
    /**
     * Declaraciones Tributarias - Documentos de declaración de impuestos
     */
    TAX_DECLARATION("Declaración Tributaria", "DT", new String[]{"pdf", "csv", "xlsx"});
    
    private final String displayName;
    private final String code;
    private final String[] supportedFormats;
    
    /**
     * Constructor del enum
     * 
     * @param displayName Nombre para mostrar
     * @param code Código abreviado
     * @param supportedFormats Formatos de archivo soportados
     */
    DocumentType(String displayName, String code, String[] supportedFormats) {
        this.displayName = displayName;
        this.code = code;
        this.supportedFormats = supportedFormats;
    }
    
    /**
     * Obtiene el nombre para mostrar
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Obtiene el código abreviado
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene los formatos soportados
     */
    public String[] getSupportedFormats() {
        return supportedFormats.clone(); // Retorna una copia para evitar modificaciones externas
    }
    
    /**
     * Verifica si un formato está soportado para este tipo de documento
     * 
     * @param format Formato a verificar
     * @return true si está soportado, false en caso contrario
     */
    public boolean supportsFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            return false;
        }
        
        String normalizedFormat = format.toLowerCase().trim();
        for (String supportedFormat : supportedFormats) {
            if (supportedFormat.equals(normalizedFormat)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Obtiene el tipo de documento por su código
     * 
     * @param code Código del documento
     * @return DocumentType correspondiente o null si no se encuentra
     */
    public static DocumentType getByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        String normalizedCode = code.toUpperCase().trim();
        for (DocumentType type : values()) {
            if (type.code.equals(normalizedCode)) {
                return type;
            }
        }
        return null;
    }
    
    /**
     * Obtiene el tipo de documento por su nombre para mostrar
     * 
     * @param displayName Nombre para mostrar
     * @return DocumentType correspondiente o null si no se encuentra
     */
    public static DocumentType getByDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return null;
        }
        
        String normalizedName = displayName.trim();
        for (DocumentType type : values()) {
            if (type.displayName.equals(normalizedName)) {
                return type;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s)", displayName, code);
    }
}
