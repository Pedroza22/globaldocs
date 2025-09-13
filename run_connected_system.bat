@echo off
echo ========================================
echo GlobalDocs - Sistema Conectado
echo ========================================
echo.
echo Este script ejecutara:
echo 1. Backend Java con API REST (Puerto 8080)
echo 2. Frontend React (Puerto 3000)
echo.
echo El frontend se conectara automaticamente al backend
echo.
echo Presiona cualquier tecla para continuar...
pause >nul

echo.
echo ========================================
echo PASO 1: Compilando y ejecutando Backend Java con API
echo ========================================
echo.

start "GlobalDocs Backend API" cmd /k "javac -cp . -d . src\main\java\com\globaldocs\*.java src\main\java\com\globaldocs\model\*.java src\main\java\com\globaldocs\adapter\*.java src\main\java\com\globaldocs\exceptions\*.java src\main\java\com\globaldocs\abstractfactory\*.java src\main\java\com\globaldocs\validators\*.java src\main\java\com\globaldocs\factorymethod\*.java src\main\java\com\globaldocs\processors\*.java src\main\java\com\globaldocs\processing\*.java && java -cp . com.globaldocs.SimpleWebServer"

echo.
echo Esperando 3 segundos para que el backend inicie...
timeout /t 3 /nobreak >nul

echo.
echo ========================================
echo PASO 2: Instalando y ejecutando Frontend React
echo ========================================
echo.

cd frontend
start "GlobalDocs Frontend" cmd /k "npm install && npm run dev"

echo.
echo ========================================
echo Sistema iniciado!
echo ========================================
echo.
echo Backend Java API: http://localhost:8080
echo Frontend React: http://localhost:3000
echo.
echo El frontend detectara automaticamente si el backend esta disponible
echo y mostrara un indicador de conexion en la parte superior.
echo.
echo Si el backend no esta disponible, el frontend usara simulacion.
echo.
echo Presiona cualquier tecla para salir...
pause >nul
