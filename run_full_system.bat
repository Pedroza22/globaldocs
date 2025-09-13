@echo off
echo ========================================
echo GlobalDocs - Sistema Completo
echo ========================================
echo.
echo Este script ejecutara tanto el backend Java como el frontend React
echo.
echo 1. Backend Java (Terminal 1)
echo 2. Frontend React (Terminal 2)
echo.
echo Presiona cualquier tecla para continuar...
pause >nul

echo.
echo ========================================
echo PASO 1: Compilando y ejecutando Backend Java
echo ========================================
echo.

start "GlobalDocs Backend" cmd /k "javac -cp . -d . src\main\java\com\globaldocs\*.java src\main\java\com\globaldocs\model\*.java src\main\java\com\globaldocs\adapter\*.java src\main\java\com\globaldocs\exceptions\*.java src\main\java\com\globaldocs\abstractfactory\*.java src\main\java\com\globaldocs\validators\*.java src\main\java\com\globaldocs\factorymethod\*.java src\main\java\com\globaldocs\processors\*.java src\main\java\com\globaldocs\processing\*.java && java -cp . com.globaldocs.MainApp"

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
echo Backend Java: Ejecutandose en Terminal 1
echo Frontend React: Se abrira en http://localhost:3000
echo.
echo Presiona cualquier tecla para salir...
pause >nul
