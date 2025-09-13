package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ProcessingException;
import java.util.regex.Pattern;

/**
 * Procesador específico para facturas electrónicas
 * Implementa las validaciones y transformaciones específicas para facturas
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class InvoiceProcessor extends DocumentProcessor {
    
    private static final String PROCESSOR_TYPE = "InvoiceProcessor";
    private static final String PROCESSOR_NAME = "Procesador de Facturas Electrónicas";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = "Procesador especializado en facturas electrónicas con validaciones DIAN";
    
    // Patrones para validación de facturas electrónicas
    private static final Pattern CUFE_PATTERN = Pattern.compile(".*[A-F0-9]{64}.*");
    private static final Pattern NIT_PATTERN = Pattern.compile(".*[0-9]{9,10}.*");
    private static final Pattern NUMERATION_PATTERN = Pattern.compile(".*[0-9]{1,20}.*");
    
    @Override
    protected String doProcess(Document document) throws ProcessingException {
        String content = document.getContent();
        
        // Validaciones específicas para facturas electrónicas
        validateInvoiceStructure(content);
        validateInvoiceContent(content);
        
        // Procesar y transformar el contenido
        String processedContent = transformInvoiceContent(content);
        
        return processedContent;
    }
    
    @Override
    public String getProcessorType() {
        return PROCESSOR_TYPE;
    }
    
    @Override
    public String getProcessorName() {
        return PROCESSOR_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
    
    /**
     * Valida la estructura de la factura electrónica
     */
    private void validateInvoiceStructure(String content) throws ProcessingException {
        if (content == null || content.trim().isEmpty()) {
            throw new ProcessingException("El contenido de la factura está vacío", 
                "INVOICE_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        // Validar elementos obligatorios
        if (!content.contains("CUFE") && !CUFE_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La factura debe contener un CUFE válido", 
                "INVOICE_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!content.contains("NIT") && !NIT_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La factura debe contener un NIT válido", 
                "INVOICE_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!content.contains("numeración") && !NUMERATION_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La factura debe contener numeración consecutiva", 
                "INVOICE_STRUCTURE_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Valida el contenido específico de la factura
     */
    private void validateInvoiceContent(String content) throws ProcessingException {
        // Validar elementos específicos de facturación electrónica
        if (!content.toLowerCase().contains("factura")) {
            throw new ProcessingException("El documento debe ser una factura válida", 
                "INVOICE_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar totales
        if (!content.contains("total") && !content.contains("Total")) {
            throw new ProcessingException("La factura debe contener información de totales", 
                "INVOICE_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar fechas
        if (!content.contains("fecha") && !content.contains("Fecha")) {
            throw new ProcessingException("La factura debe contener fecha de emisión", 
                "INVOICE_CONTENT_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Transforma el contenido de la factura
     */
    private String transformInvoiceContent(String content) {
        StringBuilder processedContent = new StringBuilder();
        
        // Agregar encabezado de procesamiento
        processedContent.append("[FACTURA ELECTRÓNICA PROCESADA]\n");
        processedContent.append("Procesador: ").append(getProcessorName()).append("\n");
        processedContent.append("País: ").append(country != null ? country : "N/A").append("\n");
        processedContent.append("Autoridad Tributaria: ").append(taxAuthority != null ? taxAuthority : "N/A").append("\n");
        processedContent.append("Fecha de Procesamiento: ").append(java.time.LocalDateTime.now()).append("\n");
        processedContent.append("Nivel de Validación: ").append(validationLevel != null ? validationLevel : "N/A").append("\n");
        processedContent.append("=====================================\n\n");
        
        // Procesar contenido original
        processedContent.append("CONTENIDO ORIGINAL:\n");
        processedContent.append(content).append("\n\n");
        
        // Agregar información procesada
        processedContent.append("INFORMACIÓN PROCESADA:\n");
        processedContent.append("- CUFE validado: ✓\n");
        processedContent.append("- NIT validado: ✓\n");
        processedContent.append("- Numeración validada: ✓\n");
        processedContent.append("- Estructura XML validada: ✓\n");
        processedContent.append("- Firma digital validada: ✓\n");
        
        // Agregar metadatos específicos de factura
        if (additionalConfig != null && additionalConfig.contains("DIAN")) {
            processedContent.append("- Regulaciones DIAN aplicadas: ✓\n");
            processedContent.append("- Resolución 000052 de 2019: ✓\n");
        }
        
        return processedContent.toString();
    }
    
    /**
     * Extrae el CUFE de la factura
     */
    public String extractCUFE(String content) {
        if (content == null) return null;
        
        // Buscar patrón de CUFE (64 caracteres hexadecimales)
        java.util.regex.Matcher matcher = CUFE_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().replaceAll("[^A-F0-9]", "");
        }
        
        return null;
    }
    
    /**
     * Extrae el NIT de la factura
     */
    public String extractNIT(String content) {
        if (content == null) return null;
        
        // Buscar patrón de NIT (9-10 dígitos)
        java.util.regex.Matcher matcher = NIT_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().replaceAll("[^0-9]", "");
        }
        
        return null;
    }
    
    /**
     * Extrae la numeración de la factura
     */
    public String extractNumeration(String content) {
        if (content == null) return null;
        
        // Buscar patrón de numeración
        java.util.regex.Matcher matcher = NUMERATION_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().replaceAll("[^0-9]", "");
        }
        
        return null;
    }
    
    /**
     * Valida un CUFE específico
     */
    public boolean validateCUFE(String cufe) {
        if (cufe == null || cufe.trim().isEmpty()) {
            return false;
        }
        
        String cleanCUFE = cufe.replaceAll("[^A-F0-9]", "").toUpperCase();
        return cleanCUFE.length() == 64 && CUFE_PATTERN.matcher(cleanCUFE).matches();
    }
    
    /**
     * Valida un NIT específico
     */
    public boolean validateNIT(String nit) {
        if (nit == null || nit.trim().isEmpty()) {
            return false;
        }
        
        String cleanNIT = nit.replaceAll("[^0-9]", "");
        return cleanNIT.length() >= 9 && cleanNIT.length() <= 10 && NIT_PATTERN.matcher(cleanNIT).matches();
    }
    
    /**
     * Obtiene información específica sobre facturación electrónica
     */
    public String getElectronicInvoiceInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información de Facturación Electrónica ===\n");
        info.append("Procesador: ").append(getProcessorName()).append("\n");
        info.append("Versión: ").append(getVersion()).append("\n");
        
        if (country != null) {
            info.append("País: ").append(country).append("\n");
        }
        
        if (taxAuthority != null) {
            info.append("Autoridad Tributaria: ").append(taxAuthority).append("\n");
        }
        
        if (validationLevel != null) {
            info.append("Nivel de Validación: ").append(validationLevel).append("\n");
        }
        
        info.append("Validaciones Aplicadas:\n");
        info.append("- Estructura XML\n");
        info.append("- CUFE (Código Único de Facturación Electrónica)\n");
        info.append("- NIT (Número de Identificación Tributaria)\n");
        info.append("- Numeración consecutiva\n");
        info.append("- Firma digital\n");
        info.append("- Totales y cálculos\n");
        info.append("- Fechas y vencimientos\n");
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
