@echo off
title Sistema de Inventario de Bodega - UTP
cd /d "%~dp0"
if not exist "out\production\APP-INVENTARIO" mkdir "out\production\APP-INVENTARIO"
javac -encoding UTF-8 -d "out\production\APP-INVENTARIO" -cp "lib\*" src\modelo\*.java src\controlador\*.java src\util\*.java src\vista\*.java src\principal\*.java
if errorlevel 1 (
    echo Error de compilacion. Verifique que JDK este instalado en el PATH.
    pause
    exit /b 1
)
java --enable-native-access=ALL-UNNAMED -cp "out\production\APP-INVENTARIO;lib\*" principal.Main
