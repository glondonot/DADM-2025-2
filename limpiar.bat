@echo off
echo Cerrando procesos de Gradle y Java...

REM Matar procesos de Gradle
taskkill /F /IM java.exe /T 2>nul
taskkill /F /IM gradle.exe /T 2>nul

echo Esperando 3 segundos...
timeout /t 3 /nobreak >nul

echo Eliminando carpetas build...
if exist app\build (
    rmdir /S /Q app\build
    echo Carpeta app\build eliminada
)

if exist build (
    rmdir /S /Q build
    echo Carpeta build eliminada
)

if exist .gradle (
    rmdir /S /Q .gradle
    echo Carpeta .gradle eliminada
)

echo.
echo Limpieza completada!
echo.
echo Ahora puedes ejecutar: gradlew assembleDebug
pause
