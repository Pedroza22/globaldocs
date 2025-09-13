@echo off
echo ========================================
echo Sistema GlobalDocs - Compilacion y Ejecucion
echo ========================================
echo.

echo Compilando el proyecto...
javac -cp . -d . src/main/java/com/globaldocs/**/*.java

if %errorlevel% neq 0 (
    echo Error en la compilacion!
    pause
    exit /b 1
)

echo.
echo Compilacion exitosa!
echo.
echo Ejecutando la aplicacion...
echo.

java -cp . com.globaldocs.MainApp

echo.
echo ========================================
echo Ejecucion completada
echo ========================================
pause
