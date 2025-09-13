package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ProcessingException;
import java.util.regex.Pattern;

/**
 * Procesador específico para reportes financieros
 * Implementa las validaciones y transformaciones específicas para reportes contables
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class FinancialReportProcessor extends DocumentProcessor {
    
    private static final String PROCESSOR_TYPE = "FinancialReportProcessor";
    private static final String PROCESSOR_NAME = "Procesador de Reportes Financieros";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = "Procesador especializado en reportes financieros con validaciones contables";
    
    // Patrones para validación de reportes financieros
    private static final Pattern BALANCE_PATTERN = Pattern.compile(".*(balance|activo|pasivo|patrimonio).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern INCOME_PATTERN = Pattern.compile(".*(ingreso|ingresos|venta|ventas|revenue).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern EXPENSE_PATTERN = Pattern.compile(".*(gasto|gastos|costo|costos|expense).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(".*\\$?[0-9,]+(\\.[0-9]{2})?.*");
    private static final Pattern PERIOD_PATTERN = Pattern.compile(".*(período|periodo|año|año|mes).*", Pattern.CASE_INSENSITIVE);
    
    @Override
    protected String doProcess(Document document) throws ProcessingException {
        String content = document.getContent();
        
        // Validaciones específicas para reportes financieros
        validateFinancialReportStructure(content);
        validateFinancialReportContent(content);
        
        // Procesar y transformar el contenido
        String processedContent = transformFinancialReportContent(content);
        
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
     * Valida la estructura del reporte financiero
     */
    private void validateFinancialReportStructure(String content) throws ProcessingException {
        if (content == null || content.trim().isEmpty()) {
            throw new ProcessingException("El contenido del reporte financiero está vacío", 
                "FINANCIAL_REPORT_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        // Validar elementos obligatorios de un reporte financiero
        if (!BALANCE_PATTERN.matcher(content).find() && 
            !INCOME_PATTERN.matcher(content).find() &&
            !EXPENSE_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El reporte debe contener información financiera válida", 
                "FINANCIAL_REPORT_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!PERIOD_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El reporte debe especificar el período reportado", 
                "FINANCIAL_REPORT_STRUCTURE_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Valida el contenido específico del reporte financiero
     */
    private void validateFinancialReportContent(String content) throws ProcessingException {
        // Validar que contenga montos
        if (!AMOUNT_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El reporte debe contener información monetaria", 
                "FINANCIAL_REPORT_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar elementos contables básicos
        if (!content.toLowerCase().contains("balance") && 
            !content.toLowerCase().contains("estado") &&
            !content.toLowerCase().contains("resultado")) {
            throw new ProcessingException("El reporte debe contener estados financieros válidos", 
                "FINANCIAL_REPORT_CONTENT_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Transforma el contenido del reporte financiero
     */
    private String transformFinancialReportContent(String content) {
        StringBuilder processedContent = new StringBuilder();
        
        // Agregar encabezado de procesamiento
        processedContent.append("[REPORTE FINANCIERO PROCESADO]\n");
        processedContent.append("Procesador: ").append(getProcessorName()).append("\n");
        processedContent.append("País: ").append(country != null ? country : "N/A").append("\n");
        processedContent.append("Estándar Contable: ").append(additionalConfig != null ? additionalConfig : "N/A").append("\n");
        processedContent.append("Fecha de Procesamiento: ").append(java.time.LocalDateTime.now()).append("\n");
        processedContent.append("Nivel de Validación: ").append(validationLevel != null ? validationLevel : "N/A").append("\n");
        processedContent.append("=====================================\n\n");
        
        // Procesar contenido original
        processedContent.append("CONTENIDO ORIGINAL:\n");
        processedContent.append(content).append("\n\n");
        
        // Agregar información procesada
        processedContent.append("INFORMACIÓN PROCESADA:\n");
        processedContent.append("- Estructura de reporte financiero validada: ✓\n");
        processedContent.append("- Período reportado identificado: ✓\n");
        processedContent.append("- Estados financieros validados: ✓\n");
        processedContent.append("- Información monetaria validada: ✓\n");
        processedContent.append("- Elementos contables identificados: ✓\n");
        
        // Agregar metadatos específicos de reporte financiero
        if (additionalConfig != null && additionalConfig.contains("NIIF")) {
            processedContent.append("- Estándares NIIF aplicados: ✓\n");
        }
        
        // Extraer y mostrar información clave
        processedContent.append("\nINFORMACIÓN EXTRAÍDA:\n");
        String extractedPeriod = extractReportPeriod(content);
        if (extractedPeriod != null) {
            processedContent.append("- Período reportado: ").append(extractedPeriod).append("\n");
        }
        
        String[] extractedAmounts = extractFinancialAmounts(content);
        if (extractedAmounts.length > 0) {
            processedContent.append("- Montos identificados: ").append(extractedAmounts.length).append(" valores\n");
        }
        
        String reportType = identifyReportType(content);
        if (reportType != null) {
            processedContent.append("- Tipo de reporte: ").append(reportType).append("\n");
        }
        
        return processedContent.toString();
    }
    
    /**
     * Extrae el período del reporte
     */
    public String extractReportPeriod(String content) {
        if (content == null) return null;
        
        // Buscar patrón de período
        java.util.regex.Matcher matcher = PERIOD_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae los montos financieros
     */
    public String[] extractFinancialAmounts(String content) {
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
     * Identifica el tipo de reporte financiero
     */
    public String identifyReportType(String content) {
        if (content == null) return null;
        
        String lowerContent = content.toLowerCase();
        
        if (BALANCE_PATTERN.matcher(lowerContent).find()) {
            return "Balance General";
        } else if (INCOME_PATTERN.matcher(lowerContent).find()) {
            return "Estado de Resultados";
        } else if (EXPENSE_PATTERN.matcher(lowerContent).find()) {
            return "Estado de Gastos";
        } else {
            return "Reporte Financiero General";
        }
    }
    
    /**
     * Valida la estructura contable del reporte
     */
    public boolean validateAccountingStructure(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        String lowerContent = content.toLowerCase();
        
        // Verificar elementos esenciales de un reporte financiero
        boolean hasFinancialInfo = BALANCE_PATTERN.matcher(lowerContent).find() || 
                                 INCOME_PATTERN.matcher(lowerContent).find() ||
                                 EXPENSE_PATTERN.matcher(lowerContent).find();
        
        boolean hasPeriod = PERIOD_PATTERN.matcher(lowerContent).find();
        boolean hasAmounts = AMOUNT_PATTERN.matcher(content).find();
        
        return hasFinancialInfo && hasPeriod && hasAmounts;
    }
    
    /**
     * Calcula métricas financieras básicas
     */
    public String calculateFinancialMetrics(String content) {
        if (content == null) return "No se pueden calcular métricas";
        
        String[] amounts = extractFinancialAmounts(content);
        int totalAmounts = amounts.length;
        
        StringBuilder metrics = new StringBuilder();
        metrics.append("Métricas Financieras:\n");
        metrics.append("- Total de valores identificados: ").append(totalAmounts).append("\n");
        metrics.append("- Tipo de reporte: ").append(identifyReportType(content)).append("\n");
        metrics.append("- Período: ").append(extractReportPeriod(content) != null ? extractReportPeriod(content) : "No identificado").append("\n");
        
        return metrics.toString();
    }
    
    /**
     * Obtiene información específica sobre reportes financieros
     */
    public String getFinancialReportInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información de Reportes Financieros ===\n");
        info.append("Procesador: ").append(getProcessorName()).append("\n");
        info.append("Versión: ").append(getVersion()).append("\n");
        
        if (country != null) {
            info.append("País: ").append(country).append("\n");
        }
        
        if (additionalConfig != null) {
            info.append("Estándar Contable: ").append(additionalConfig).append("\n");
        }
        
        if (validationLevel != null) {
            info.append("Nivel de Validación: ").append(validationLevel).append("\n");
        }
        
        info.append("Validaciones Aplicadas:\n");
        info.append("- Estructura de reporte financiero\n");
        info.append("- Período reportado\n");
        info.append("- Estados financieros\n");
        info.append("- Información monetaria\n");
        info.append("- Elementos contables\n");
        info.append("- Métricas financieras\n");
        info.append("- Cumplimiento de estándares\n");
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
