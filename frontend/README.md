# GlobalDocs Frontend - React + Vite

Interfaz web interactiva para el sistema GlobalDocs de procesamiento de documentos empresariales.

## 🚀 Características

- ✅ **Interfaz React moderna** con Vite
- ✅ **Simulación del Factory Method Pattern** en tiempo real
- ✅ **Procesamiento por lotes** visual
- ✅ **Validaciones interactivas** por país y tipo de documento
- ✅ **Estadísticas en tiempo real**
- ✅ **Diseño responsivo** y moderno
- ✅ **Animaciones suaves** y feedback visual

## 📋 Funcionalidades

### Gestión de Documentos
- Agregar documentos personalizados
- Seleccionar país y tipo de documento
- Cargar datos de prueba predefinidos
- Visualizar documentos en cola

### Procesamiento
- Procesamiento por lotes simulado
- Validaciones específicas por país (DIAN, SAT, AFIP, SII)
- Resultados en tiempo real con estadísticas
- Manejo de errores y advertencias

### Visualización
- Estados de procesamiento (Pendiente, Exitoso, Error)
- Métricas de rendimiento
- Detalles de validación
- Historial de procesamiento

## 🛠️ Instalación y Ejecución

### Prerrequisitos
- Node.js 16+ 
- npm o yarn

### Instalación
```bash
# Navegar al directorio frontend
cd frontend

# Instalar dependencias
npm install

# Ejecutar en modo desarrollo
npm run dev
```

### Scripts Disponibles
```bash
npm run dev      # Servidor de desarrollo (puerto 3000)
npm run build    # Construir para producción
npm run preview  # Vista previa de la build
npm run lint     # Linter de código
```

## 🎯 Uso de la Aplicación

### 1. Agregar Documentos
- Haz clic en "Agregar Documento"
- Completa el formulario:
  - Nombre del archivo
  - País (Colombia, México, Argentina, Chile)
  - Tipo de documento
  - Contenido del documento

### 2. Cargar Datos de Prueba
- Haz clic en "Cargar Datos de Prueba" para usar documentos de ejemplo
- Incluye facturas, contratos y reportes financieros

### 3. Procesar Lote
- Haz clic en "Procesar Lote" para simular el procesamiento
- Observa los resultados en tiempo real
- Revisa las estadísticas y detalles de validación

### 4. Ver Resultados
- Estados: ✅ Exitoso, ❌ Error, ⏳ Pendiente
- Tiempo de procesamiento
- Errores y advertencias específicas
- Metadatos del procesador

## 🏗️ Arquitectura del Frontend

### Componentes Principales
- **App.jsx**: Componente principal con estado global
- **Formularios**: Agregar documentos con validación
- **Lista de Documentos**: Visualización de cola de procesamiento
- **Resultados**: Detalles de procesamiento y estadísticas

### Simulación del Backend
- **Factory Method Pattern**: Simulación de creación de procesadores
- **Validaciones por País**: Reglas específicas (DIAN, SAT, etc.)
- **Procesamiento Asíncrono**: Simulación de delays realistas
- **Manejo de Errores**: Estados de error y advertencias

### Estados de la Aplicación
```javascript
const [documents, setDocuments] = useState([])           // Cola de documentos
const [processingResults, setProcessingResults] = useState([]) // Resultados
const [isProcessing, setIsProcessing] = useState(false)  // Estado de procesamiento
```

## 🎨 Diseño y UX

### Paleta de Colores
- **Primario**: Azul (#667eea) a Púrpura (#764ba2)
- **Éxito**: Verde (#00b894)
- **Error**: Rojo (#e17055)
- **Advertencia**: Amarillo (#fdcb6e)

### Componentes Visuales
- **Cards**: Contenedores con glassmorphism
- **Botones**: Gradientes con hover effects
- **Iconos**: Lucide React para consistencia
- **Animaciones**: Transiciones suaves y feedback visual

### Responsive Design
- **Mobile First**: Diseño optimizado para móviles
- **Grid System**: Layouts adaptativos
- **Breakpoints**: 768px, 1024px, 1200px

## 🔧 Configuración

### Variables de Entorno
```bash
# .env.local
VITE_API_URL=http://localhost:8080  # URL del backend (futuro)
VITE_APP_TITLE=GlobalDocs
```

### Personalización
- **Países**: Modificar array `countries` en App.jsx
- **Tipos de Documento**: Actualizar `documentTypes`
- **Validaciones**: Ajustar función `simulateValidation`
- **Estilos**: Modificar App.css y index.css

## 🚀 Despliegue

### Build de Producción
```bash
npm run build
```

### Servidor Estático
```bash
npm run preview
```

### Despliegue en Netlify/Vercel
```bash
# Los archivos en dist/ están listos para despliegue
```

## 🔗 Integración con Backend

### API Endpoints (Futuro)
```javascript
// Ejemplo de integración con backend Java
const processDocuments = async (documents) => {
  const response = await fetch('/api/process-batch', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(documents)
  })
  return response.json()
}
```

### WebSocket (Futuro)
```javascript
// Para actualizaciones en tiempo real
const ws = new WebSocket('ws://localhost:8080/processing')
ws.onmessage = (event) => {
  const result = JSON.parse(event.data)
  updateProcessingResult(result)
}
```

## 📊 Métricas y Analytics

### Datos Recopilados
- Tiempo de procesamiento por documento
- Tasa de éxito por tipo de documento
- Errores más comunes por país
- Rendimiento del sistema

### Visualizaciones
- Gráficos de estadísticas
- Histogramas de tiempo de procesamiento
- Mapas de calor de errores
- Tendencias de rendimiento

## 🧪 Testing

### Tests Unitarios
```bash
npm run test
```

### Tests de Integración
```bash
npm run test:integration
```

### Tests E2E
```bash
npm run test:e2e
```

## 📝 Contribución

1. Fork el repositorio
2. Crear rama feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit cambios (`git commit -am 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Crear Pull Request

## 📄 Licencia

Este proyecto es parte del taller de patrones de software de GlobalDocs Solutions.

---

**Desarrollado por**: Julian Pedroza  
**Tecnologías**: React 18, Vite, Lucide React  
**Patrón**: Factory Method Pattern  
**Versión**: 1.0.0
