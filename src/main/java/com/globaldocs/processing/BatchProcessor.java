package com.globaldocs.processing;

import com.globaldocs.model.Document;
import com.globaldocs.model.ProcessingResult;
import com.globaldocs.factorymethod.ProcessorCreator;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Sistema de procesamiento por lotes de documentos
 * Permite procesar múltiples documentos de manera eficiente y paralela
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class BatchProcessor {
    
    private final ProcessorCreator processorCreator;
    private final ExecutorService executorService;
    private final int maxConcurrentTasks;
    private final long timeoutSeconds;
    
    // Estadísticas del procesamiento
    private int totalProcessed;
    private int successfulProcessed;
    private int failedProcessed;
    private long totalProcessingTime;
    
    /**
     * Constructor con configuración por defecto
     * 
     * @param processorCreator Creator para crear procesadores específicos
     */
    public BatchProcessor(ProcessorCreator processorCreator) {
        this(processorCreator, Runtime.getRuntime().availableProcessors(), 300); // 5 minutos timeout
    }
    
    /**
     * Constructor con configuración personalizada
     * 
     * @param processorCreator Creator para crear procesadores específicos
     * @param maxConcurrentTasks Número máximo de tareas concurrentes
     * @param timeoutSeconds Timeout en segundos para cada documento
     */
    public BatchProcessor(ProcessorCreator processorCreator, int maxConcurrentTasks, long timeoutSeconds) {
        this.processorCreator = processorCreator;
        this.maxConcurrentTasks = maxConcurrentTasks;
        this.timeoutSeconds = timeoutSeconds;
        this.executorService = Executors.newFixedThreadPool(maxConcurrentTasks);
        
        // Inicializar estadísticas
        resetStatistics();
    }
    
    /**
     * Procesa un lote de documentos de manera secuencial
     * 
     * @param documents Lista de documentos a procesar
     * @return Lista de resultados del procesamiento
     */
    public List<ProcessingResult> processBatch(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        resetStatistics();
        long startTime = System.currentTimeMillis();
        
        List<ProcessingResult> results = new ArrayList<>();
        
        for (Document document : documents) {
            try {
                var processor = processorCreator.getProcessor(document.getType());
                var result = processor.processDocument(document);
                results.add(result);
                successfulProcessed++;
            } catch (Exception e) {
                ProcessingResult errorResult = new ProcessingResult(
                    generateDocumentId(document), 
                    document.getFileName(), 
                    "Error procesando documento: " + e.getMessage(), 
                    0);
                errorResult.addError(e.getMessage());
                results.add(errorResult);
                failedProcessed++;
            }
            totalProcessed++;
        }
        
        totalProcessingTime = System.currentTimeMillis() - startTime;
        return results;
    }
    
    /**
     * Procesa un lote de documentos de manera paralela
     * 
     * @param documents Lista de documentos a procesar
     * @return Lista de resultados del procesamiento
     */
    public List<ProcessingResult> processBatchParallel(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        resetStatistics();
        long startTime = System.currentTimeMillis();
        
        // Crear tareas asíncronas para cada documento
        List<CompletableFuture<ProcessingResult>> futures = documents.stream()
            .map(document -> CompletableFuture.supplyAsync(() -> {
                try {
                    var processor = processorCreator.getProcessor(document.getType());
                    return processor.processDocument(document);
                } catch (Exception e) {
                    ProcessingResult errorResult = new ProcessingResult(
                        generateDocumentId(document), 
                        document.getFileName(), 
                        "Error procesando documento: " + e.getMessage(), 
                        0);
                    errorResult.addError(e.getMessage());
                    return errorResult;
                }
            }, executorService)
            .orTimeout(timeoutSeconds, TimeUnit.SECONDS))
            .collect(Collectors.toList());
        
        // Esperar a que todas las tareas terminen
        List<ProcessingResult> results = futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
        
        // Actualizar estadísticas
        totalProcessed = results.size();
        successfulProcessed = (int) results.stream().filter(ProcessingResult::isSuccess).count();
        failedProcessed = totalProcessed - successfulProcessed;
        totalProcessingTime = System.currentTimeMillis() - startTime;
        
        return results;
    }
    
    /**
     * Procesa un lote de documentos con procesamiento híbrido
     * Combina procesamiento secuencial y paralelo según el tamaño del lote
     * 
     * @param documents Lista de documentos a procesar
     * @return Lista de resultados del procesamiento
     */
    public List<ProcessingResult> processBatchHybrid(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Decidir el método de procesamiento según el tamaño del lote
        if (documents.size() <= 10) {
            return processBatch(documents); // Procesamiento secuencial para lotes pequeños
        } else {
            return processBatchParallel(documents); // Procesamiento paralelo para lotes grandes
        }
    }
    
    /**
     * Procesa un lote de documentos con validación previa
     * 
     * @param documents Lista de documentos a procesar
     * @return Lista de resultados del procesamiento
     */
    public List<ProcessingResult> processBatchWithValidation(List<Document> documents) {
        if (documents == null || documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Filtrar documentos válidos
        List<Document> validDocuments = documents.stream()
            .filter(Document::isValid)
            .collect(Collectors.toList());
        
        if (validDocuments.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Procesar solo documentos válidos
        List<ProcessingResult> results = processBatchHybrid(validDocuments);
        
        // Agregar resultados para documentos inválidos
        List<Document> invalidDocuments = documents.stream()
            .filter(doc -> !doc.isValid())
            .collect(Collectors.toList());
        
        for (Document invalidDoc : invalidDocuments) {
            ProcessingResult errorResult = new ProcessingResult(
                generateDocumentId(invalidDoc), 
                invalidDoc.getFileName(), 
                "Documento inválido", 
                0);
            errorResult.addError("El documento no cumple con los requisitos básicos");
            results.add(errorResult);
        }
        
        return results;
    }
    
    /**
     * Genera un ID único para un documento
     */
    private String generateDocumentId(Document document) {
        return String.format("%s_%s_%d", 
            document.getType().getCode(),
            document.getCountry().getCode(),
            System.currentTimeMillis());
    }
    
    /**
     * Reinicia las estadísticas del procesamiento
     */
    private void resetStatistics() {
        totalProcessed = 0;
        successfulProcessed = 0;
        failedProcessed = 0;
        totalProcessingTime = 0;
    }
    
    /**
     * Obtiene las estadísticas del último procesamiento
     */
    public BatchProcessingStatistics getStatistics() {
        return new BatchProcessingStatistics(
            totalProcessed,
            successfulProcessed,
            failedProcessed,
            totalProcessingTime,
            maxConcurrentTasks,
            timeoutSeconds
        );
    }
    
    /**
     * Obtiene un resumen del procesamiento
     */
    public String getProcessingSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== Resumen del Procesamiento por Lotes ===\n");
        summary.append("Total documentos procesados: ").append(totalProcessed).append("\n");
        summary.append("Procesados exitosamente: ").append(successfulProcessed).append("\n");
        summary.append("Procesados con errores: ").append(failedProcessed).append("\n");
        summary.append("Tiempo total de procesamiento: ").append(formatTime(totalProcessingTime)).append("\n");
        
        if (totalProcessed > 0) {
            double successRate = (double) successfulProcessed / totalProcessed * 100;
            summary.append("Tasa de éxito: ").append(String.format("%.2f", successRate)).append("%\n");
        }
        
        summary.append("Configuración:\n");
        summary.append("- Tareas concurrentes máximas: ").append(maxConcurrentTasks).append("\n");
        summary.append("- Timeout por documento: ").append(timeoutSeconds).append(" segundos\n");
        summary.append("- Creator: ").append(processorCreator.getCreatorName()).append("\n");
        
        return summary.toString();
    }
    
    /**
     * Formatea el tiempo en milisegundos a un formato legible
     */
    private String formatTime(long milliseconds) {
        if (milliseconds < 1000) {
            return milliseconds + " ms";
        } else if (milliseconds < 60000) {
            return String.format("%.2f s", milliseconds / 1000.0);
        } else {
            long minutes = milliseconds / 60000;
            long seconds = (milliseconds % 60000) / 1000;
            return String.format("%d min %d s", minutes, seconds);
        }
    }
    
    /**
     * Cierra el procesador y libera recursos
     */
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Clase para encapsular las estadísticas del procesamiento por lotes
     */
    public static class BatchProcessingStatistics {
        private final int totalProcessed;
        private final int successfulProcessed;
        private final int failedProcessed;
        private final long totalProcessingTime;
        private final int maxConcurrentTasks;
        private final long timeoutSeconds;
        
        public BatchProcessingStatistics(int totalProcessed, int successfulProcessed, 
                                       int failedProcessed, long totalProcessingTime,
                                       int maxConcurrentTasks, long timeoutSeconds) {
            this.totalProcessed = totalProcessed;
            this.successfulProcessed = successfulProcessed;
            this.failedProcessed = failedProcessed;
            this.totalProcessingTime = totalProcessingTime;
            this.maxConcurrentTasks = maxConcurrentTasks;
            this.timeoutSeconds = timeoutSeconds;
        }
        
        // Getters
        public int getTotalProcessed() { return totalProcessed; }
        public int getSuccessfulProcessed() { return successfulProcessed; }
        public int getFailedProcessed() { return failedProcessed; }
        public long getTotalProcessingTime() { return totalProcessingTime; }
        public int getMaxConcurrentTasks() { return maxConcurrentTasks; }
        public long getTimeoutSeconds() { return timeoutSeconds; }
        
        public double getSuccessRate() {
            return totalProcessed > 0 ? (double) successfulProcessed / totalProcessed * 100 : 0;
        }
        
        public double getAverageProcessingTime() {
            return totalProcessed > 0 ? (double) totalProcessingTime / totalProcessed : 0;
        }
        
        @Override
        public String toString() {
            return String.format("BatchProcessingStatistics{total=%d, success=%d, failed=%d, " +
                               "time=%dms, successRate=%.2f%%, avgTime=%.2fms}",
                totalProcessed, successfulProcessed, failedProcessed, totalProcessingTime,
                getSuccessRate(), getAverageProcessingTime());
        }
    }
}
