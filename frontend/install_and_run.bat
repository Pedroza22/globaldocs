@echo off
echo ========================================
echo GlobalDocs Frontend - Instalacion y Ejecucion
echo ========================================
echo.

echo Verificando Node.js...
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Node.js no esta instalado!
    echo Por favor instala Node.js desde https://nodejs.org/
    pause
    exit /b 1
)

echo Node.js encontrado:
node --version

echo.
echo Instalando dependencias...
npm install

if %errorlevel% neq 0 (
    echo Error en la instalacion de dependencias!
    pause
    exit /b 1
)

echo.
echo Instalacion completada!
echo.
echo Iniciando servidor de desarrollo...
echo La aplicacion se abrira en http://localhost:3000
echo.
echo Presiona Ctrl+C para detener el servidor
echo.

npm run dev

pause
