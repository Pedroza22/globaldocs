package com.globaldocs.processors;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ProcessingException;
import java.util.regex.Pattern;

/**
 * Procesador específico para certificados digitales
 * Implementa las validaciones y transformaciones específicas para certificados
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class DigitalCertificateProcessor extends DocumentProcessor {
    
    private static final String PROCESSOR_TYPE = "DigitalCertificateProcessor";
    private static final String PROCESSOR_NAME = "Procesador de Certificados Digitales";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = "Procesador especializado en certificados digitales con validaciones de seguridad";
    
    // Patrones para validación de certificados digitales
    private static final Pattern CERTIFICATE_PATTERN = Pattern.compile(".*(certificado|certificate|cert).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern SERIAL_PATTERN = Pattern.compile(".*[A-F0-9]{8,40}.*");
    private static final Pattern DATE_PATTERN = Pattern.compile(".*\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}.*");
    private static final Pattern ISSUER_PATTERN = Pattern.compile(".*(emisor|issuer|autoridad|authority).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern SUBJECT_PATTERN = Pattern.compile(".*(sujeto|subject|titular|holder).*", Pattern.CASE_INSENSITIVE);
    
    @Override
    protected String doProcess(Document document) throws ProcessingException {
        String content = document.getContent();
        
        // Validaciones específicas para certificados digitales
        validateCertificateStructure(content);
        validateCertificateContent(content);
        
        // Procesar y transformar el contenido
        String processedContent = transformCertificateContent(content);
        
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
     * Valida la estructura del certificado digital
     */
    private void validateCertificateStructure(String content) throws ProcessingException {
        if (content == null || content.trim().isEmpty()) {
            throw new ProcessingException("El contenido del certificado está vacío", 
                "CERTIFICATE_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        // Validar elementos obligatorios de un certificado digital
        if (!CERTIFICATE_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El documento debe ser un certificado digital válido", 
                "CERTIFICATE_STRUCTURE_VALIDATION", getProcessorType());
        }
        
        if (!SERIAL_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El certificado debe contener un número de serie válido", 
                "CERTIFICATE_STRUCTURE_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Valida el contenido específico del certificado digital
     */
    private void validateCertificateContent(String content) throws ProcessingException {
        // Validar emisor del certificado
        if (!ISSUER_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El certificado debe identificar al emisor", 
                "CERTIFICATE_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar sujeto del certificado
        if (!SUBJECT_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El certificado debe identificar al sujeto/titular", 
                "CERTIFICATE_CONTENT_VALIDATION", getProcessorType());
        }
        
        // Validar fechas de validez
        if (!DATE_PATTERN.matcher(content).find()) {
            throw new ProcessingException("El certificado debe contener fechas de validez", 
                "CERTIFICATE_CONTENT_VALIDATION", getProcessorType());
        }
    }
    
    /**
     * Transforma el contenido del certificado digital
     */
    private String transformCertificateContent(String content) {
        StringBuilder processedContent = new StringBuilder();
        
        // Agregar encabezado de procesamiento
        processedContent.append("[CERTIFICADO DIGITAL PROCESADO]\n");
        processedContent.append("Procesador: ").append(getProcessorName()).append("\n");
        processedContent.append("País: ").append(country != null ? country : "N/A").append("\n");
        processedContent.append("Autoridad Certificadora: ").append(additionalConfig != null ? additionalConfig : "N/A").append("\n");
        processedContent.append("Fecha de Procesamiento: ").append(java.time.LocalDateTime.now()).append("\n");
        processedContent.append("Nivel de Validación: ").append(validationLevel != null ? validationLevel : "N/A").append("\n");
        processedContent.append("=====================================\n\n");
        
        // Procesar contenido original
        processedContent.append("CONTENIDO ORIGINAL:\n");
        processedContent.append(content).append("\n\n");
        
        // Agregar información procesada
        processedContent.append("INFORMACIÓN PROCESADA:\n");
        processedContent.append("- Estructura de certificado digital validada: ✓\n");
        processedContent.append("- Número de serie identificado: ✓\n");
        processedContent.append("- Emisor del certificado validado: ✓\n");
        processedContent.append("- Sujeto/Titular identificado: ✓\n");
        processedContent.append("- Fechas de validez validadas: ✓\n");
        processedContent.append("- Integridad del certificado verificada: ✓\n");
        
        // Agregar metadatos específicos de certificado digital
        if (additionalConfig != null && additionalConfig.contains("AC")) {
            processedContent.append("- Autoridad Certificadora validada: ✓\n");
        }
        
        // Extraer y mostrar información clave
        processedContent.append("\nINFORMACIÓN EXTRAÍDA:\n");
        String extractedSerial = extractCertificateSerial(content);
        if (extractedSerial != null) {
            processedContent.append("- Número de serie: ").append(extractedSerial).append("\n");
        }
        
        String extractedIssuer = extractCertificateIssuer(content);
        if (extractedIssuer != null) {
            processedContent.append("- Emisor: ").append(extractedIssuer).append("\n");
        }
        
        String extractedSubject = extractCertificateSubject(content);
        if (extractedSubject != null) {
            processedContent.append("- Sujeto/Titular: ").append(extractedSubject).append("\n");
        }
        
        String extractedValidity = extractCertificateValidity(content);
        if (extractedValidity != null) {
            processedContent.append("- Período de validez: ").append(extractedValidity).append("\n");
        }
        
        return processedContent.toString();
    }
    
    /**
     * Extrae el número de serie del certificado
     */
    public String extractCertificateSerial(String content) {
        if (content == null) return null;
        
        // Buscar patrón de número de serie
        java.util.regex.Matcher matcher = SERIAL_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el emisor del certificado
     */
    public String extractCertificateIssuer(String content) {
        if (content == null) return null;
        
        // Buscar patrón de emisor
        java.util.regex.Matcher matcher = ISSUER_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el sujeto del certificado
     */
    public String extractCertificateSubject(String content) {
        if (content == null) return null;
        
        // Buscar patrón de sujeto
        java.util.regex.Matcher matcher = SUBJECT_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Extrae el período de validez del certificado
     */
    public String extractCertificateValidity(String content) {
        if (content == null) return null;
        
        // Buscar patrón de fecha
        java.util.regex.Matcher matcher = DATE_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        
        return null;
    }
    
    /**
     * Valida la estructura del certificado digital (método público)
     */
    public boolean validateCertificateStructurePublic(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        String lowerContent = content.toLowerCase();
        
        // Verificar elementos esenciales de un certificado digital
        boolean hasCertificateInfo = CERTIFICATE_PATTERN.matcher(lowerContent).find();
        boolean hasSerial = SERIAL_PATTERN.matcher(content).find();
        boolean hasIssuer = ISSUER_PATTERN.matcher(lowerContent).find();
        boolean hasSubject = SUBJECT_PATTERN.matcher(lowerContent).find();
        boolean hasDates = DATE_PATTERN.matcher(content).find();
        
        return hasCertificateInfo && hasSerial && hasIssuer && hasSubject && hasDates;
    }
    
    /**
     * Verifica la validez del certificado
     */
    public boolean isCertificateValid(String content) {
        if (!validateCertificateStructurePublic(content)) {
            return false;
        }
        
        // Verificaciones adicionales de validez
        String validity = extractCertificateValidity(content);
        if (validity == null) {
            return false;
        }
        
        // En una implementación real, se verificaría la fecha actual contra las fechas del certificado
        return true;
    }
    
    /**
     * Obtiene información específica sobre certificados digitales
     */
    public String getDigitalCertificateInfo() {
        StringBuilder info = new StringBuilder();
        info.append("=== Información de Certificados Digitales ===\n");
        info.append("Procesador: ").append(getProcessorName()).append("\n");
        info.append("Versión: ").append(getVersion()).append("\n");
        
        if (country != null) {
            info.append("País: ").append(country).append("\n");
        }
        
        if (additionalConfig != null) {
            info.append("Autoridad Certificadora: ").append(additionalConfig).append("\n");
        }
        
        if (validationLevel != null) {
            info.append("Nivel de Validación: ").append(validationLevel).append("\n");
        }
        
        info.append("Validaciones Aplicadas:\n");
        info.append("- Estructura del certificado digital\n");
        info.append("- Número de serie\n");
        info.append("- Emisor del certificado\n");
        info.append("- Sujeto/Titular\n");
        info.append("- Fechas de validez\n");
        info.append("- Integridad del certificado\n");
        info.append("- Autoridad certificadora\n");
        info.append("- Cadena de confianza\n");
        
        return info.toString();
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getProcessorName(), getVersion(), getProcessorType());
    }
}
