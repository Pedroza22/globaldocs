package com.globaldocs.adapter;

import com.globaldocs.model.Document;
import com.globaldocs.exceptions.DocumentParseException;

/**
 * Interfaz que define el contrato para los lectores de documentos
 * Implementa el patrón Adapter para diferentes formatos de archivo
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public interface DocumentReader {
    
    /**
     * Lee y parsea el contenido de un documento
     * 
     * @param document Documento a leer
     * @return Contenido parseado del documento
     * @throws DocumentParseException Si ocurre un error durante la lectura
     */
    String readDocument(Document document) throws DocumentParseException;
    
    /**
     * Verifica si este lector puede manejar el tipo de archivo especificado
     * 
     * @param fileExtension Extensión del archivo (sin el punto)
     * @return true si puede manejar el formato, false en caso contrario
     */
    boolean canHandle(String fileExtension);
    
    /**
     * Obtiene los formatos soportados por este lector
     * 
     * @return Array de extensiones soportadas
     */
    String[] getSupportedFormats();
    
    /**
     * Valida la estructura básica del documento antes de procesarlo
     * 
     * @param document Documento a validar
     * @return true si la estructura es válida, false en caso contrario
     * @throws DocumentParseException Si la estructura es inválida
     */
    boolean validateStructure(Document document) throws DocumentParseException;
    
    /**
     * Obtiene metadatos adicionales del documento
     * 
     * @param document Documento del cual extraer metadatos
     * @return String con metadatos en formato JSON o texto plano
     * @throws DocumentParseException Si no se pueden extraer los metadatos
     */
    String extractMetadata(Document document) throws DocumentParseException;
    
    /**
     * Obtiene el nombre del lector
     * 
     * @return Nombre descriptivo del lector
     */
    String getReaderName();
    
    /**
     * Obtiene la versión del lector
     * 
     * @return Versión del lector
     */
    String getVersion();
}
