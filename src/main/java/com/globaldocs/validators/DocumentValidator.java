package com.globaldocs.validators;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.ValidationException;
import java.util.List;

/**
 * Interfaz base para validadores de documentos
 * Define el contrato para la validación de documentos según regulaciones específicas por país
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public interface DocumentValidator {
    
    /**
     * Valida un documento completo
     * 
     * @param document Documento a validar
     * @return true si el documento es válido, false en caso contrario
     * @throws ValidationException Si ocurre un error durante la validación
     */
    boolean validateDocument(Document document) throws ValidationException;
    
    /**
     * Valida la estructura del documento
     * 
     * @param document Documento a validar
     * @return true si la estructura es válida, false en caso contrario
     * @throws ValidationException Si la estructura es inválida
     */
    boolean validateStructure(Document document) throws ValidationException;
    
    /**
     * Valida el contenido del documento
     * 
     * @param document Documento a validar
     * @return true si el contenido es válido, false en caso contrario
     * @throws ValidationException Si el contenido es inválido
     */
    boolean validateContent(Document document) throws ValidationException;
    
    /**
     * Valida los metadatos del documento
     * 
     * @param document Documento a validar
     * @return true si los metadatos son válidos, false en caso contrario
     * @throws ValidationException Si los metadatos son inválidos
     */
    boolean validateMetadata(Document document) throws ValidationException;
    
    /**
     * Valida el formato del archivo
     * 
     * @param document Documento a validar
     * @return true si el formato es válido, false en caso contrario
     * @throws ValidationException Si el formato es inválido
     */
    boolean validateFormat(Document document) throws ValidationException;
    
    /**
     * Obtiene la lista de errores de validación
     * 
     * @return Lista de errores encontrados
     */
    List<String> getValidationErrors();
    
    /**
     * Obtiene la lista de advertencias de validación
     * 
     * @return Lista de advertencias encontradas
     */
    List<String> getValidationWarnings();
    
    /**
     * Limpia las listas de errores y advertencias
     */
    void clearValidationResults();
    
    /**
     * Obtiene el país para el cual este validador está configurado
     * 
     * @return País del validador
     */
    String getCountry();
    
    /**
     * Obtiene la autoridad tributaria
     * 
     * @return Nombre de la autoridad tributaria
     */
    String getTaxAuthority();
    
    /**
     * Obtiene el nivel de complejidad de validación
     * 
     * @return Nivel de complejidad (1-5, donde 5 es el más complejo)
     */
    int getValidationComplexity();
    
    /**
     * Verifica si el validador requiere validación especial
     * 
     * @return true si requiere validación especial, false en caso contrario
     */
    boolean requiresSpecialValidation();
    
    /**
     * Obtiene información sobre las regulaciones aplicadas
     * 
     * @return String con información de las regulaciones
     */
    String getRegulationInfo();
    
    /**
     * Obtiene el nombre del validador
     * 
     * @return Nombre descriptivo del validador
     */
    String getValidatorName();
    
    /**
     * Obtiene la versión del validador
     * 
     * @return Versión del validador
     */
    String getVersion();
}
