# Documentación Técnica - Sistema GlobalDocs

## Índice
1. [Arquitectura del Sistema](#arquitectura-del-sistema)
2. [Patrones de Diseño Implementados](#patrones-de-diseño-implementados)
3. [Flujo de Procesamiento](#flujo-de-procesamiento)
4. [API y Interfaces](#api-y-interfaces)
5. [Configuración y Extensibilidad](#configuración-y-extensibilidad)
6. [Casos de Uso](#casos-de-uso)
7. [Testing y Validación](#testing-y-validación)

## Arquitectura del Sistema

### Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                    GlobalDocs System                        │
├─────────────────────────────────────────────────────────────┤
│  MainApp (Entry Point)                                     │
├─────────────────────────────────────────────────────────────┤
│  Factory Method Pattern                                     │
│  ┌─────────────────┐    ┌─────────────────────────────────┐ │
│  │ ProcessorCreator│───▶│ ColombiaProcessorCreator       │ │
│  │ (Abstract)      │    │ (Concrete)                     │ │
│  └─────────────────┘    └─────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  Abstract Factory Pattern                                   │
│  ┌─────────────────┐    ┌─────────────────────────────────┐ │
│  │ CountryFactory  │───▶│ ColombiaFactory                │ │
│  │ (Abstract)      │    │ (Concrete)                     │ │
│  └─────────────────┘    └─────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  Adapter Pattern                                            │
│  ┌─────────────────┐    ┌─────────────────────────────────┐ │
│  │ DocumentReader  │───▶│ PlainTextReader                │ │
│  │ (Interface)     │    │ GenericBinaryReader             │ │
│  └─────────────────┘    └─────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│  Concrete Products                                          │
│  ┌─────────────────┐    ┌─────────────────────────────────┐ │
│  │ InvoiceProcessor│    │ ContractProcessor              │ │
│  │ FinancialReport │    │ DigitalCertificate             │ │
│  │ TaxDeclaration  │    │ ColombiaValidator              │ │
│  └─────────────────┘    └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### Componentes Principales

#### 1. Capa de Modelo
- **Document**: Entidad principal que representa un documento empresarial
- **DocumentType**: Enum que define los tipos de documentos soportados
- **Country**: Enum que representa los países donde opera el sistema
- **ProcessingResult**: Resultado del procesamiento con metadatos

#### 2. Capa de Adaptadores
- **DocumentReader**: Interfaz para lectura de diferentes formatos
- **PlainTextReader**: Implementación para archivos de texto (.txt, .md, .csv)
- **GenericBinaryReader**: Implementación para archivos binarios (.pdf, .doc, .xlsx)

#### 3. Capa de Validación
- **DocumentValidator**: Interfaz para validadores específicos por país
- **ColombiaValidator**: Implementación para validaciones DIAN

#### 4. Capa de Procesamiento
- **DocumentProcessor**: Clase abstracta base para procesadores
- **Procesadores Específicos**: Implementaciones para cada tipo de documento

#### 5. Capa de Factory
- **ProcessorCreator**: Creator abstracto del Factory Method
- **CountryFactory**: Abstract Factory para componentes por país

## Patrones de Diseño Implementados

### 1. Factory Method Pattern

**Propósito**: Crear procesadores específicos para cada tipo de documento sin acoplar el código cliente a las clases concretas.

**Estructura**:
```
Creator (Abstract)
├── createProcessor(DocumentType) : DocumentProcessor
├── getProcessor(DocumentType) : DocumentProcessor
└── configureProcessor(processor, type)

ConcreteCreator
├── ColombiaProcessorCreator
│   ├── createProcessor() : DocumentProcessor
│   ├── createInvoiceProcessor() : InvoiceProcessor
│   ├── createContractProcessor() : ContractProcessor
│   └── createFinancialReportProcessor() : FinancialReportProcessor
```

**Ventajas**:
- Extensibilidad: Fácil agregar nuevos tipos de procesadores
- Desacoplamiento: El cliente no conoce las clases concretas
- Flexibilidad: Diferentes creators para diferentes países

### 2. Abstract Factory Pattern

**Propósito**: Crear familias de objetos relacionados (validadores, factories) específicos por país.

**Estructura**:
```
AbstractFactory
├── CountryFactory
│   ├── createValidator() : DocumentValidator
│   ├── getCountry() : Country
│   └── getTaxAuthority() : String

ConcreteFactory
├── ColombiaFactory
│   ├── createValidator() : ColombiaValidator
│   ├── getCountry() : COLOMBIA
│   └── getTaxAuthority() : "DIAN"
```

**Ventajas**:
- Consistencia: Garantiza que todos los componentes sean compatibles
- Extensibilidad: Fácil agregar nuevos países
- Mantenibilidad: Cambios en un país no afectan otros

### 3. Adapter Pattern

**Propósito**: Permitir que diferentes formatos de archivo sean procesados de manera uniforme.

**Estructura**:
```
Target
├── DocumentReader
│   ├── readDocument(Document) : String
│   ├── canHandle(String) : boolean
│   └── getSupportedFormats() : String[]

Adapter
├── PlainTextReader
│   ├── readDocument() : String
│   ├── processCsvContent() : String
│   └── processMarkdownContent() : String
├── GenericBinaryReader
│   ├── readDocument() : String
│   ├── processPdfContent() : String
│   └── processWordContent() : String
```

**Ventajas**:
- Reutilización: Código existente puede trabajar con nuevas interfaces
- Flexibilidad: Fácil agregar nuevos formatos
- Separación: Lógica de lectura separada del procesamiento

## Flujo de Procesamiento

### 1. Flujo Principal

```mermaid
graph TD
    A[Documento Entrada] --> B[Validar Estructura]
    B --> C[Seleccionar Reader]
    C --> D[Leer Contenido]
    D --> E[Crear Processor]
    E --> F[Validar Documento]
    F --> G[Procesar Contenido]
    G --> H[Generar Metadatos]
    H --> I[Crear Resultado]
    I --> J[Retornar ProcessingResult]
```

### 2. Flujo de Factory Method

```mermaid
graph TD
    A[Cliente] --> B[ProcessorCreator.getProcessor]
    B --> C[Validar Tipo Documento]
    C --> D[createProcessor]
    D --> E[Crear Processor Específico]
    E --> F[configureProcessor]
    F --> G[Retornar Processor Configurado]
```

### 3. Flujo de Validación

```mermaid
graph TD
    A[Documento] --> B[CountryFactory.createValidator]
    B --> C[ColombiaValidator]
    C --> D[validateDocument]
    D --> E[validateStructure]
    E --> F[validateContent]
    F --> G[validateMetadata]
    G --> H[validateFormat]
    H --> I[Resultado Validación]
```

## API y Interfaces

### DocumentProcessor (Clase Abstracta)

```java
public abstract class DocumentProcessor {
    // Método template que define el flujo
    public final ProcessingResult processDocument(Document document);
    
    // Método abstracto que debe implementar cada procesador
    protected abstract String doProcess(Document document);
    
    // Métodos de configuración
    public void setCountry(String country);
    public void setTaxAuthority(String taxAuthority);
    public void setValidationLevel(String validationLevel);
    
    // Métodos abstractos
    public abstract String getProcessorType();
    public abstract String getProcessorName();
    public abstract String getVersion();
    public abstract String getDescription();
}
```

### ProcessorCreator (Clase Abstracta)

```java
public abstract class ProcessorCreator {
    // Método factory abstracto
    public abstract DocumentProcessor createProcessor(DocumentType documentType);
    
    // Método template
    public final DocumentProcessor getProcessor(DocumentType documentType);
    
    // Métodos de configuración
    protected void configureProcessor(DocumentProcessor processor, DocumentType documentType);
    
    // Métodos abstractos
    public abstract boolean supportsDocumentType(DocumentType documentType);
    public abstract DocumentType[] getSupportedDocumentTypes();
    public abstract String getCreatorName();
    public abstract String getVersion();
    public abstract String getCountry();
}
```

### CountryFactory (Interfaz)

```java
public interface CountryFactory {
    // Método factory
    DocumentValidator createValidator();
    
    // Información del país
    Country getCountry();
    String getTaxAuthority();
    String getCurrency();
    int getValidationComplexity();
    boolean requiresSpecialValidation();
    
    // Soporte de documentos
    boolean supportsDocumentType(String documentType);
    String[] getSupportedDocumentTypes();
}
```

## Configuración y Extensibilidad

### Agregar un Nuevo País

1. **Crear el enum en Country**:
```java
public enum Country {
    // ... países existentes
    PERU("Perú", "PE", "Sol Peruano", "SUNAT", 
         Arrays.asList("Factura Electrónica", "Boleta Electrónica"));
}
```

2. **Implementar CountryFactory**:
```java
public class PeruFactory implements CountryFactory {
    @Override
    public DocumentValidator createValidator() {
        return new PeruValidator();
    }
    
    @Override
    public Country getCountry() {
        return Country.PERU;
    }
    
    // ... implementar otros métodos
}
```

3. **Implementar DocumentValidator**:
```java
public class PeruValidator implements DocumentValidator {
    @Override
    public boolean validateDocument(Document document) {
        // Implementar validaciones específicas de SUNAT
    }
    
    // ... implementar otros métodos
}
```

4. **Registrar en CountryFactoryProvider**:
```java
static {
    // ... factories existentes
    PeruFactory peruFactory = new PeruFactory();
    FACTORY_REGISTRY.put(Country.PERU, peruFactory);
}
```

### Agregar un Nuevo Tipo de Documento

1. **Agregar al enum DocumentType**:
```java
public enum DocumentType {
    // ... tipos existentes
    PAYMENT_VOUCHER("Comprobante de Pago", "CP", new String[]{"pdf", "xml"});
}
```

2. **Crear el procesador específico**:
```java
public class PaymentVoucherProcessor extends DocumentProcessor {
    @Override
    protected String doProcess(Document document) {
        // Implementar lógica específica
    }
    
    // ... implementar métodos abstractos
}
```

3. **Actualizar el Creator**:
```java
public class ColombiaProcessorCreator extends ProcessorCreator {
    @Override
    public DocumentProcessor createProcessor(DocumentType documentType) {
        switch (documentType) {
            // ... casos existentes
            case PAYMENT_VOUCHER:
                return createPaymentVoucherProcessor();
        }
    }
    
    private DocumentProcessor createPaymentVoucherProcessor() {
        // Crear y configurar el procesador
    }
}
```

### Agregar un Nuevo Formato de Archivo

1. **Implementar DocumentReader**:
```java
public class JsonReader implements DocumentReader {
    @Override
    public String readDocument(Document document) {
        // Implementar lectura de JSON
    }
    
    @Override
    public boolean canHandle(String fileExtension) {
        return "json".equals(fileExtension.toLowerCase());
    }
    
    // ... implementar otros métodos
}
```

2. **Registrar en DocumentReaderFactory**:
```java
static {
    JsonReader jsonReader = new JsonReader();
    READER_REGISTRY.put("json", jsonReader);
}
```

## Casos de Uso

### Caso de Uso 1: Procesamiento de Factura Electrónica

**Actor**: Sistema de Facturación  
**Precondiciones**: Documento válido en formato PDF o XML  
**Flujo Principal**:
1. Sistema recibe factura electrónica
2. Se crea objeto Document con tipo ELECTRONIC_INVOICE
3. ColombiaProcessorCreator crea InvoiceProcessor
4. InvoiceProcessor valida estructura XML
5. Se valida CUFE, NIT y numeración
6. Se procesa contenido y genera metadatos
7. Se retorna ProcessingResult con estado SUCCESS

**Flujo Alternativo**:
- Si validación falla: ProcessingResult con estado FAILED y errores específicos

### Caso de Uso 2: Procesamiento por Lotes

**Actor**: Sistema de Procesamiento Masivo  
**Precondiciones**: Lista de documentos válidos  
**Flujo Principal**:
1. Sistema recibe lote de documentos
2. BatchProcessor determina estrategia (secuencial/paralelo)
3. Para cada documento se crea procesador específico
4. Se procesan documentos en paralelo (si es posible)
5. Se agregan resultados a lista
6. Se generan estadísticas del lote
7. Se retorna lista de ProcessingResult

### Caso de Uso 3: Validación por País

**Actor**: Sistema de Validación  
**Precondiciones**: Documento y país especificados  
**Flujo Principal**:
1. Sistema identifica país del documento
2. CountryFactoryProvider obtiene factory específica
3. Factory crea validador específico del país
4. Validador aplica regulaciones locales
5. Se retorna resultado de validación

## Testing y Validación

### Estrategia de Testing

#### 1. Unit Tests
- **DocumentProcessor**: Probar cada procesador específico
- **DocumentValidator**: Probar validaciones por país
- **DocumentReader**: Probar lectura de diferentes formatos
- **Factory Classes**: Probar creación de objetos

#### 2. Integration Tests
- **Flujo Completo**: Probar procesamiento end-to-end
- **Factory Method**: Probar creación y configuración
- **Batch Processing**: Probar procesamiento por lotes

#### 3. Performance Tests
- **Procesamiento Paralelo**: Medir rendimiento vs secuencial
- **Lotes Grandes**: Probar con 1000+ documentos
- **Memoria**: Verificar uso de memoria

### Ejemplo de Test Unitario

```java
@Test
public void testInvoiceProcessor() {
    // Arrange
    Document document = new Document("test.pdf", 
        DocumentType.ELECTRONIC_INVOICE, 
        Country.COLOMBIA, 
        "Contenido de factura con CUFE y NIT");
    
    InvoiceProcessor processor = new InvoiceProcessor();
    processor.setCountry("Colombia");
    processor.setTaxAuthority("DIAN");
    
    // Act
    ProcessingResult result = processor.processDocument(document);
    
    // Assert
    assertTrue(result.isSuccess());
    assertNotNull(result.getProcessedContent());
    assertTrue(result.getProcessedContent().contains("CUFE validado"));
}
```

### Validación de Regulaciones

#### Colombia (DIAN)
- ✅ Estructura XML válida
- ✅ CUFE de 64 caracteres hexadecimales
- ✅ NIT de 9-10 dígitos
- ✅ Numeración consecutiva
- ✅ Fechas válidas
- ✅ Totales correctos

#### Métricas de Calidad
- **Cobertura de Código**: > 90%
- **Tiempo de Respuesta**: < 2 segundos por documento
- **Disponibilidad**: 99.9%
- **Precisión de Validación**: > 99.5%

## Consideraciones de Rendimiento

### Optimizaciones Implementadas

1. **Procesamiento Paralelo**: Utiliza ExecutorService para lotes grandes
2. **Pool de Threads**: Configurable según recursos disponibles
3. **Timeout**: Evita bloqueos indefinidos
4. **Validación Temprana**: Filtra documentos inválidos antes del procesamiento

### Configuración de Rendimiento

```java
// Configuración para alto rendimiento
BatchProcessor batchProcessor = new BatchProcessor(
    processorCreator,
    Runtime.getRuntime().availableProcessors() * 2, // Más threads
    60 // Timeout más corto
);
```

### Monitoreo

- **Métricas**: Tiempo de procesamiento, tasa de éxito, uso de memoria
- **Logs**: Información detallada de errores y advertencias
- **Estadísticas**: Resúmenes de procesamiento por lote

---

**Documentación Técnica v1.0**  
**Sistema GlobalDocs - Procesamiento de Documentos Empresariales**  
**Desarrollado por GlobalDocs Solutions**
