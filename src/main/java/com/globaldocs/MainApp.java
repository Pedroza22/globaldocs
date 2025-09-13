package com.globaldocs;

import com.globaldocs.model.*;
import com.globaldocs.factorymethod.ProcessorCreator;
import com.globaldocs.factorymethod.ColombiaProcessorCreator;
import com.globaldocs.processing.BatchProcessor;

import java.util.Arrays;
import java.util.List;

/**
 * Aplicación principal del sistema GlobalDocs
 * Demuestra el uso del patrón Factory Method para procesar documentos
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class MainApp {
    
    public static void main(String[] args) {
        System.out.println("=== Sistema GlobalDocs - Procesamiento de Documentos Empresariales ===\n");
        
        try {
            // Crear documentos de ejemplo
            List<Document> documents = createSampleDocuments();
            
            // Crear factory para Colombia (usando Factory Method Pattern)
            ProcessorCreator colombiaFactory = new ColombiaProcessorCreator();
            
            // Procesar documentos individualmente
            System.out.println("--- Procesamiento Individual ---");
            for (Document doc : documents) {
                try {
                    var processor = colombiaFactory.createProcessor(doc.getType());
                    var result = processor.processDocument(doc);
                    System.out.println("✓ Documento procesado: " + doc.getFileName() + 
                                     " - Estado: " + result.getStatus() + 
                                     " - País: " + doc.getCountry());
                } catch (Exception e) {
                    System.err.println("✗ Error procesando " + doc.getFileName() + ": " + e.getMessage());
                }
            }
            
            // Procesamiento por lotes
            System.out.println("\n--- Procesamiento por Lotes ---");
            BatchProcessor batchProcessor = new BatchProcessor(colombiaFactory);
            var batchResults = batchProcessor.processBatch(documents);
            
            System.out.println("Resultados del procesamiento por lotes:");
            System.out.println("Total documentos: " + batchResults.size());
            long successCount = batchResults.stream()
                .filter(result -> "SUCCESS".equals(result.getStatus()))
                .count();
            System.out.println("Procesados exitosamente: " + successCount);
            System.out.println("Con errores: " + (batchResults.size() - successCount));
            
        } catch (Exception e) {
            System.err.println("Error en la aplicación: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Crea una lista de documentos de ejemplo para demostrar el sistema
     */
    private static List<Document> createSampleDocuments() {
        return Arrays.asList(
            new Document("factura_001.pdf", DocumentType.ELECTRONIC_INVOICE, Country.COLOMBIA, "Contenido de factura electrónica"),
            new Document("contrato_legal.docx", DocumentType.LEGAL_CONTRACT, Country.COLOMBIA, "Contenido de contrato legal"),
            new Document("reporte_financiero.xlsx", DocumentType.FINANCIAL_REPORT, Country.COLOMBIA, "Contenido de reporte financiero"),
            new Document("certificado_digital.pdf", DocumentType.DIGITAL_CERTIFICATE, Country.COLOMBIA, "Contenido de certificado digital"),
            new Document("declaracion_tributaria.csv", DocumentType.TAX_DECLARATION, Country.COLOMBIA, "Contenido de declaración tributaria"),
            new Document("documento_invalido.txt", DocumentType.ELECTRONIC_INVOICE, Country.COLOMBIA, "Contenido inválido para prueba de errores")
        );
    }
}
