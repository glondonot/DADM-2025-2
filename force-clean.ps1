# Script de limpieza forzada para Windows
# Ejecutar: powershell -ExecutionPolicy Bypass -File force-clean.ps1

Write-Host "🔧 Limpieza Forzada de Build - Triqui Online" -ForegroundColor Cyan
Write-Host "=============================================" -ForegroundColor Cyan
Write-Host ""

# Detener Gradle
Write-Host "1. Deteniendo Gradle Daemon..." -ForegroundColor Yellow
& ./gradlew --stop
Start-Sleep -Seconds 2

# Matar procesos Java
Write-Host "2. Finalizando procesos Java..." -ForegroundColor Yellow
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 2

# Eliminar carpetas build con PowerShell
Write-Host "3. Eliminando carpetas build..." -ForegroundColor Yellow

if (Test-Path "app\build") {
    Remove-Item -Path "app\build" -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "   ✓ app\build eliminado" -ForegroundColor Green
}

if (Test-Path "build") {
    Remove-Item -Path "build" -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "   ✓ build eliminado" -ForegroundColor Green
}

if (Test-Path ".gradle") {
    Remove-Item -Path ".gradle\*" -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "   ✓ .gradle limpiado" -ForegroundColor Green
}

Write-Host ""
Write-Host "4. Esperando 3 segundos..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

Write-Host ""
Write-Host "5. Compilando proyecto..." -ForegroundColor Yellow
& ./gradlew assembleDebug

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Green
    Write-Host "✅ Compilación exitosa" -ForegroundColor Green
    Write-Host "=========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "APK generado en: app\build\outputs\apk\debug\app-debug.apk" -ForegroundColor White
} else {
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Red
    Write-Host "❌ Error en compilación" -ForegroundColor Red
    Write-Host "=========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "ÚLTIMA OPCIÓN: Abre el proyecto en Android Studio" -ForegroundColor Yellow
    Write-Host "y compila desde Build → Rebuild Project" -ForegroundColor Yellow
}
