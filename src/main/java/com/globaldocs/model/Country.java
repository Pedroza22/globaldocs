 package com.globaldocs.model;

import java.util.Arrays;
import java.util.List;

/**
 * Enum que representa los países donde opera GlobalDocs Solutions
 * Cada país tiene regulaciones específicas para el procesamiento de documentos
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public enum Country {
    
    /**
     * Colombia - Regulaciones DIAN
     */
    COLOMBIA("Colombia", "CO", "Peso Colombiano", "DIAN", 
             Arrays.asList("Factura Electrónica", "Nota Crédito", "Nota Débito")),
    
    /**
     * México - Regulaciones SAT
     */
    MEXICO("México", "MX", "Peso Mexicano", "SAT", 
           Arrays.asList("CFDI", "Complemento de Pago", "Nota de Crédito")),
    
    /**
     * Argentina - Regulaciones AFIP
     */
    ARGENTINA("Argentina", "AR", "Peso Argentino", "AFIP", 
              Arrays.asList("Factura Electrónica", "Comprobante de Pago", "Nota de Crédito")),
    
    /**
     * Chile - Regulaciones SII
     */
    CHILE("Chile", "CL", "Peso Chileno", "SII", 
          Arrays.asList("Factura Electrónica", "Boleta Electrónica", "Nota de Crédito"));
    
    private final String name;
    private final String code;
    private final String currency;
    private final String taxAuthority;
    private final List<String> supportedDocumentTypes;
    
    /**
     * Constructor del enum
     * 
     * @param name Nombre del país
     * @param code Código ISO del país
     * @param currency Moneda oficial
     * @param taxAuthority Autoridad tributaria
     * @param supportedDocumentTypes Tipos de documentos soportados
     */
    Country(String name, String code, String currency, String taxAuthority, 
            List<String> supportedDocumentTypes) {
        this.name = name;
        this.code = code;
        this.currency = currency;
        this.taxAuthority = taxAuthority;
        this.supportedDocumentTypes = supportedDocumentTypes;
    }
    
    /**
     * Obtiene el nombre del país
     */
    public String getName() {
        return name;
    }
    
    /**
     * Obtiene el código ISO del país
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene la moneda oficial
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Obtiene la autoridad tributaria
     */
    public String getTaxAuthority() {
        return taxAuthority;
    }
    
    /**
     * Obtiene los tipos de documentos soportados
     */
    public List<String> getSupportedDocumentTypes() {
        return supportedDocumentTypes;
    }
    
    /**
     * Verifica si un tipo de documento está soportado en este país
     * 
     * @param documentType Tipo de documento a verificar
     * @return true si está soportado, false en caso contrario
     */
    public boolean supportsDocumentType(String documentType) {
        if (documentType == null || documentType.trim().isEmpty()) {
            return false;
        }
        
        return supportedDocumentTypes.stream()
                .anyMatch(supported -> supported.equalsIgnoreCase(documentType.trim()));
    }
    
    /**
     * Obtiene el país por su código ISO
     * 
     * @param code Código ISO del país
     * @return Country correspondiente o null si no se encuentra
     */
    public static Country getByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        String normalizedCode = code.toUpperCase().trim();
        for (Country country : values()) {
            if (country.code.equals(normalizedCode)) {
                return country;
            }
        }
        return null;
    }
    
    /**
     * Obtiene el país por su nombre
     * 
     * @param name Nombre del país
     * @return Country correspondiente o null si no se encuentra
     */
    public static Country getByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        
        String normalizedName = name.trim();
        for (Country country : values()) {
            if (country.name.equalsIgnoreCase(normalizedName)) {
                return country;
            }
        }
        return null;
    }
    
    /**
     * Verifica si el país requiere validación especial
     * 
     * @return true si requiere validación especial, false en caso contrario
     */
    public boolean requiresSpecialValidation() {
        // Todos los países requieren validación especial por regulaciones locales
        return true;
    }
    
    /**
     * Obtiene el nivel de complejidad de validación para este país
     * 
     * @return Nivel de complejidad (1-5, donde 5 es el más complejo)
     */
    public int getValidationComplexity() {
        switch (this) {
            case COLOMBIA:
                return 4; // DIAN tiene regulaciones complejas
            case MEXICO:
                return 5; // SAT tiene las regulaciones más complejas
            case ARGENTINA:
                return 3; // AFIP tiene regulaciones moderadas
            case CHILE:
                return 2; // SII tiene regulaciones más simples
            default:
                return 3;
        }
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s", name, code, taxAuthority);
    }
}
