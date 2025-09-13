package com.globaldocs;

import com.globaldocs.model.*;
import com.globaldocs.factorymethod.ProcessorCreator;
import com.globaldocs.factorymethod.ColombiaProcessorCreator;
import com.globaldocs.processing.BatchProcessor;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * Servidor web simple para conectar el backend Java con el frontend React
 * Sin dependencias externas - JSON manual
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class SimpleWebServer {
    
    private static final int PORT = 8080;
    private static final String CORS_HEADERS = 
        "Access-Control-Allow-Origin: *\n" +
        "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\n" +
        "Access-Control-Allow-Headers: Content-Type, Authorization\n";
    
    private ServerSocket serverSocket;
    private ProcessorCreator processorCreator;
    private BatchProcessor batchProcessor;
    
    public SimpleWebServer() {
        this.processorCreator = new ColombiaProcessorCreator();
        this.batchProcessor = new BatchProcessor(processorCreator);
    }
    
    public void start() throws IOException {
        serverSocket = new ServerSocket(PORT);
        System.out.println("=== Servidor GlobalDocs iniciado ===");
        System.out.println("Puerto: " + PORT);
        System.out.println("URL: http://localhost:" + PORT);
        System.out.println("API Endpoints:");
        System.out.println("  GET  /api/health - Estado del servidor");
        System.out.println("  GET  /api/countries - Países soportados");
        System.out.println("  GET  /api/document-types - Tipos de documentos");
        System.out.println("  POST /api/process-document - Procesar un documento");
        System.out.println("  POST /api/process-batch - Procesar lote de documentos");
        System.out.println("=====================================");
        
        // Usar thread pool para manejar múltiples conexiones
        var executor = Executors.newFixedThreadPool(10);
        
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                executor.submit(() -> handleRequest(clientSocket));
            } catch (IOException e) {
                System.err.println("Error aceptando conexión: " + e.getMessage());
            }
        }
    }
    
    private void handleRequest(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            
            // Leer request
            String requestLine = in.readLine();
            if (requestLine == null) return;
            
            String[] requestParts = requestLine.split(" ");
            String method = requestParts[0];
            String path = requestParts[1];
            
            // Leer headers
            Map<String, String> headers = new HashMap<>();
            String line;
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                String[] headerParts = line.split(": ", 2);
                if (headerParts.length == 2) {
                    headers.put(headerParts[0], headerParts[1]);
                }
            }
            
            // Leer body si existe
            StringBuilder body = new StringBuilder();
            if (headers.containsKey("Content-Length")) {
                int contentLength = Integer.parseInt(headers.get("Content-Length"));
                char[] buffer = new char[contentLength];
                in.read(buffer, 0, contentLength);
                body.append(buffer);
            }
            
            // Procesar request
            String response = processRequest(method, path, body.toString());
            
            // Enviar response
            out.print(response);
            out.flush();
            
        } catch (Exception e) {
            System.err.println("Error manejando request: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error cerrando socket: " + e.getMessage());
            }
        }
    }
    
    private String processRequest(String method, String path, String body) {
        try {
            // Manejar CORS preflight
            if ("OPTIONS".equals(method)) {
                return createResponse(200, "OK", "application/json", "{}");
            }
            
            switch (path) {
                case "/api/health":
                    return handleHealth();
                    
                case "/api/countries":
                    return handleGetCountries();
                    
                case "/api/document-types":
                    return handleGetDocumentTypes();
                    
                case "/api/process-document":
                    if ("POST".equals(method)) {
                        return handleProcessDocument(body);
                    }
                    break;
                    
                case "/api/process-batch":
                    if ("POST".equals(method)) {
                        return handleProcessBatch(body);
                    }
                    break;
                    
                default:
                    return createResponse(404, "Not Found", "application/json", 
                        "{\"error\": \"Endpoint not found\"}");
            }
            
            return createResponse(405, "Method Not Allowed", "application/json", 
                "{\"error\": \"Method not allowed\"}");
                
        } catch (Exception e) {
            System.err.println("Error procesando request: " + e.getMessage());
            e.printStackTrace();
            return createResponse(500, "Internal Server Error", "application/json", 
                "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    private String handleHealth() {
        String json = "{\n" +
            "  \"status\": \"OK\",\n" +
            "  \"message\": \"GlobalDocs Backend funcionando correctamente\",\n" +
            "  \"timestamp\": \"" + new Date().toString() + "\",\n" +
            "  \"version\": \"1.0.0\"\n" +
            "}";
        return createResponse(200, "OK", "application/json", json);
    }
    
    private String handleGetCountries() {
        String json = "[\n" +
            "  {\n" +
            "    \"code\": \"COLOMBIA\",\n" +
            "    \"name\": \"Colombia\",\n" +
            "    \"flag\": \"🇨🇴\",\n" +
            "    \"authority\": \"DIAN\"\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"MEXICO\",\n" +
            "    \"name\": \"México\",\n" +
            "    \"flag\": \"🇲🇽\",\n" +
            "    \"authority\": \"SAT\"\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"ARGENTINA\",\n" +
            "    \"name\": \"Argentina\",\n" +
            "    \"flag\": \"🇦🇷\",\n" +
            "    \"authority\": \"AFIP\"\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"CHILE\",\n" +
            "    \"name\": \"Chile\",\n" +
            "    \"flag\": \"🇨🇱\",\n" +
            "    \"authority\": \"SII\"\n" +
            "  }\n" +
            "]";
        return createResponse(200, "OK", "application/json", json);
    }
    
    private String handleGetDocumentTypes() {
        String json = "[\n" +
            "  {\n" +
            "    \"code\": \"ELECTRONIC_INVOICE\",\n" +
            "    \"name\": \"Factura Electrónica\",\n" +
            "    \"icon\": \"📄\",\n" +
            "    \"formats\": [\"pdf\", \"xml\", \"json\"]\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"LEGAL_CONTRACT\",\n" +
            "    \"name\": \"Contrato Legal\",\n" +
            "    \"icon\": \"📋\",\n" +
            "    \"formats\": [\"pdf\", \"doc\", \"docx\"]\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"FINANCIAL_REPORT\",\n" +
            "    \"name\": \"Reporte Financiero\",\n" +
            "    \"icon\": \"📊\",\n" +
            "    \"formats\": [\"pdf\", \"xlsx\", \"csv\"]\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"DIGITAL_CERTIFICATE\",\n" +
            "    \"name\": \"Certificado Digital\",\n" +
            "    \"icon\": \"🔐\",\n" +
            "    \"formats\": [\"pdf\", \"p12\", \"cer\"]\n" +
            "  },\n" +
            "  {\n" +
            "    \"code\": \"TAX_DECLARATION\",\n" +
            "    \"name\": \"Declaración Tributaria\",\n" +
            "    \"icon\": \"📑\",\n" +
            "    \"formats\": [\"pdf\", \"csv\", \"xlsx\"]\n" +
            "  }\n" +
            "]";
        return createResponse(200, "OK", "application/json", json);
    }
    
    private String handleProcessDocument(String body) {
        try {
            // Parsear JSON simple
            String fileName = extractJsonValue(body, "fileName");
            String typeStr = extractJsonValue(body, "type");
            String countryStr = extractJsonValue(body, "country");
            String content = extractJsonValue(body, "content");
            
            // Convertir strings a enums
            DocumentType type = DocumentType.valueOf(typeStr);
            Country country = Country.valueOf(countryStr);
            
            // Crear documento
            Document document = new Document(fileName, type, country, content);
            
            // Procesar documento
            var processor = processorCreator.getProcessor(document.getType());
            var result = processor.processDocument(document);
            
            // Crear respuesta JSON
            String json = "{\n" +
                "  \"id\": \"" + result.getDocumentId() + "\",\n" +
                "  \"fileName\": \"" + result.getFileName() + "\",\n" +
                "  \"status\": \"" + result.getStatus().toString() + "\",\n" +
                "  \"message\": \"" + escapeJson(result.getMessage()) + "\",\n" +
                "  \"processingTime\": " + result.getProcessingTimeMs() + ",\n" +
                "  \"errors\": " + listToJson(result.getErrors()) + ",\n" +
                "  \"warnings\": " + listToJson(result.getWarnings()) + ",\n" +
                "  \"processedContent\": \"" + escapeJson(result.getProcessedContent()) + "\",\n" +
                "  \"metadata\": \"" + escapeJson(result.getMetadata()) + "\"\n" +
                "}";
            
            return createResponse(200, "OK", "application/json", json);
            
        } catch (Exception e) {
            System.err.println("Error procesando documento: " + e.getMessage());
            e.printStackTrace();
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
        }
    }
    
    private String handleProcessBatch(String body) {
        try {
            // Parsear JSON simple para lote
            // Por simplicidad, procesaremos un documento a la vez
            String fileName = extractJsonValue(body, "fileName");
            String typeStr = extractJsonValue(body, "type");
            String countryStr = extractJsonValue(body, "country");
            String content = extractJsonValue(body, "content");
            
            DocumentType type = DocumentType.valueOf(typeStr);
            Country country = Country.valueOf(countryStr);
            
            Document document = new Document(fileName, type, country, content);
            List<Document> documents = Arrays.asList(document);
            
            // Procesar lote
            var results = batchProcessor.processBatch(documents);
            
            // Crear respuesta JSON
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"results\": [\n");
            
            for (int i = 0; i < results.size(); i++) {
                var result = results.get(i);
                json.append("    {\n");
                json.append("      \"id\": \"").append(result.getDocumentId()).append("\",\n");
                json.append("      \"fileName\": \"").append(result.getFileName()).append("\",\n");
                json.append("      \"status\": \"").append(result.getStatus().toString()).append("\",\n");
                json.append("      \"message\": \"").append(escapeJson(result.getMessage())).append("\",\n");
                json.append("      \"processingTime\": ").append(result.getProcessingTimeMs()).append(",\n");
                json.append("      \"errors\": ").append(listToJson(result.getErrors())).append(",\n");
                json.append("      \"warnings\": ").append(listToJson(result.getWarnings())).append("\n");
                json.append("    }");
                if (i < results.size() - 1) json.append(",");
                json.append("\n");
            }
            
            json.append("  ],\n");
            json.append("  \"totalProcessed\": ").append(results.size()).append(",\n");
            json.append("  \"successful\": ").append(results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum()).append(",\n");
            json.append("  \"failed\": ").append(results.stream().mapToLong(r -> r.isFailed() ? 1 : 0).sum()).append("\n");
            json.append("}");
            
            return createResponse(200, "OK", "application/json", json.toString());
            
        } catch (Exception e) {
            System.err.println("Error procesando lote: " + e.getMessage());
            e.printStackTrace();
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
        }
    }
    
    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return "";
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
    
    private String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        StringBuilder json = new StringBuilder();
        json.append("[");
        for (int i = 0; i < list.size(); i++) {
            json.append("\"").append(escapeJson(list.get(i))).append("\"");
            if (i < list.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }
    
    private String createResponse(int statusCode, String statusMessage, String contentType, String body) {
        StringBuilder response = new StringBuilder();
        response.append("HTTP/1.1 ").append(statusCode).append(" ").append(statusMessage).append("\n");
        response.append("Content-Type: ").append(contentType).append("\n");
        response.append("Content-Length: ").append(body.length()).append("\n");
        response.append(CORS_HEADERS);
        response.append("\n");
        response.append(body);
        return response.toString();
    }
    
    public void stop() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
            System.out.println("Servidor detenido");
        }
    }
    
    public static void main(String[] args) {
        SimpleWebServer server = new SimpleWebServer();
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Error iniciando servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
