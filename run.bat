@echo off
title Inventario de productos - UTP
cd /d "%~dp0"
if not exist "out\production\APP-INVENTARIO" mkdir "out\production\APP-INVENTARIO"
javac -encoding UTF-8 -d "out\production\APP-INVENTARIO" src\modelo\*.java src\controlador\*.java src\util\*.java src\vista\*.java src\principal\*.java
if errorlevel 1 (
    echo Error al compilar. Verifique que Java JDK este instalado.
    pause
    exit /b 1
)
java -cp "out\production\APP-INVENTARIO" principal.Main
