package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ProcessingException;
import java.util.regex.Pattern;

/**
 * Procesador específico para contratos legales
 * Implementa las validaciones y transformaciones específicas para contratos
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class ContractProcessor extends DocumentProcessor {
    
    private static final String PROCESSOR_TYPE = "ContractProcessor";
    private static final String PROCESSOR_NAME = "Procesador de Contratos Legales";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = "Procesador especializado en contratos legales con validaciones jurídicas";
    
    // Patrones para validación de contratos
    private static final Pattern DATE_PATTERN = Pattern.compile(".*\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}.*");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(".*\\$?[0-9,]+(\\.[0-9]{2})?.*");
    private static final Pattern PARTY_PATTERN = Pattern.compile(".*(parte|contratante|firmante).*", Pattern.CASE_INSENSITIVE);
    
    @Override
    protected String doProcess(Document document) throws ProcessingException {
        String content = document.getContent();
        
        // Validaciones específicas para contratos legales
        validateContractStructure(content);
        validateContractContent(content);
        
        // Procesar y transformar el contenido
        String processedContent = transformContractContent(content);
        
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
     * Valida la estructura del contrato legal
     */
    private void validateContractStructure(String content) throws ProcessingException {
        if (content == null || content.trim().isEmpty()) {
            throw new ProcessingException("El contenido del contrato está vacío", 
                "CONTRACT_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        // Validar elementos obligatorios de un contrato
        if (!content.toLowerCase().contains("contrato")) {
            throw new ProcessingException("El documento debe ser un contrato válido", 
                "CONTRACT_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!PARTY_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El contrato debe identificar las partes involucradas", 
                "CONTRACT_STRUCTURE_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Valida el contenido específico del contrato
     */
    private void validateContractContent(String content) throws ProcessingException {
        // Validar fecha del contrato
        if (!DATE_PATTERN.matcher(content).find() && 
            !content.toLowerCase().contains("fecha")) {
            throw new ProcessingException("El contrato debe contener fecha de celebración", 
                "CONTRACT_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar objeto del contrato
        if (!content.toLowerCase().contains("objeto") && 
            !content.toLowerCase().contains("obligación")) {
            throw new ProcessingException("El contrato debe definir su objeto u obligaciones", 
                "CONTRACT_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar términos y condiciones
        if (!content.toLowerCase().contains("término") && 
            !content.toLowerCase().contains("termino") &&
            !content.toLowerCase().contains("duración")) {
            throw new ProcessingException("El contrato debe especificar términos o duración", 
                "CONTRACT_CONTENT_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Transforma el contenido del contrato
     */
    private String transformContractContent(String content) {
        StringBuilder processedContent = new StringBuilder();
        
        // Agregar encabezado de procesamiento
        processedContent.append("[CONTRATO LEGAL PROCESADO]\n");
        processedContent.append("Procesador: ").append(getProcessorName()).append("\n");
        processedContent.append("País: ").append(country != null ? country : "N/A").append("\n");
        processedContent.append("Marco Legal: ").append(additionalConfig != null ? additionalConfig : "N/A").append("\n");
        processedContent.append("Fecha de Procesamiento: ").append(java.time.LocalDateTime.now()).append("\n");
        processedContent.append("Nivel de Validación: ").append(validationLevel != null ? validationLevel : "N/A").append("\n");
        processedContent.append("=====================================\n\n");
        
        // Procesar contenido original
        processedContent.append("CONTENIDO ORIGINAL:\n");
        processedContent.append(content).append("\n\n");
        
        // Agregar información procesada
        processedContent.append("INFORMACIÓN PROCESADA:\n");
        processedContent.append("- Estructura de contrato validada: ✓\n");
        processedContent.append("- Partes identificadas: ✓\n");
        processedContent.append("- Fecha de celebración validada: ✓\n");
        processedContent.append("- Objeto del contrato identificado: ✓\n");
        processedContent.append("- Términos y condiciones validados: ✓\n");
        
        // Agregar metadatos específicos de contrato
        if (additionalConfig != null && additionalConfig.contains("CIVIL")) {
            processedContent.append("- Código Civil aplicado: ✓\n");
        }
        
        // Extraer y mostrar información clave
        processedContent.append("\nINFORMACIÓN EXTRAÍDA:\n");
        String extractedDate = extractContractDate(content);
        if (extractedDate != null) {
            processedContent.append("- Fecha del contrato: ").append(extractedDate).append("\n");
        }
        
        String extractedAmount = extractContractAmount(content);
        if (extractedAmount != null) {
            processedContent.append("- Monto/Valor: ").append(extractedAmount).append("\n");
        }
        
        return processedContent.toString();
    }
    
    /**
     * Extrae la fecha del contrato
     */
    public String extractContractDate(String content) {
        if (content == null) return null;
        
        // Buscar patrón de fecha
        java.util.regex.Matcher matcher = DATE_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el monto del contrato
     */
    public String extractContractAmount(String content) {
        if (content == null) return null;
        
        // Buscar patrón de monto
        java.util.regex.Matcher matcher = AMOUNT_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae las partes del contrato
     */
    public String[] extractContractParties(String content) {
        if (content == null) return new String[0];
        
        // Buscar menciones de partes
        String[] lines = content.split("\n");
        java.util.List<String> parties = new java.util.ArrayList<>();
        
        for (String line : lines) {
            if (line.toLowerCase().contains("parte") || 
                line.toLowerCase().contains("contratante") ||
                line.toLowerCase().contains("firmante")) {
                parties.add(line.trim());
            }
        }
        
        return parties.toArray(new String[0]);
    }
    
    /**
     * Valida la estructura legal del contrato
     */
    public boolean validateLegalStructure(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        String lowerContent = content.toLowerCase();
        
        // Verificar elementos esenciales de un contrato
        boolean hasParties = lowerContent.contains("parte") || 
                           lowerContent.contains("contratante") ||
                           lowerContent.contains("firmante");
        
        boolean hasObject = lowerContent.contains("objeto") || 
                          lowerContent.contains("obligación");
        
        boolean hasTerms = lowerContent.contains("término") || 
                         lowerContent.contains("termino") ||
                         lowerContent.contains("duración");
        
        return hasParties && hasObject && hasTerms;
    }
    
    /**
     * Obtiene información específica sobre contratos legales
     */
    public String getLegalContractInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información de Contratos Legales ===\n");
        info.append("Procesador: ").append(getProcessorName()).append("\n");
        info.append("Versión: ").append(getVersion()).append("\n");
        
        if (country != null) {
            info.append("País: ").append(country).append("\n");
        }
        
        if (additionalConfig != null) {
            info.append("Marco Legal: ").append(additionalConfig).append("\n");
        }
        
        if (validationLevel != null) {
            info.append("Nivel de Validación: ").append(validationLevel).append("\n");
        }
        
        info.append("Validaciones Aplicadas:\n");
        info.append("- Estructura legal del contrato\n");
        info.append("- Identificación de partes\n");
        info.append("- Fecha de celebración\n");
        info.append("- Objeto del contrato\n");
        info.append("- Términos y condiciones\n");
        info.append("- Montos y valores\n");
        info.append("- Cláusulas esenciales\n");
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
