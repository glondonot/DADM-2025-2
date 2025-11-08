@echo off
echo ========================================
echo Limpieza Manual de Build - Windows
echo ========================================
echo.

echo 1. Deteniendo Gradle...
call gradlew --stop
timeout /t 2 /nobreak >nul

echo.
echo 2. Finalizando procesos Java...
taskkill /F /IM java.exe /T 2>nul
timeout /t 2 /nobreak >nul

echo.
echo 3. Eliminando carpetas build...
if exist "app\build" (
    echo    Eliminando app\build...
    rd /s /q "app\build" 2>nul
    if exist "app\build" (
        echo    [ADVERTENCIA] No se pudo eliminar completamente app\build
    ) else (
        echo    [OK] app\build eliminado
    )
)

if exist "build" (
    echo    Eliminando build...
    rd /s /q "build" 2>nul
)

echo.
echo 4. Esperando 3 segundos...
timeout /t 3 /nobreak >nul

echo.
echo 5. Compilando proyecto...
call gradlew assembleDebug

echo.
if %ERRORLEVEL% EQU 0 (
    echo ========================================
    echo [EXITO] Compilacion completada
    echo ========================================
    echo.
    echo APK: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ========================================
    echo [ERROR] La compilacion fallo
    echo ========================================
    echo.
    echo SOLUCION: Abre el proyecto en Android Studio
    echo y compila desde Build - Rebuild Project
)

pause
