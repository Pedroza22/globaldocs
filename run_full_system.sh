#!/bin/bash

echo "========================================"
echo "GlobalDocs - Sistema Completo"
echo "========================================"
echo
echo "Este script ejecutará tanto el backend Java como el frontend React"
echo
echo "1. Backend Java (Terminal 1)"
echo "2. Frontend React (Terminal 2)"
echo
echo "Presiona Enter para continuar..."
read

echo
echo "========================================"
echo "PASO 1: Compilando y ejecutando Backend Java"
echo "========================================"
echo

# Compilar y ejecutar backend en background
javac -cp . -d . src/main/java/com/globaldocs/**/*.java 2>/dev/null || {
    echo "Compilando archivos individualmente..."
    javac -cp . -d . src/main/java/com/globaldocs/*.java
    javac -cp . -d . src/main/java/com/globaldocs/model/*.java
    javac -cp . -d . src/main/java/com/globaldocs/adapter/*.java
    javac -cp . -d . src/main/java/com/globaldocs/exceptions/*.java
    javac -cp . -d . src/main/java/com/globaldocs/abstractfactory/*.java
    javac -cp . -d . src/main/java/com/globaldocs/validators/*.java
    javac -cp . -d . src/main/java/com/globaldocs/factorymethod/*.java
    javac -cp . -d . src/main/java/com/globaldocs/processors/*.java
    javac -cp . -d . src/main/java/com/globaldocs/processing/*.java
}

# Ejecutar backend en background
java -cp . com.globaldocs.MainApp &
BACKEND_PID=$!

echo "Backend Java iniciado (PID: $BACKEND_PID)"

echo
echo "========================================"
echo "PASO 2: Instalando y ejecutando Frontend React"
echo "========================================"
echo

cd frontend

# Verificar si node_modules existe
if [ ! -d "node_modules" ]; then
    echo "Instalando dependencias..."
    npm install
fi

echo "Iniciando frontend..."
npm run dev &
FRONTEND_PID=$!

echo
echo "========================================"
echo "Sistema iniciado!"
echo "========================================"
echo
echo "Backend Java: PID $BACKEND_PID"
echo "Frontend React: PID $FRONTEND_PID"
echo "Frontend URL: http://localhost:3000"
echo
echo "Presiona Ctrl+C para detener ambos servicios..."

# Función para limpiar procesos al salir
cleanup() {
    echo
    echo "Deteniendo servicios..."
    kill $BACKEND_PID 2>/dev/null
    kill $FRONTEND_PID 2>/dev/null
    echo "Servicios detenidos."
    exit 0
}

# Capturar Ctrl+C
trap cleanup SIGINT

# Esperar indefinidamente
wait
