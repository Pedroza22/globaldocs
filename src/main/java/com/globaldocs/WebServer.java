package com.globaldocs;

import com.globaldocs.model.*;
import com.globaldocs.factorymethod.ProcessorCreator;
import com.globaldocs.factorymethod.ColombiaProcessorCreator;
import com.globaldocs.processing.BatchProcessor;
// JSON simple sin dependencias externas

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * Servidor web simple para conectar el backend Java con el frontend React
 * Implementa un servidor HTTP básico para API REST
 * 
 * @author GlobalDocs Solutions
 * @version 1.0
 */
public class WebServer {
    
    private static final int PORT = 8080;
    private static final String CORS_HEADERS = 
        "Access-Control-Allow-Origin: *\n" +
        "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\n" +
        "Access-Control-Allow-Headers: Content-Type, Authorization\n";
    
    private ServerSocket serverSocket;
    // Sin ObjectMapper - usaremos JSON simple
    private ProcessorCreator processorCreator;
    private BatchProcessor batchProcessor;
    
    public WebServer() {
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
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "GlobalDocs Backend funcionando correctamente");
        response.put("timestamp", new Date().toString());
        response.put("version", "1.0.0");
        
        try {
            String json = objectMapper.writeValueAsString(response);
            return createResponse(200, "OK", "application/json", json);
        } catch (Exception e) {
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"Error serializando respuesta\"}");
        }
    }
    
    private String handleGetCountries() {
        List<Map<String, Object>> countries = Arrays.asList(
            createCountryMap("COLOMBIA", "Colombia", "🇨🇴", "DIAN"),
            createCountryMap("MEXICO", "México", "🇲🇽", "SAT"),
            createCountryMap("ARGENTINA", "Argentina", "🇦🇷", "AFIP"),
            createCountryMap("CHILE", "Chile", "🇨🇱", "SII")
        );
        
        try {
            String json = objectMapper.writeValueAsString(countries);
            return createResponse(200, "OK", "application/json", json);
        } catch (Exception e) {
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"Error serializando países\"}");
        }
    }
    
    private String handleGetDocumentTypes() {
        List<Map<String, Object>> documentTypes = Arrays.asList(
            createDocumentTypeMap("ELECTRONIC_INVOICE", "Factura Electrónica", "📄", 
                new String[]{"pdf", "xml", "json"}),
            createDocumentTypeMap("LEGAL_CONTRACT", "Contrato Legal", "📋", 
                new String[]{"pdf", "doc", "docx"}),
            createDocumentTypeMap("FINANCIAL_REPORT", "Reporte Financiero", "📊", 
                new String[]{"pdf", "xlsx", "csv"}),
            createDocumentTypeMap("DIGITAL_CERTIFICATE", "Certificado Digital", "🔐", 
                new String[]{"pdf", "p12", "cer"}),
            createDocumentTypeMap("TAX_DECLARATION", "Declaración Tributaria", "📑", 
                new String[]{"pdf", "csv", "xlsx"})
        );
        
        try {
            String json = objectMapper.writeValueAsString(documentTypes);
            return createResponse(200, "OK", "application/json", json);
        } catch (Exception e) {
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"Error serializando tipos de documento\"}");
        }
    }
    
    private String handleProcessDocument(String body) {
        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            
            String fileName = jsonNode.get("fileName").asText();
            String typeStr = jsonNode.get("type").asText();
            String countryStr = jsonNode.get("country").asText();
            String content = jsonNode.get("content").asText();
            
            // Convertir strings a enums
            DocumentType type = DocumentType.valueOf(typeStr);
            Country country = Country.valueOf(countryStr);
            
            // Crear documento
            Document document = new Document(fileName, type, country, content);
            
            // Procesar documento
            var processor = processorCreator.getProcessor(document.getType());
            var result = processor.processDocument(document);
            
            // Convertir resultado a JSON
            Map<String, Object> response = new HashMap<>();
            response.put("id", result.getDocumentId());
            response.put("fileName", result.getFileName());
            response.put("status", result.getStatus().toString());
            response.put("message", result.getMessage());
            response.put("processingTime", result.getProcessingTimeMs());
            response.put("errors", result.getErrors());
            response.put("warnings", result.getWarnings());
            response.put("processedContent", result.getProcessedContent());
            response.put("metadata", result.getMetadata());
            
            String json = objectMapper.writeValueAsString(response);
            return createResponse(200, "OK", "application/json", json);
            
        } catch (Exception e) {
            System.err.println("Error procesando documento: " + e.getMessage());
            e.printStackTrace();
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    private String handleProcessBatch(String body) {
        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            JsonNode documentsNode = jsonNode.get("documents");
            
            List<Document> documents = new ArrayList<>();
            for (JsonNode docNode : documentsNode) {
                String fileName = docNode.get("fileName").asText();
                String typeStr = docNode.get("type").asText();
                String countryStr = docNode.get("country").asText();
                String content = docNode.get("content").asText();
                
                DocumentType type = DocumentType.valueOf(typeStr);
                Country country = Country.valueOf(countryStr);
                
                Document document = new Document(fileName, type, country, content);
                documents.add(document);
            }
            
            // Procesar lote
            var results = batchProcessor.processBatch(documents);
            
            // Convertir resultados a JSON
            List<Map<String, Object>> responseList = new ArrayList<>();
            for (var result : results) {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("id", result.getDocumentId());
                resultMap.put("fileName", result.getFileName());
                resultMap.put("status", result.getStatus().toString());
                resultMap.put("message", result.getMessage());
                resultMap.put("processingTime", result.getProcessingTimeMs());
                resultMap.put("errors", result.getErrors());
                resultMap.put("warnings", result.getWarnings());
                resultMap.put("processedContent", result.getProcessedContent());
                resultMap.put("metadata", result.getMetadata());
                responseList.add(resultMap);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("results", responseList);
            response.put("totalProcessed", results.size());
            response.put("successful", results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum());
            response.put("failed", results.stream().mapToLong(r -> r.isFailed() ? 1 : 0).sum());
            
            String json = objectMapper.writeValueAsString(response);
            return createResponse(200, "OK", "application/json", json);
            
        } catch (Exception e) {
            System.err.println("Error procesando lote: " + e.getMessage());
            e.printStackTrace();
            return createResponse(500, "Error", "application/json", 
                "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
    
    private Map<String, Object> createCountryMap(String code, String name, String flag, String authority) {
        Map<String, Object> country = new HashMap<>();
        country.put("code", code);
        country.put("name", name);
        country.put("flag", flag);
        country.put("authority", authority);
        return country;
    }
    
    private Map<String, Object> createDocumentTypeMap(String code, String name, String icon, String[] formats) {
        Map<String, Object> docType = new HashMap<>();
        docType.put("code", code);
        docType.put("name", name);
        docType.put("icon", icon);
        docType.put("formats", formats);
        return docType;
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
        WebServer server = new WebServer();
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Error iniciando servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
