package com.globaldocs.abstractfactory;

import com.globaldocs.model.Country;
import com.globaldocs.validators.DocumentValidator;
import com.globaldocs.validators.ColombiaValidator;
import com.globaldocs.exceptions.ProcessingException;

/**
 * Implementación de CountryFactory para Colombia
 * Maneja las regulaciones específicas de la DIAN
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ColombiaFactory implements CountryFactory {
    
    private static final String FACTORY_NAME = "Colombia Factory";
    private static final String VERSION = "1.0";
    private static final String TAX_AUTHORITY = "DIAN";
    private static final String CURRENCY = "Peso Colombiano (COP)";
    private static final int VALIDATION_COMPLEXITY = 4; // DIAN tiene regulaciones complejas
    private static final boolean REQUIRES_SPECIAL_VALIDATION = true;
    
    private static final String[] SUPPORTED_DOCUMENT_TYPES = {
        "Factura Electrónica",
        "Nota Crédito",
        "Nota Débito",
        "Contrato Legal",
        "Reporte Financiero",
        "Certificado Digital",
        "Declaración Tributaria"
    };
    
    private static final String REGULATION_INFO = 
        "Regulaciones DIAN (Dirección de Impuestos y Aduanas Nacionales) - " +
        "Resolución 000042 de 2020, Decreto 2242 de 2015, " +
        "Resolución 000052 de 2019 para facturación electrónica";
    
    @Override
    public DocumentValidator createValidator() throws ProcessingException {
        try {
            return new ColombiaValidator();
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando validador para Colombia: " + e.getMessage(), 
                e);
        }
    }
    
    @Override
    public Country getCountry() {
        return Country.COLOMBIA;
    }
    
    @Override
    public boolean canHandle(Country country) {
        return country == Country.COLOMBIA;
    }
    
    @Override
    public String getTaxAuthority() {
        return TAX_AUTHORITY;
    }
    
    @Override
    public String getCurrency() {
        return CURRENCY;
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
    public String[] getSupportedDocumentTypes() {
        return SUPPORTED_DOCUMENT_TYPES.clone();
    }
    
    @Override
    public boolean supportsDocumentType(String documentType) {
        if (documentType == null || documentType.trim().isEmpty()) {
            return false;
        }
        
        String normalizedType = documentType.trim();
        for (String supportedType : SUPPORTED_DOCUMENT_TYPES) {
            if (supportedType.equalsIgnoreCase(normalizedType)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public String getFactoryName() {
        return FACTORY_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    /**
     * Obtiene información específica sobre las regulaciones de facturación electrónica
     * 
     * @return String con información de facturación electrónica
     */
    public String getElectronicInvoiceInfo() {
        return "Facturación Electrónica DIAN - " +
               "Resolución 000052 de 2019, " +
               "Técnico de Validación y Firma, " +
               "Ambiente de Pruebas y Producción";
    }
    
    /**
     * Obtiene información sobre los requisitos de validación específicos
     * 
     * @return String con requisitos de validación
     */
    public String getValidationRequirements() {
        return "Requisitos de Validación DIAN:\n" +
               "1. Validación de estructura XML\n" +
               "2. Validación de firma digital\n" +
               "3. Validación de numeración consecutiva\n" +
               "4. Validación de datos tributarios\n" +
               "5. Validación de totales y cálculos\n" +
               "6. Validación de fechas y vencimientos";
    }
    
    /**
     * Obtiene los códigos de error específicos de Colombia
     * 
     * @return Array de códigos de error
     */
    public String[] getErrorCodes() {
        return new String[]{
            "CO001", // Error de estructura XML
            "CO002", // Error de firma digital
            "CO003", // Error de numeración
            "CO004", // Error de datos tributarios
            "CO005", // Error de totales
            "CO006", // Error de fechas
            "CO007", // Error de ambiente
            "CO008"  // Error de autorización
        };
    }
    
    /**
     * Verifica si un código de error es válido para Colombia
     * 
     * @param errorCode Código de error a verificar
     * @return true si es válido, false en caso contrario
     */
    public boolean isValidErrorCode(String errorCode) {
        if (errorCode == null || errorCode.trim().isEmpty()) {
            return false;
        }
        
        String normalizedCode = errorCode.trim().toUpperCase();
        for (String validCode : getErrorCodes()) {
            if (validCode.equals(normalizedCode)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Obtiene información sobre el ambiente de procesamiento
     * 
     * @return String con información del ambiente
     */
    public String getEnvironmentInfo() {
        return "Ambientes DIAN:\n" +
               "- Pruebas: https://catalogo-vpfe.dian.gov.co\n" +
               "- Producción: https://catalogo-vpfe.dian.gov.co\n" +
               "- Certificación: Requerida para ambiente de producción";
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s - Complejidad: %d/5", 
            getFactoryName(), getVersion(), getTaxAuthority(), getValidationComplexity());
    }
}
