#!/bin/bash

echo "========================================"
echo "Sistema GlobalDocs - Compilación y Ejecución"
echo "========================================"
echo

echo "Compilando el proyecto..."
javac -cp . -d . src/main/java/com/globaldocs/**/*.java

if [ $? -ne 0 ]; then
    echo "Error en la compilación!"
    exit 1
fi

echo
echo "Compilación exitosa!"
echo
echo "Ejecutando la aplicación..."
echo

java -cp . com.globaldocs.MainApp

echo
echo "========================================"
echo "Ejecución completada"
echo "========================================"
