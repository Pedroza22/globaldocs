# 🚀 GlobalDocs - Sistema Completo

Sistema de procesamiento de documentos empresariales con **Backend Java** y **Frontend React**, implementando el **Patrón Factory Method** y otros patrones de diseño.

## 📋 Contenido del Proyecto

### 🎯 Backend Java
- ✅ **25 clases Java** con patrones de diseño
- ✅ **Factory Method Pattern** implementado
- ✅ **Abstract Factory** para países
- ✅ **Adapter Pattern** para formatos
- ✅ **Procesamiento por lotes** con validaciones

### 🎨 Frontend React + Vite
- ✅ **Interfaz moderna** y responsiva
- ✅ **Simulación en tiempo real** del Factory Method
- ✅ **Procesamiento visual** por lotes
- ✅ **Validaciones interactivas** por país
- ✅ **Estadísticas en vivo**

## 🚀 Ejecución Rápida

### Opción 1: Sistema Completo (Recomendado)
```bash
# Windows
run_full_system.bat

# Linux/Mac
./run_full_system.sh
```

### Opción 2: Solo Backend Java
```bash
# Compilar y ejecutar
javac -cp . -d . src\main\java\com\globaldocs\*.java src\main\java\com\globaldocs\model\*.java src\main\java\com\globaldocs\adapter\*.java src\main\java\com\globaldocs\exceptions\*.java src\main\java\com\globaldocs\abstractfactory\*.java src\main\java\com\globaldocs\validators\*.java src\main\java\com\globaldocs\factorymethod\*.java src\main\java\com\globaldocs\processors\*.java src\main\java\com\globaldocs\processing\*.java

java -cp . com.globaldocs.MainApp
```

### Opción 3: Solo Frontend React
```bash
cd frontend
npm install
npm run dev
```

## 🎯 Funcionalidades del Frontend

### 📝 Gestión de Documentos
- **Agregar documentos** personalizados
- **Seleccionar país** (Colombia, México, Argentina, Chile)
- **Elegir tipo** (Facturas, Contratos, Reportes, etc.)
- **Cargar datos de prueba** predefinidos

### ⚡ Procesamiento Visual
- **Procesamiento por lotes** simulado
- **Validaciones en tiempo real** por país
- **Estados visuales** (Pendiente, Exitoso, Error)
- **Estadísticas dinámicas**

### 📊 Resultados Detallados
- **Tiempo de procesamiento** por documento
- **Errores y advertencias** específicas
- **Metadatos del procesador** utilizado
- **Resumen del lote** completo

## 🏗️ Arquitectura del Sistema

### Backend Java
```
src/main/java/com/globaldocs/
├── MainApp.java                    # Aplicación principal
├── model/                          # Modelos de dominio
├── adapter/                        # Patrón Adapter
├── exceptions/                     # Jerarquía de excepciones
├── abstractfactory/                # Abstract Factory
├── validators/                     # Validadores por país
├── factorymethod/                  # Factory Method Pattern
├── processors/                     # Procesadores específicos
└── processing/                     # Procesamiento por lotes
```

### Frontend React
```
frontend/src/
├── App.jsx                         # Componente principal
├── App.css                         # Estilos personalizados
├── main.jsx                        # Punto de entrada
└── index.css                       # Estilos globales
```

## 🎨 Características del Frontend

### 🎯 Interfaz Moderna
- **Diseño glassmorphism** con gradientes
- **Animaciones suaves** y transiciones
- **Iconos Lucide React** para consistencia
- **Responsive design** para móviles

### ⚡ Simulación Realista
- **Factory Method Pattern** simulado
- **Validaciones específicas** por país (DIAN, SAT, AFIP, SII)
- **Procesamiento asíncrono** con delays realistas
- **Manejo de errores** y advertencias

### 📊 Visualización de Datos
- **Estados en tiempo real** con iconos
- **Métricas de rendimiento** dinámicas
- **Colores semánticos** (Verde=Éxito, Rojo=Error, Amarillo=Pendiente)
- **Detalles expandibles** por documento

## 🔧 Configuración y Personalización

### Países Soportados
```javascript
const countries = [
  { code: 'COLOMBIA', name: 'Colombia', flag: '🇨🇴', authority: 'DIAN' },
  { code: 'MEXICO', name: 'México', flag: '🇲🇽', authority: 'SAT' },
  { code: 'ARGENTINA', name: 'Argentina', flag: '🇦🇷', authority: 'AFIP' },
  { code: 'CHILE', name: 'Chile', flag: '🇨🇱', authority: 'SII' }
]
```

### Tipos de Documentos
```javascript
const documentTypes = [
  { code: 'ELECTRONIC_INVOICE', name: 'Factura Electrónica', icon: '📄' },
  { code: 'LEGAL_CONTRACT', name: 'Contrato Legal', icon: '📋' },
  { code: 'FINANCIAL_REPORT', name: 'Reporte Financiero', icon: '📊' },
  { code: 'DIGITAL_CERTIFICATE', name: 'Certificado Digital', icon: '🔐' },
  { code: 'TAX_DECLARATION', name: 'Declaración Tributaria', icon: '📑' }
]
```

### Validaciones Simuladas
```javascript
const simulateValidation = (doc) => {
  const validContent = {
    'ELECTRONIC_INVOICE': doc.content.includes('CUFE') && doc.content.includes('NIT'),
    'LEGAL_CONTRACT': doc.content.includes('contrato') && doc.content.includes('parte'),
    'FINANCIAL_REPORT': doc.content.includes('balance') || doc.content.includes('estado'),
    // ... más validaciones
  }
  return validContent[doc.type] || Math.random() > 0.3
}
```

## 📱 Uso de la Aplicación

### 1. Iniciar el Sistema
```bash
# Ejecutar script completo
run_full_system.bat  # Windows
./run_full_system.sh # Linux/Mac
```

### 2. Acceder al Frontend
- Abrir navegador en `http://localhost:3000`
- Ver la interfaz de GlobalDocs

### 3. Agregar Documentos
- Clic en "Agregar Documento"
- Completar formulario:
  - Nombre del archivo
  - País (Colombia, México, etc.)
  - Tipo de documento
  - Contenido del documento

### 4. Procesar Lote
- Clic en "Procesar Lote"
- Observar procesamiento en tiempo real
- Ver resultados y estadísticas

### 5. Analizar Resultados
- Estados: ✅ Exitoso, ❌ Error, ⏳ Pendiente
- Tiempo de procesamiento
- Errores y advertencias
- Metadatos del procesador

## 🎯 Ejemplos de Uso

### Factura Electrónica (Colombia)
```
Nombre: factura_001.pdf
País: Colombia (DIAN)
Tipo: Factura Electrónica
Contenido: Factura electrónica con CUFE: ABC123DEF456 y NIT: 1234567890
```

### Contrato Legal
```
Nombre: contrato_servicios.docx
País: Colombia
Tipo: Contrato Legal
Contenido: Contrato de servicios entre las partes: Empresa A y Empresa B
```

### Reporte Financiero
```
Nombre: balance_2024.xlsx
País: Colombia
Tipo: Reporte Financiero
Contenido: Balance general y estado de resultados del período 2024
```

## 🔍 Validaciones Implementadas

### Colombia (DIAN)
- ✅ CUFE (Código Único de Facturación Electrónica)
- ✅ NIT (Número de Identificación Tributaria)
- ✅ Numeración consecutiva
- ✅ Estructura XML válida

### México (SAT)
- 🔄 CFDI (Comprobante Fiscal Digital)
- 🔄 RFC (Registro Federal de Contribuyentes)
- 🔄 Sello digital

### Argentina (AFIP)
- 🔄 CUIT/CUIL
- 🔄 Código de autorización
- 🔄 Fecha de vencimiento

### Chile (SII)
- 🔄 RUT
- 🔄 Folio
- 🔄 Timbre electrónico

## 📊 Métricas y Estadísticas

### Datos Recopilados
- **Tiempo de procesamiento** por documento
- **Tasa de éxito** por tipo de documento
- **Errores más comunes** por país
- **Rendimiento del sistema** general

### Visualizaciones
- **Contadores en tiempo real** de documentos
- **Porcentajes de éxito** dinámicos
- **Tiempo promedio** de procesamiento
- **Distribución de errores** por tipo

## 🚀 Despliegue

### Desarrollo
```bash
# Backend
java -cp . com.globaldocs.MainApp

# Frontend
cd frontend && npm run dev
```

### Producción
```bash
# Backend
javac -cp . -d . src/main/java/com/globaldocs/**/*.java
java -cp . com.globaldocs.MainApp

# Frontend
cd frontend
npm run build
npm run preview
```

## 🧪 Testing

### Backend Java
- **Compilación exitosa** ✅
- **Ejecución sin errores** ✅
- **Procesamiento de documentos** ✅
- **Manejo de excepciones** ✅

### Frontend React
- **Renderizado correcto** ✅
- **Interactividad funcional** ✅
- **Validaciones simuladas** ✅
- **Responsive design** ✅

## 📝 Documentación Adicional

- **README.md**: Documentación principal del backend
- **DOCUMENTACION_TECNICA.md**: Documentación técnica detallada
- **frontend/README.md**: Documentación del frontend
- **pom.xml**: Configuración Maven

## 🎓 Patrones de Diseño Implementados

1. **Factory Method**: Creación de procesadores específicos
2. **Abstract Factory**: Componentes específicos por país
3. **Adapter**: Lectura de diferentes formatos
4. **Template Method**: Flujo de procesamiento estándar
5. **Strategy**: Diferentes estrategias de validación

## 🔗 Tecnologías Utilizadas

### Backend
- **Java 21**: Lenguaje de programación
- **Patrones de Diseño**: Factory Method, Abstract Factory, Adapter
- **Maven**: Gestión de dependencias (opcional)

### Frontend
- **React 18**: Framework de UI
- **Vite**: Build tool y dev server
- **Lucide React**: Iconos
- **CSS3**: Estilos modernos con gradientes

## 👨‍💻 Desarrollado por

**Julian Pedroza**  
Taller de Patrones de Software - Factory Method Pattern  
GlobalDocs Solutions

---

## 🎯 Próximos Pasos

1. **Integración Real**: Conectar frontend con backend Java
2. **API REST**: Implementar endpoints HTTP
3. **Base de Datos**: Persistencia de documentos
4. **Autenticación**: Sistema de usuarios
5. **Despliegue**: Docker y cloud deployment

¡El sistema está listo para usar! 🚀
