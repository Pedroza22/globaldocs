package com.globaldocs.factorymethod;

import com.globaldocs.model.DocumentType;
import com.globaldocs.processors.DocumentProcessor;
import com.globaldocs.exceptions.ProcessingException;

/**
 * Clase abstracta Creator del patrón Factory Method
 * Define el método factory para crear procesadores de documentos específicos
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public abstract class ProcessorCreator {
    
    /**
     * Método factory abstracto que debe ser implementado por las subclases
     * Crea un procesador específico para el tipo de documento dado
     * 
     * @param documentType Tipo de documento para el cual crear el procesador
     * @return DocumentProcessor apropiado para el tipo de documento
     * @throws ProcessingException Si no se puede crear el procesador
     */
    public abstract DocumentProcessor createProcessor(DocumentType documentType) throws ProcessingException;
    
    /**
     * Método template que define el flujo de procesamiento
     * Utiliza el método factory para obtener el procesador apropiado
     * 
     * @param documentType Tipo de documento a procesar
     * @return DocumentProcessor configurado para el tipo de documento
     * @throws ProcessingException Si ocurre un error durante la creación
     */
    public final DocumentProcessor getProcessor(DocumentType documentType) throws ProcessingException {
        if (documentType == null) {
            throw new ProcessingException("El tipo de documento no puede ser nulo", 
                "PROCESSOR_CREATION", getCreatorName());
        }
        
        // Validar que el tipo de documento sea soportado
        if (!supportsDocumentType(documentType)) {
            throw new ProcessingException(
                String.format("Tipo de documento no soportado: %s. Tipos soportados: %s", 
                    documentType.getDisplayName(), getSupportedDocumentTypes()),
                "UNSUPPORTED_DOCUMENT_TYPE", 
                getCreatorName());
        }
        
        // Crear el procesador usando el método factory
        DocumentProcessor processor = createProcessor(documentType);
        
        // Configurar el procesador
        configureProcessor(processor, documentType);
        
        return processor;
    }
    
    /**
     * Configura el procesador después de su creación
     * Método hook que puede ser sobrescrito por las subclases
     * 
     * @param processor Procesador a configurar
     * @param documentType Tipo de documento
     * @throws ProcessingException Si ocurre un error durante la configuración
     */
    protected void configureProcessor(DocumentProcessor processor, DocumentType documentType) 
            throws ProcessingException {
        // Configuración por defecto - puede ser sobrescrita por las subclases
        if (processor != null) {
            processor.setCreatorName(getCreatorName());
            processor.setCreatorVersion(getVersion());
        }
    }
    
    /**
     * Verifica si este creator puede manejar el tipo de documento especificado
     * 
     * @param documentType Tipo de documento a verificar
     * @return true si puede manejar el tipo, false en caso contrario
     */
    public abstract boolean supportsDocumentType(DocumentType documentType);
    
    /**
     * Obtiene los tipos de documentos soportados por este creator
     * 
     * @return Array de tipos de documentos soportados
     */
    public abstract DocumentType[] getSupportedDocumentTypes();
    
    /**
     * Obtiene el nombre del creator
     * 
     * @return Nombre descriptivo del creator
     */
    public abstract String getCreatorName();
    
    /**
     * Obtiene la versión del creator
     * 
     * @return Versión del creator
     */
    public abstract String getVersion();
    
    /**
     * Obtiene el país asociado a este creator
     * 
     * @return País que maneja este creator
     */
    public abstract String getCountry();
    
    /**
     * Obtiene información sobre las capacidades del creator
     * 
     * @return String con información de las capacidades
     */
    public String getCapabilities() {
        StringBuilder capabilities = new StringBuilder();
        capabilities.append("Creator: ").append(getCreatorName()).append("\n");
        capabilities.append("Versión: ").append(getVersion()).append("\n");
        capabilities.append("País: ").append(getCountry()).append("\n");
        capabilities.append("Tipos soportados: ");
        
        DocumentType[] supportedTypes = getSupportedDocumentTypes();
        for (int i = 0; i < supportedTypes.length; i++) {
            if (i > 0) capabilities.append(", ");
            capabilities.append(supportedTypes[i].getDisplayName());
        }
        
        return capabilities.toString();
    }
    
    /**
     * Obtiene estadísticas del creator
     * 
     * @return String con estadísticas
     */
    public String getStatistics() {
        DocumentType[] supportedTypes = getSupportedDocumentTypes();
        return String.format("Creator: %s - Tipos soportados: %d - País: %s", 
            getCreatorName(), supportedTypes.length, getCountry());
    }
    
    /**
     * Valida la configuración del creator
     * 
     * @return true si la configuración es válida, false en caso contrario
     * @throws ProcessingException Si la configuración es inválida
     */
    public boolean validateConfiguration() throws ProcessingException {
        if (getCreatorName() == null || getCreatorName().trim().isEmpty()) {
            throw new ProcessingException("El nombre del creator no puede ser nulo o vacío");
        }
        
        if (getVersion() == null || getVersion().trim().isEmpty()) {
            throw new ProcessingException("La versión del creator no puede ser nula o vacía");
        }
        
        if (getCountry() == null || getCountry().trim().isEmpty()) {
            throw new ProcessingException("El país del creator no puede ser nulo o vacío");
        }
        
        DocumentType[] supportedTypes = getSupportedDocumentTypes();
        if (supportedTypes == null || supportedTypes.length == 0) {
            throw new ProcessingException("El creator debe soportar al menos un tipo de documento");
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return String.format("%s v%s - %s", getCreatorName(), getVersion(), getCountry());
    }
}
