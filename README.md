# Sistema GlobalDocs - Procesamiento de Documentos Empresariales

## Descripción

Sistema de procesamiento de documentos empresariales para GlobalDocs Solutions, implementado en Java utilizando el **Patrón Factory Method** y otros patrones de diseño. El sistema está diseñado para manejar más de 50,000 documentos diarios en múltiples países con regulaciones específicas.

## Características Principales

- ✅ **Patrón Factory Method** para la creación de procesadores específicos por tipo de documento
- ✅ **Abstract Factory** para manejo de componentes específicos por país
- ✅ **Patrón Adapter** para lectura de diferentes formatos de archivo
- ✅ **Validación por país** con regulaciones específicas (DIAN, SAT, AFIP, SII)
- ✅ **Procesamiento por lotes** con soporte para procesamiento paralelo
- ✅ **Manejo robusto de errores** con jerarquía de excepciones personalizadas

## Tipos de Documentos Soportados

1. **Facturas Electrónicas** (.pdf, .xml, .json)
2. **Contratos Legales** (.pdf, .doc, .docx)
3. **Reportes Financieros** (.pdf, .xlsx, .csv)
4. **Certificados Digitales** (.pdf, .p12, .cer)
5. **Declaraciones Tributarias** (.pdf, .csv, .xlsx)

## Países Soportados

- 🇨🇴 **Colombia** - Regulaciones DIAN
- 🇲🇽 **México** - Regulaciones SAT (en desarrollo)
- 🇦🇷 **Argentina** - Regulaciones AFIP (en desarrollo)
- 🇨🇱 **Chile** - Regulaciones SII (en desarrollo)

## Arquitectura del Sistema

### Patrones de Diseño Implementados

#### 1. Factory Method Pattern
- **Creator**: `ProcessorCreator` (clase abstracta)
- **ConcreteCreator**: `ColombiaProcessorCreator`
- **Product**: `DocumentProcessor` (clase abstracta)
- **ConcreteProduct**: `InvoiceProcessor`, `ContractProcessor`, etc.

#### 2. Abstract Factory Pattern
- **AbstractFactory**: `CountryFactory`
- **ConcreteFactory**: `ColombiaFactory`
- **AbstractProduct**: `DocumentValidator`
- **ConcreteProduct**: `ColombiaValidator`

#### 3. Adapter Pattern
- **Target**: `DocumentReader`
- **Adapter**: `PlainTextReader`, `GenericBinaryReader`
- **Adaptee**: Diferentes formatos de archivo

### Estructura del Proyecto

```
src/main/java/com/globaldocs/
├── MainApp.java                          # Aplicación principal
├── model/                                # Modelos de dominio
│   ├── Document.java                     # Entidad principal
│   ├── DocumentType.java                 # Enum de tipos de documento
│   ├── Country.java                      # Enum de países
│   └── ProcessingResult.java             # Resultado del procesamiento
├── adapter/                              # Patrón Adapter
│   ├── DocumentReader.java               # Interfaz del adaptador
│   ├── PlainTextReader.java              # Lector para archivos de texto
│   ├── GenericBinaryReader.java          # Lector para archivos binarios
│   └── DocumentReaderFactory.java        # Factory para lectores
├── exceptions/                           # Jerarquía de excepciones
│   ├── DocumentParseException.java       # Excepción base
│   ├── ValidationException.java          # Errores de validación
│   ├── ProcessingException.java          # Errores de procesamiento
│   └── UnsupportedFormatException.java   # Formatos no soportados
├── abstractfactory/                      # Patrón Abstract Factory
│   ├── CountryFactory.java               # Interfaz de factory por país
│   ├── CountryFactoryProvider.java       # Proveedor de factories
│   └── ColombiaFactory.java              # Factory para Colombia
├── validators/                           # Validadores por país
│   ├── DocumentValidator.java            # Interfaz de validador
│   └── ColombiaValidator.java            # Validador para Colombia
├── factorymethod/                        # Patrón Factory Method
│   ├── ProcessorCreator.java             # Creator abstracto
│   └── ColombiaProcessorCreator.java     # Creator para Colombia
├── processors/                           # Procesadores específicos
│   ├── DocumentProcessor.java            # Procesador base
│   ├── InvoiceProcessor.java             # Procesador de facturas
│   ├── ContractProcessor.java            # Procesador de contratos
│   ├── FinancialReportProcessor.java     # Procesador de reportes
│   ├── DigitalCertificateProcessor.java  # Procesador de certificados
│   └── TaxDeclarationProcessor.java      # Procesador de declaraciones
└── processing/                           # Procesamiento por lotes
    └── BatchProcessor.java               # Procesador de lotes
```

## Uso del Sistema

### Ejemplo Básico

```java
// Crear documentos de ejemplo
List<Document> documents = Arrays.asList(
    new Document("factura_001.pdf", DocumentType.ELECTRONIC_INVOICE, Country.COLOMBIA, "Contenido..."),
    new Document("contrato_legal.docx", DocumentType.LEGAL_CONTRACT, Country.COLOMBIA, "Contenido...")
);

// Crear factory para Colombia
ProcessorCreator colombiaFactory = new ColombiaProcessorCreator();

// Procesar documentos individualmente
for (Document doc : documents) {
    var processor = colombiaFactory.createProcessor(doc.getType());
    var result = processor.processDocument(doc);
    System.out.println("Resultado: " + result.getStatus());
}

// Procesamiento por lotes
BatchProcessor batchProcessor = new BatchProcessor(colombiaFactory);
var batchResults = batchProcessor.processBatch(documents);
```

### Procesamiento por Lotes

```java
// Procesamiento secuencial
List<ProcessingResult> results = batchProcessor.processBatch(documents);

// Procesamiento paralelo
List<ProcessingResult> results = batchProcessor.processBatchParallel(documents);

// Procesamiento híbrido (automático según tamaño)
List<ProcessingResult> results = batchProcessor.processBatchHybrid(documents);

// Con validación previa
List<ProcessingResult> results = batchProcessor.processBatchWithValidation(documents);
```

## Validaciones Implementadas

### Colombia (DIAN)
- ✅ Estructura XML de facturas electrónicas
- ✅ Validación de CUFE (Código Único de Facturación Electrónica)
- ✅ Validación de NIT (Número de Identificación Tributaria)
- ✅ Numeración consecutiva
- ✅ Firma digital
- ✅ Totales y cálculos
- ✅ Fechas y vencimientos

### Regulaciones Aplicadas
- **Resolución 000052 de 2019** - Facturación Electrónica
- **Decreto 2242 de 2015** - Documentos Electrónicos
- **Código Civil Colombiano** - Contratos Legales
- **NIIF para PYMES** - Reportes Financieros

## Configuración y Ejecución

### Requisitos
- Java 8 o superior
- Maven (opcional, para gestión de dependencias)

### Compilación
```bash
# Compilar el proyecto
javac -cp . src/main/java/com/globaldocs/**/*.java

# Ejecutar la aplicación
java -cp src/main/java com.globaldocs.MainApp
```

### Ejecución con Maven
```bash
# Compilar
mvn compile

# Ejecutar
mvn exec:java -Dexec.mainClass="com.globaldocs.MainApp"
```

## Estadísticas del Sistema

- **Volumen**: Más de 50,000 documentos diarios
- **Países**: 4 países (Colombia implementado, otros en desarrollo)
- **Tipos de Documento**: 5 tipos principales
- **Formatos Soportados**: 7 formatos de archivo
- **Procesamiento**: Secuencial y paralelo
- **Validación**: Por país con regulaciones específicas

## Extensibilidad

El sistema está diseñado para ser fácilmente extensible:

1. **Nuevos Países**: Implementar `CountryFactory` y `DocumentValidator`
2. **Nuevos Tipos de Documento**: Crear `DocumentProcessor` específico
3. **Nuevos Formatos**: Implementar `DocumentReader`
4. **Nuevas Validaciones**: Extender `DocumentValidator`

## Patrones de Diseño Utilizados

1. **Factory Method**: Creación de procesadores específicos
2. **Abstract Factory**: Componentes específicos por país
3. **Adapter**: Lectura de diferentes formatos
4. **Template Method**: Flujo de procesamiento estándar
5. **Strategy**: Diferentes estrategias de validación
6. **Observer**: Notificaciones de procesamiento (implícito)

## Contribución

Para contribuir al proyecto:

1. Fork el repositorio
2. Crear una rama para la nueva funcionalidad
3. Implementar siguiendo los patrones establecidos
4. Agregar tests unitarios
5. Crear un Pull Request

## Licencia

Este proyecto está desarrollado para GlobalDocs Solutions como parte del taller de patrones de software.

---

**Desarrollado por**: JUlian Pedroza  
**Versión**: 1.0  
**Fecha**: 2024  
**Taller**: Patrones de Software - Factory Method Pattern
