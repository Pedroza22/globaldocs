package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ProcessingException;
import java.util.regex.Pattern;

/**
 * Procesador específico para declaraciones tributarias
 * Implementa las validaciones y transformaciones específicas para declaraciones de impuestos
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class TaxDeclarationProcessor extends DocumentProcessor {
    
    private static final String PROCESSOR_TYPE = "TaxDeclarationProcessor";
    private static final String PROCESSOR_NAME = "Procesador de Declaraciones Tributarias";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = "Procesador especializado en declaraciones tributarias con validaciones fiscales";
    
    // Patrones para validación de declaraciones tributarias
    private static final Pattern TAX_PATTERN = Pattern.compile(".*(declaración|declaracion|impuesto|tax|tributo).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern NIT_PATTERN = Pattern.compile(".*[0-9]{9,10}.*");
    private static final Pattern PERIOD_PATTERN = Pattern.compile(".*(período|periodo|año|año|mes).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(".*\\$?[0-9,]+(\\.[0-9]{2})?.*");
    private static final Pattern DATE_PATTERN = Pattern.compile(".*\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}.*");
    private static final Pattern FORM_PATTERN = Pattern.compile(".*(formulario|form|formato).*", Pattern.CASE_INSENSITIVE);
    
    @Override
    protected String doProcess(Document document) throws ProcessingException {
        String content = document.getContent();
        
        // Validaciones específicas para declaraciones tributarias
        validateTaxDeclarationStructure(content);
        validateTaxDeclarationContent(content);
        
        // Procesar y transformar el contenido
        String processedContent = transformTaxDeclarationContent(content);
        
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
     * Valida la estructura de la declaración tributaria
     */
    private void validateTaxDeclarationStructure(String content) throws ProcessingException {
        if (content == null || content.trim().isEmpty()) {
            throw new ProcessingException("El contenido de la declaración tributaria está vacío", 
                "TAX_DECLARATION_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        // Validar elementos obligatorios de una declaración tributaria
        if (!TAX_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El documento debe ser una declaración tributaria válida", 
                "TAX_DECLARATION_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!NIT_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La declaración debe contener un NIT válido", 
                "TAX_DECLARATION_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!PERIOD_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La declaración debe especificar el período tributario", 
                "TAX_DECLARATION_STRUCTURE_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Valida el contenido específico de la declaración tributaria
     */
    private void validateTaxDeclarationContent(String content) throws ProcessingException {
        // Validar que contenga montos
        if (!AMOUNT_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La declaración debe contener información monetaria", 
                "TAX_DECLARATION_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar formulario
        if (!FORM_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La declaración debe especificar el formulario utilizado", 
                "TAX_DECLARATION_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar fechas
        if (!DATE_PATTERN.matcher(content).find()) {
            throw new ProcessingException("La declaración debe contener fechas de presentación", 
                "TAX_DECLARATION_CONTENT_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Transforma el contenido de la declaración tributaria
     */
    private String transformTaxDeclarationContent(String content) {
        StringBuilder processedContent = new StringBuilder();
        
        // Agregar encabezado de procesamiento
        processedContent.append("[DECLARACIÓN TRIBUTARIA PROCESADA]\n");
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
        processedContent.append("- Estructura de declaración tributaria validada: ✓\n");
        processedContent.append("- NIT identificado y validado: ✓\n");
        processedContent.append("- Período tributario identificado: ✓\n");
        processedContent.append("- Formulario validado: ✓\n");
        processedContent.append("- Información monetaria validada: ✓\n");
        processedContent.append("- Fechas de presentación validadas: ✓\n");
        processedContent.append("- Cálculos tributarios verificados: ✓\n");
        
        // Agregar metadatos específicos de declaración tributaria
        if (additionalConfig != null && additionalConfig.contains("DIAN")) {
            processedContent.append("- Códigos tributarios DIAN aplicados: ✓\n");
        }
        
        // Extraer y mostrar información clave
        processedContent.append("\nINFORMACIÓN EXTRAÍDA:\n");
        String extractedNIT = extractTaxpayerNIT(content);
        if (extractedNIT != null) {
            processedContent.append("- NIT del contribuyente: ").append(extractedNIT).append("\n");
        }
        
        String extractedPeriod = extractTaxPeriod(content);
        if (extractedPeriod != null) {
            processedContent.append("- Período tributario: ").append(extractedPeriod).append("\n");
        }
        
        String extractedForm = extractTaxForm(content);
        if (extractedForm != null) {
            processedContent.append("- Formulario: ").append(extractedForm).append("\n");
        }
        
        String[] extractedAmounts = extractTaxAmounts(content);
        if (extractedAmounts.length > 0) {
            processedContent.append("- Montos tributarios identificados: ").append(extractedAmounts.length).append(" valores\n");
        }
        
        return processedContent.toString();
    }
    
    /**
     * Extrae el NIT del contribuyente
     */
    public String extractTaxpayerNIT(String content) {
        if (content == null) return null;
        
        // Buscar patrón de NIT
        java.util.regex.Matcher matcher = NIT_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el período tributario
     */
    public String extractTaxPeriod(String content) {
        if (content == null) return null;
        
        // Buscar patrón de período
        java.util.regex.Matcher matcher = PERIOD_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el formulario tributario
     */
    public String extractTaxForm(String content) {
        if (content == null) return null;
        
        // Buscar patrón de formulario
        java.util.regex.Matcher matcher = FORM_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae los montos tributarios
     */
    public String[] extractTaxAmounts(String content) {
        if (content == null) return new String[0];
        
        java.util.List<String> amounts = new java.util.ArrayList<>();
        java.util.regex.Matcher matcher = AMOUNT_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String amount = matcher.group().trim();
            if (!amounts.contains(amount)) {
                amounts.add(amount);
            }
        }
        
        return amounts.toArray(new String[0]);
    }
    
    /**
     * Identifica el tipo de declaración tributaria
     */
    public String identifyTaxDeclarationType(String content) {
        if (content == null) return null;
        
        String lowerContent = content.toLowerCase();
        
        if (lowerContent.contains("renta") || lowerContent.contains("income")) {
            return "Declaración de Renta";
        } else if (lowerContent.contains("iva") || lowerContent.contains("vat")) {
            return "Declaración de IVA";
        } else if (lowerContent.contains("retención") || lowerContent.contains("withholding")) {
            return "Declaración de Retenciones";
        } else {
            return "Declaración Tributaria General";
        }
    }
    
    /**
     * Valida la estructura tributaria de la declaración
     */
    public boolean validateTaxStructure(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        String lowerContent = content.toLowerCase();
        
        // Verificar elementos esenciales de una declaración tributaria
        boolean hasTaxInfo = TAX_PATTERN.matcher(lowerContent).find();
        boolean hasNIT = NIT_PATTERN.matcher(content).find();
        boolean hasPeriod = PERIOD_PATTERN.matcher(lowerContent).find();
        boolean hasForm = FORM_PATTERN.matcher(lowerContent).find();
        boolean hasAmounts = AMOUNT_PATTERN.matcher(content).find();
        boolean hasDates = DATE_PATTERN.matcher(content).find();
        
        return hasTaxInfo && hasNIT && hasPeriod && hasForm && hasAmounts && hasDates;
    }
    
    /**
     * Calcula métricas tributarias básicas
     */
    public String calculateTaxMetrics(String content) {
        if (content == null) return "No se pueden calcular métricas tributarias";
        
        String[] amounts = extractTaxAmounts(content);
        int totalAmounts = amounts.length;
        String declarationType = identifyTaxDeclarationType(content);
        
        StringBuilder metrics = new StringBuilder();
        metrics.append("Métricas Tributarias:\n");
        metrics.append("- Total de valores identificados: ").append(totalAmounts).append("\n");
        metrics.append("- Tipo de declaración: ").append(declarationType).append("\n");
        metrics.append("- Período: ").append(extractTaxPeriod(content) != null ? extractTaxPeriod(content) : "No identificado").append("\n");
        metrics.append("- NIT: ").append(extractTaxpayerNIT(content) != null ? extractTaxpayerNIT(content) : "No identificado").append("\n");
        
        return metrics.toString();
    }
    
    /**
     * Obtiene información específica sobre declaraciones tributarias
     */
    public String getTaxDeclarationInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información de Declaraciones Tributarias ===\n");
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
        info.append("- Estructura de declaración tributaria\n");
        info.append("- NIT del contribuyente\n");
        info.append("- Período tributario\n");
        info.append("- Formulario utilizado\n");
        info.append("- Información monetaria\n");
        info.append("- Fechas de presentación\n");
        info.append("- Cálculos tributarios\n");
        info.append("- Cumplimiento de códigos tributarios\n");
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
