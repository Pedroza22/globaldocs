package com.globaldocs.factorymethod;

import com.globaldocs.model.DocumentType;
import com.globaldocs.processors.DocumentProcessor;
import com.globaldocs.processors.InvoiceProcessor;
import com.globaldocs.processors.ContractProcessor;
import com.globaldocs.processors.FinancialReportProcessor;
import com.globaldocs.processors.DigitalCertificateProcessor;
import com.globaldocs.processors.TaxDeclarationProcessor;
import com.globaldocs.exceptions.ProcessingException;

/**
 * Implementación concreta del Creator para Colombia
 * Crea procesadores específicos para documentos colombianos según las regulaciones DIAN
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ColombiaProcessorCreator extends ProcessorCreator {
    
    private static final String CREATOR_NAME = "Colombia Processor Creator";
    private static final String VERSION = "1.0";
    private static final String COUNTRY = "Colombia";
    
    // Tipos de documentos soportados en Colombia
    private static final DocumentType[] SUPPORTED_TYPES = {
        DocumentType.ELECTRONIC_INVOICE,
        DocumentType.LEGAL_CONTRACT,
        DocumentType.FINANCIAL_REPORT,
        DocumentType.DIGITAL_CERTIFICATE,
        DocumentType.TAX_DECLARATION
    };
    
    @Override
    public DocumentProcessor createProcessor(DocumentType documentType) throws ProcessingException {
        if (documentType == null) {
            throw new ProcessingException("El tipo de documento no puede ser nulo", 
                "PROCESSOR_CREATION", CREATOR_NAME);
        }
        
        // Crear el procesador específico según el tipo de documento
        switch (documentType) {
            case ELECTRONIC_INVOICE:
                return createInvoiceProcessor();
                
            case LEGAL_CONTRACT:
                return createContractProcessor();
                
            case FINANCIAL_REPORT:
                return createFinancialReportProcessor();
                
            case DIGITAL_CERTIFICATE:
                return createDigitalCertificateProcessor();
                
            case TAX_DECLARATION:
                return createTaxDeclarationProcessor();
                
            default:
                throw new ProcessingException(
                    String.format("Tipo de documento no soportado: %s", documentType.getDisplayName()),
                    "UNSUPPORTED_DOCUMENT_TYPE", 
                    CREATOR_NAME);
        }
    }
    
    @Override
    public boolean supportsDocumentType(DocumentType documentType) {
        if (documentType == null) {
            return false;
        }
        
        for (DocumentType supportedType : SUPPORTED_TYPES) {
            if (supportedType == documentType) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public DocumentType[] getSupportedDocumentTypes() {
        return SUPPORTED_TYPES.clone();
    }
    
    @Override
    public String getCreatorName() {
        return CREATOR_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    @Override
    public String getCountry() {
        return COUNTRY;
    }
    
    /**
     * Crea un procesador para facturas electrónicas
     */
    private DocumentProcessor createInvoiceProcessor() throws ProcessingException {
        try {
            InvoiceProcessor processor = new InvoiceProcessor();
            // Configuración específica para facturas colombianas
            processor.setCountry(COUNTRY);
            processor.setTaxAuthority("DIAN");
            processor.setValidationLevel("STRICT"); // Validación estricta para DIAN
            return processor;
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando procesador de facturas electrónicas: " + e.getMessage(),
                e);
        }
    }
    
    /**
     * Crea un procesador para contratos legales
     */
    private DocumentProcessor createContractProcessor() throws ProcessingException {
        try {
            ContractProcessor processor = new ContractProcessor();
            // Configuración específica para contratos colombianos
            processor.setCountry(COUNTRY);
            processor.setValidationLevel("MODERATE");
            return processor;
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando procesador de contratos legales: " + e.getMessage(),
                e);
        }
    }
    
    /**
     * Crea un procesador para reportes financieros
     */
    private DocumentProcessor createFinancialReportProcessor() throws ProcessingException {
        try {
            FinancialReportProcessor processor = new FinancialReportProcessor();
            // Configuración específica para reportes financieros colombianos
            processor.setCountry(COUNTRY);
            processor.setValidationLevel("STRICT");
            return processor;
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando procesador de reportes financieros: " + e.getMessage(),
                e);
        }
    }
    
    /**
     * Crea un procesador para certificados digitales
     */
    private DocumentProcessor createDigitalCertificateProcessor() throws ProcessingException {
        try {
            DigitalCertificateProcessor processor = new DigitalCertificateProcessor();
            // Configuración específica para certificados digitales colombianos
            processor.setCountry(COUNTRY);
            processor.setValidationLevel("STRICT");
            return processor;
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando procesador de certificados digitales: " + e.getMessage(),
                e);
        }
    }
    
    /**
     * Crea un procesador para declaraciones tributarias
     */
    private DocumentProcessor createTaxDeclarationProcessor() throws ProcessingException {
        try {
            TaxDeclarationProcessor processor = new TaxDeclarationProcessor();
            // Configuración específica para declaraciones tributarias colombianas
            processor.setCountry(COUNTRY);
            processor.setTaxAuthority("DIAN");
            processor.setValidationLevel("STRICT");
            return processor;
        } catch (Exception e) {
            throw new ProcessingException(
                "Error creando procesador de declaraciones tributarias: " + e.getMessage(),
                e);
        }
    }
    
    @Override
    protected void configureProcessor(DocumentProcessor processor, DocumentType documentType) 
            throws ProcessingException {
        // Llamar a la configuración base
        super.configureProcessor(processor, documentType);
        
        // Configuración específica para Colombia
        if (processor != null) {
            processor.setCountry(COUNTRY);
            processor.setTaxAuthority("DIAN");
            
            // Configuración adicional según el tipo de documento
            switch (documentType) {
                case ELECTRONIC_INVOICE:
                    processor.setAdditionalConfig("DIAN_RESOLUTION_000052_2019");
                    break;
                case LEGAL_CONTRACT:
                    processor.setAdditionalConfig("COLOMBIAN_CIVIL_CODE");
                    break;
                case FINANCIAL_REPORT:
                    processor.setAdditionalConfig("NIIF_PYMES");
                    break;
                case DIGITAL_CERTIFICATE:
                    processor.setAdditionalConfig("AC_ROOT_CA");
                    break;
                case TAX_DECLARATION:
                    processor.setAdditionalConfig("DIAN_TAX_CODES");
                    break;
            }
        }
    }
    
    /**
     * Obtiene información específica sobre las regulaciones colombianas
     * 
     * @return String con información de regulaciones
     */
    public String getColombianRegulations() {
        return "Regulaciones Colombianas:\n" +
               "- DIAN Resolución 000052 de 2019 (Facturación Electrónica)\n" +
               "- Decreto 2242 de 2015 (Documentos Electrónicos)\n" +
               "- Código Civil Colombiano (Contratos)\n" +
               "- NIIF para PYMES (Reportes Financieros)\n" +
               "- AC Autoridad Certificadora Raíz (Certificados Digitales)";
    }
    
    /**
     * Obtiene los códigos de error específicos de Colombia
     * 
     * @return Array de códigos de error
     */
    public String[] getColombianErrorCodes() {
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
    public boolean isValidColombianErrorCode(String errorCode) {
        if (errorCode == null || errorCode.trim().isEmpty()) {
            return false;
        }
        
        String normalizedCode = errorCode.trim().toUpperCase();
        for (String validCode : getColombianErrorCodes()) {
            if (validCode.equals(normalizedCode)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s - Tipos soportados: %d", 
            getCreatorName(), getVersion(), getCountry(), SUPPORTED_TYPES.length);
    }
}
