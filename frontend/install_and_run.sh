#!/bin/bash

echo "========================================"
echo "GlobalDocs Frontend - Instalación y Ejecución"
echo "========================================"
echo

echo "Verificando Node.js..."
if ! command -v node &> /dev/null; then
    echo "Error: Node.js no está instalado!"
    echo "Por favor instala Node.js desde https://nodejs.org/"
    exit 1
fi

echo "Node.js encontrado:"
node --version

echo
echo "Instalando dependencias..."
npm install

if [ $? -ne 0 ]; then
    echo "Error en la instalación de dependencias!"
    exit 1
fi

echo
echo "Instalación completada!"
echo
echo "Iniciando servidor de desarrollo..."
echo "La aplicación se abrirá en http://localhost:3000"
echo
echo "Presiona Ctrl+C para detener el servidor"
echo

npm run dev
