package com.globaldocs.abstractfactory;

import com.globaldocs.model.Country;
import com.globaldocs.validators.DocumentValidator;
import com.globaldocs.exceptions.ProcessingException;

/**
 * Interfaz Abstract Factory para crear componentes específicos por país
 * Cada país implementa su propia factory con sus regulaciones específicas
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public interface CountryFactory {
    
    /**
     * Crea un validador específico para el país
     * 
     * @return DocumentValidator configurado para las regulaciones del país
     * @throws ProcessingException Si no se puede crear el validador
     */
    DocumentValidator createValidator() throws ProcessingException;
    
    /**
     * Obtiene el país asociado a esta factory
     * 
     * @return Country que maneja esta factory
     */
    Country getCountry();
    
    /**
     * Verifica si esta factory puede manejar el país especificado
     * 
     * @param country País a verificar
     * @return true si puede manejar el país, false en caso contrario
     */
    boolean canHandle(Country country);
    
    /**
     * Obtiene la autoridad tributaria del país
     * 
     * @return Nombre de la autoridad tributaria
     */
    String getTaxAuthority();
    
    /**
     * Obtiene la moneda oficial del país
     * 
     * @return Código de la moneda oficial
     */
    String getCurrency();
    
    /**
     * Obtiene el nivel de complejidad de validación para este país
     * 
     * @return Nivel de complejidad (1-5, donde 5 es el más complejo)
     */
    int getValidationComplexity();
    
    /**
     * Verifica si el país requiere validación especial
     * 
     * @return true si requiere validación especial, false en caso contrario
     */
    boolean requiresSpecialValidation();
    
    /**
     * Obtiene información sobre las regulaciones del país
     * 
     * @return String con información de las regulaciones
     */
    String getRegulationInfo();
    
    /**
     * Obtiene los tipos de documentos soportados en este país
     * 
     * @return Array de tipos de documentos soportados
     */
    String[] getSupportedDocumentTypes();
    
    /**
     * Verifica si un tipo de documento está soportado en este país
     * 
     * @param documentType Tipo de documento a verificar
     * @return true si está soportado, false en caso contrario
     */
    boolean supportsDocumentType(String documentType);
    
    /**
     * Obtiene el nombre de la factory
     * 
     * @return Nombre descriptivo de la factory
     */
    String getFactoryName();
    
    /**
     * Obtiene la versión de la factory
     * 
     * @return Versión de la factory
     */
    String getVersion();
}
