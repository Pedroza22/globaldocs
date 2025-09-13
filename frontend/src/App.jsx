import React, { useState } from 'react'
import { FileText, Globe, CheckCircle, XCircle, Clock, Settings, Play, Pause, RotateCcw } from 'lucide-react'
import './App.css'

function App() {
  const [documents, setDocuments] = useState([])
  const [processingResults, setProcessingResults] = useState([])
  const [isProcessing, setIsProcessing] = useState(false)
  const [selectedCountry, setSelectedCountry] = useState('COLOMBIA')
  const [selectedType, setSelectedType] = useState('ELECTRONIC_INVOICE')
  const [fileName, setFileName] = useState('')
  const [content, setContent] = useState('')
  const [showAddForm, setShowAddForm] = useState(false)
  const [backendConnected, setBackendConnected] = useState(false)

  const countries = [
    { code: 'COLOMBIA', name: 'Colombia', flag: '🇨🇴', authority: 'DIAN' },
    { code: 'MEXICO', name: 'México', flag: '🇲🇽', authority: 'SAT' },
    { code: 'ARGENTINA', name: 'Argentina', flag: '🇦🇷', authority: 'AFIP' },
    { code: 'CHILE', name: 'Chile', flag: '🇨🇱', authority: 'SII' }
  ]

  const documentTypes = [
    { code: 'ELECTRONIC_INVOICE', name: 'Factura Electrónica', icon: '📄', formats: ['.pdf', '.xml', '.json'] },
    { code: 'LEGAL_CONTRACT', name: 'Contrato Legal', icon: '📋', formats: ['.pdf', '.doc', '.docx'] },
    { code: 'FINANCIAL_REPORT', name: 'Reporte Financiero', icon: '📊', formats: ['.pdf', '.xlsx', '.csv'] },
    { code: 'DIGITAL_CERTIFICATE', name: 'Certificado Digital', icon: '🔐', formats: ['.pdf', '.p12', '.cer'] },
    { code: 'TAX_DECLARATION', name: 'Declaración Tributaria', icon: '📑', formats: ['.pdf', '.csv', '.xlsx'] }
  ]

  const addDocument = () => {
    if (!fileName || !content) {
      alert('Por favor completa todos los campos')
      return
    }

    const newDocument = {
      id: Date.now(),
      fileName,
      type: selectedType,
      country: selectedCountry,
      content,
      uploadDate: new Date().toISOString(),
      status: 'pending'
    }

    setDocuments([...documents, newDocument])
    setFileName('')
    setContent('')
    setShowAddForm(false)
  }

  const processDocuments = async () => {
    if (documents.length === 0) {
      alert('No hay documentos para procesar')
      return
    }

    setIsProcessing(true)
    setProcessingResults([])

    try {
      // Intentar conectar al backend real
      const response = await fetch('http://localhost:8080/api/process-batch', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          documents: documents.map(doc => ({
            fileName: doc.fileName,
            type: doc.type,
            country: doc.country,
            content: doc.content
          }))
        })
      })

      if (response.ok) {
        const data = await response.json()
        // Procesar resultados del backend real
        const results = data.results.map(result => ({
          id: result.id,
          fileName: result.fileName,
          type: documents.find(d => d.fileName === result.fileName)?.type || '',
          country: documents.find(d => d.fileName === result.fileName)?.country || '',
          status: result.status,
          processingTime: result.processingTime,
          message: result.message,
          errors: result.errors || [],
          warnings: result.warnings || [],
          processedContent: result.processedContent,
          metadata: {
            processor: 'Backend Real',
            country: documents.find(d => d.fileName === result.fileName)?.country || '',
            validationLevel: 'STRICT',
            timestamp: new Date().toISOString()
          }
        }))
        
        setProcessingResults(results)
      } else {
        throw new Error('Error del servidor: ' + response.status)
      }
    } catch (error) {
      console.log('Backend no disponible, usando simulación:', error.message)
      // Fallback a simulación si el backend no está disponible
      await simulateProcessing()
    }

    setIsProcessing(false)
  }

  const simulateProcessing = async () => {
    // Simular procesamiento con delay
    for (let i = 0; i < documents.length; i++) {
      const doc = documents[i]
      
      // Simular tiempo de procesamiento
      await new Promise(resolve => setTimeout(resolve, 1000 + Math.random() * 2000))
      
      // Simular validaciones y resultados
      const isValid = simulateValidation(doc)
      const result = {
        id: doc.id,
        fileName: doc.fileName,
        type: doc.type,
        country: doc.country,
        status: isValid ? 'SUCCESS' : 'FAILED',
        processingTime: Math.floor(Math.random() * 3000) + 500,
        message: isValid ? 'Documento procesado exitosamente (Simulación)' : 'Error en la validación del documento (Simulación)',
        errors: isValid ? [] : ['Contenido no cumple con las regulaciones del país'],
        warnings: isValid ? [] : ['Se recomienda revisar el formato'],
        processedContent: isValid ? `[PROCESADO] ${doc.content}` : null,
        metadata: {
          processor: getProcessorName(doc.type) + ' (Simulación)',
          country: doc.country,
          validationLevel: 'STRICT',
          timestamp: new Date().toISOString()
        }
      }

      setProcessingResults(prev => [...prev, result])
    }
  }

  const simulateValidation = (doc) => {
    // Simular validaciones específicas por tipo y país
    const validContent = {
      'ELECTRONIC_INVOICE': doc.content.includes('CUFE') && doc.content.includes('NIT'),
      'LEGAL_CONTRACT': doc.content.includes('contrato') && doc.content.includes('parte'),
      'FINANCIAL_REPORT': doc.content.includes('balance') || doc.content.includes('estado'),
      'DIGITAL_CERTIFICATE': doc.content.includes('certificado') && doc.content.includes('emisor'),
      'TAX_DECLARATION': doc.content.includes('declaración') && doc.content.includes('NIT')
    }

    return validContent[doc.type] || Math.random() > 0.3 // 70% de éxito por defecto
  }

  const getProcessorName = (type) => {
    const processors = {
      'ELECTRONIC_INVOICE': 'InvoiceProcessor',
      'LEGAL_CONTRACT': 'ContractProcessor',
      'FINANCIAL_REPORT': 'FinancialReportProcessor',
      'DIGITAL_CERTIFICATE': 'DigitalCertificateProcessor',
      'TAX_DECLARATION': 'TaxDeclarationProcessor'
    }
    return processors[type] || 'UnknownProcessor'
  }

  const getStatusIcon = (status) => {
    switch (status) {
      case 'SUCCESS': return <CheckCircle className="text-green" size={20} />
      case 'FAILED': return <XCircle className="text-red" size={20} />
      case 'pending': return <Clock className="text-yellow" size={20} />
      default: return <Clock className="text-gray" size={20} />
    }
  }

  const getStatusColor = (status) => {
    switch (status) {
      case 'SUCCESS': return 'border-green bg-green'
      case 'FAILED': return 'border-red bg-red'
      case 'pending': return 'border-yellow bg-yellow'
      default: return 'border-gray bg-gray'
    }
  }

  const clearAll = () => {
    setDocuments([])
    setProcessingResults([])
    setIsProcessing(false)
  }

  const loadSampleData = () => {
    const sampleDocs = [
      {
        id: 1,
        fileName: 'factura_001.pdf',
        type: 'ELECTRONIC_INVOICE',
        country: 'COLOMBIA',
        content: 'Factura electrónica con CUFE: ABC123DEF456 y NIT: 1234567890 y numeración: 001',
        uploadDate: new Date().toISOString(),
        status: 'pending'
      },
      {
        id: 2,
        fileName: 'contrato_legal.docx',
        type: 'LEGAL_CONTRACT',
        country: 'COLOMBIA',
        content: 'Contrato de servicios entre las partes: Empresa A y Empresa B',
        uploadDate: new Date().toISOString(),
        status: 'pending'
      },
      {
        id: 3,
        fileName: 'reporte_financiero.xlsx',
        type: 'FINANCIAL_REPORT',
        country: 'COLOMBIA',
        content: 'Balance general y estado de resultados del período 2024',
        uploadDate: new Date().toISOString(),
        status: 'pending'
      }
    ]
    setDocuments(sampleDocs)
  }

  // Verificar conexión al backend al cargar
  React.useEffect(() => {
    const checkBackendConnection = async () => {
      try {
        const response = await fetch('http://localhost:8080/api/health')
        if (response.ok) {
          setBackendConnected(true)
          console.log('✅ Backend conectado correctamente')
        } else {
          setBackendConnected(false)
          console.log('❌ Backend no disponible')
        }
      } catch (error) {
        setBackendConnected(false)
        console.log('❌ Backend no disponible:', error.message)
      }
    }

    checkBackendConnection()
    // Verificar cada 10 segundos
    const interval = setInterval(checkBackendConnection, 10000)
    return () => clearInterval(interval)
  }, [])

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-500 to-purple-600 p-4">
      <div className="container mx-auto">
        {/* Header */}
        <div className="text-center mb-8">
          <h1 className="text-4xl font-bold text-white mb-2">
            <FileText className="inline-block mr-3" size={40} />
            GlobalDocs
          </h1>
          <p className="text-xl text-blue-100">
            Sistema de Procesamiento de Documentos Empresariales
          </p>
          <p className="text-sm text-blue-200 mt-2">
            Patrón Factory Method - Procesamiento por Lotes
          </p>
          <div className="flex items-center justify-center gap-2 mt-2">
            <div className={`w-3 h-3 rounded-full ${backendConnected ? 'bg-green-400' : 'bg-red-400'}`}></div>
            <span className="text-sm text-blue-200">
              Backend: {backendConnected ? 'Conectado' : 'Desconectado (Simulación)'}
            </span>
          </div>
        </div>

        {/* Controls */}
        <div className="card mb-6">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-center gap-4">
              <button
                onClick={() => setShowAddForm(!showAddForm)}
                className="btn btn-primary"
              >
                <FileText size={20} />
                Agregar Documento
              </button>
              
              <button
                onClick={loadSampleData}
                className="btn btn-secondary"
              >
                <Settings size={20} />
                Cargar Datos de Prueba
              </button>
            </div>

            <div className="flex items-center gap-4">
              <button
                onClick={processDocuments}
                disabled={isProcessing || documents.length === 0}
                className="btn btn-success"
              >
                {isProcessing ? <Pause size={20} /> : <Play size={20} />}
                {isProcessing ? 'Procesando...' : 'Procesar Lote'}
              </button>
              
              <button
                onClick={clearAll}
                className="btn btn-danger"
              >
                <RotateCcw size={20} />
                Limpiar Todo
              </button>
            </div>
          </div>

          {/* Add Document Form */}
          {showAddForm && (
            <div className="mt-6 p-4 border rounded-lg bg-gray-50">
              <h3 className="text-lg font-semibold mb-4">Agregar Nuevo Documento</h3>
              <div className="grid grid-2 gap-4">
                <div>
                  <label className="block text-sm font-medium mb-2">Nombre del Archivo</label>
                  <input
                    type="text"
                    value={fileName}
                    onChange={(e) => setFileName(e.target.value)}
                    placeholder="ej: factura_001.pdf"
                    className="w-full p-2 border rounded"
                  />
                </div>
                
                <div>
                  <label className="block text-sm font-medium mb-2">País</label>
                  <select
                    value={selectedCountry}
                    onChange={(e) => setSelectedCountry(e.target.value)}
                    className="w-full p-2 border rounded"
                  >
                    {countries.map(country => (
                      <option key={country.code} value={country.code}>
                        {country.flag} {country.name} ({country.authority})
                      </option>
                    ))}
                  </select>
                </div>
                
                <div>
                  <label className="block text-sm font-medium mb-2">Tipo de Documento</label>
                  <select
                    value={selectedType}
                    onChange={(e) => setSelectedType(e.target.value)}
                    className="w-full p-2 border rounded"
                  >
                    {documentTypes.map(type => (
                      <option key={type.code} value={type.code}>
                        {type.icon} {type.name}
                      </option>
                    ))}
                  </select>
                </div>
                
                <div>
                  <label className="block text-sm font-medium mb-2">Contenido</label>
                  <textarea
                    value={content}
                    onChange={(e) => setContent(e.target.value)}
                    placeholder="Contenido del documento..."
                    className="w-full p-2 border rounded h-20"
                  />
                </div>
              </div>
              
              <div className="flex gap-2 mt-4">
                <button onClick={addDocument} className="btn btn-success">
                  Agregar Documento
                </button>
                <button onClick={() => setShowAddForm(false)} className="btn btn-secondary">
                  Cancelar
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Statistics */}
        <div className="grid grid-3 gap-4 mb-6">
          <div className="card text-center">
            <h3 className="text-lg font-semibold mb-2">Documentos</h3>
            <p className="text-3xl font-bold text-blue-600">{documents.length}</p>
          </div>
          
          <div className="card text-center">
            <h3 className="text-lg font-semibold mb-2">Procesados</h3>
            <p className="text-3xl font-bold text-green-600">
              {processingResults.filter(r => r.status === 'SUCCESS').length}
            </p>
          </div>
          
          <div className="card text-center">
            <h3 className="text-lg font-semibold mb-2">Con Errores</h3>
            <p className="text-3xl font-bold text-red-600">
              {processingResults.filter(r => r.status === 'FAILED').length}
            </p>
          </div>
        </div>

        {/* Documents List */}
        {documents.length > 0 && (
          <div className="card mb-6">
            <h2 className="text-2xl font-bold mb-4 flex items-center gap-2">
              <FileText size={24} />
              Documentos en Cola ({documents.length})
            </h2>
            
            <div className="grid gap-3">
              {documents.map(doc => {
                const typeInfo = documentTypes.find(t => t.code === doc.type)
                const countryInfo = countries.find(c => c.code === doc.country)
                const result = processingResults.find(r => r.id === doc.id)
                
                return (
                  <div key={doc.id} className={`p-4 border rounded-lg ${result ? getStatusColor(result.status) : 'border-gray-200'}`}>
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-3">
                        {getStatusIcon(result?.status || doc.status)}
                        <div>
                          <h4 className="font-semibold">{doc.fileName}</h4>
                          <p className="text-sm text-gray-600">
                            {typeInfo?.icon} {typeInfo?.name} • {countryInfo?.flag} {countryInfo?.name}
                          </p>
                        </div>
                      </div>
                      
                      <div className="text-right">
                        {result ? (
                          <div>
                            <p className="text-sm font-medium">{result.status}</p>
                            <p className="text-xs text-gray-500">{result.processingTime}ms</p>
                          </div>
                        ) : (
                          <p className="text-sm text-gray-500">Pendiente</p>
                        )}
                      </div>
                    </div>
                    
                    {result && (
                      <div className="mt-3 pt-3 border-t">
                        <p className="text-sm mb-2">{result.message}</p>
                        {result.errors.length > 0 && (
                          <div className="text-sm text-red-600">
                            <strong>Errores:</strong> {result.errors.join(', ')}
                          </div>
                        )}
                        {result.warnings.length > 0 && (
                          <div className="text-sm text-yellow-600">
                            <strong>Advertencias:</strong> {result.warnings.join(', ')}
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          </div>
        )}

        {/* Processing Results */}
        {processingResults.length > 0 && (
          <div className="card">
            <h2 className="text-2xl font-bold mb-4 flex items-center gap-2">
              <CheckCircle size={24} />
              Resultados del Procesamiento
            </h2>
            
            <div className="mb-4 p-4 bg-blue-50 rounded-lg">
              <h3 className="font-semibold mb-2">Resumen del Lote</h3>
              <div className="grid grid-3 gap-4 text-center">
                <div>
                  <p className="text-2xl font-bold text-blue-600">{processingResults.length}</p>
                  <p className="text-sm text-gray-600">Total Procesados</p>
                </div>
                <div>
                  <p className="text-2xl font-bold text-green-600">
                    {processingResults.filter(r => r.status === 'SUCCESS').length}
                  </p>
                  <p className="text-sm text-gray-600">Exitosos</p>
                </div>
                <div>
                  <p className="text-2xl font-bold text-red-600">
                    {processingResults.filter(r => r.status === 'FAILED').length}
                  </p>
                  <p className="text-sm text-gray-600">Con Errores</p>
                </div>
              </div>
            </div>

            <div className="space-y-3">
              {processingResults.map(result => {
                const typeInfo = documentTypes.find(t => t.code === result.type)
                const countryInfo = countries.find(c => c.code === result.country)
                
                return (
                  <div key={result.id} className={`p-4 border rounded-lg ${getStatusColor(result.status)}`}>
                    <div className="flex items-center justify-between mb-2">
                      <div className="flex items-center gap-3">
                        {getStatusIcon(result.status)}
                        <div>
                          <h4 className="font-semibold">{result.fileName}</h4>
                          <p className="text-sm text-gray-600">
                            {typeInfo?.icon} {typeInfo?.name} • {countryInfo?.flag} {countryInfo?.name}
                          </p>
                        </div>
                      </div>
                      
                      <div className="text-right">
                        <p className="text-sm font-medium">{result.status}</p>
                        <p className="text-xs text-gray-500">{result.processingTime}ms</p>
                      </div>
                    </div>
                    
                    <div className="text-sm">
                      <p className="mb-2">{result.message}</p>
                      <div className="grid grid-2 gap-4">
                        <div>
                          <strong>Procesador:</strong> {result.metadata.processor}
                        </div>
                        <div>
                          <strong>Nivel de Validación:</strong> {result.metadata.validationLevel}
                        </div>
                      </div>
                      
                      {result.errors.length > 0 && (
                        <div className="mt-2 text-red-600">
                          <strong>Errores:</strong> {result.errors.join(', ')}
                        </div>
                      )}
                      
                      {result.warnings.length > 0 && (
                        <div className="mt-2 text-yellow-600">
                          <strong>Advertencias:</strong> {result.warnings.join(', ')}
                        </div>
                      )}
                    </div>
                  </div>
                )
              })}
            </div>
          </div>
        )}

        {/* Footer */}
        <div className="text-center mt-8 text-white">
          <p className="text-sm">
            Sistema GlobalDocs - Patrón Factory Method | Desarrollado por Julian Pedroza
          </p>
        </div>
      </div>
    </div>
  )
}

export default App
