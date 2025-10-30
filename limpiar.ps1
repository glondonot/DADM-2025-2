# Script PowerShell para limpiar archivos bloqueados

Write-Host "🔧 Limpiando proyecto SQLiteStoring (PowerShell)..." -ForegroundColor Cyan
Write-Host ""

# 1. Detener Gradle daemon
Write-Host "1. Deteniendo Gradle daemon..." -ForegroundColor Yellow
Start-Process -FilePath "cmd.exe" -ArgumentList "/c gradlew --stop" -Wait -NoNewWindow -WorkingDirectory $PSScriptRoot

Start-Sleep -Seconds 2

# 2. Matar procesos Java
Write-Host "2. Cerrando procesos Java..." -ForegroundColor Yellow
Get-Process | Where-Object {$_.ProcessName -like "*java*"} | Stop-Process -Force -ErrorAction SilentlyContinue

Start-Sleep -Seconds 3

# 3. Eliminar carpetas build
Write-Host "3. Eliminando carpetas build..." -ForegroundColor Yellow

$buildPaths = @(
    "$PSScriptRoot\app\build",
    "$PSScriptRoot\build",
    "$PSScriptRoot\.gradle"
)

foreach ($path in $buildPaths) {
    if (Test-Path $path) {
        try {
            Remove-Item -Path $path -Recurse -Force -ErrorAction Stop
            Write-Host "   ✓ Eliminado: $path" -ForegroundColor Green
        }
        catch {
            Write-Host "   ✗ No se pudo eliminar: $path (puede estar en uso)" -ForegroundColor Red
        }
    }
}

Write-Host ""
Write-Host "✅ Limpieza completada!" -ForegroundColor Green
Write-Host ""
Write-Host "Ahora puedes:" -ForegroundColor Cyan
Write-Host "  1. Abrir Android Studio" -ForegroundColor White
Write-Host "  2. O ejecutar: gradlew assembleDebug" -ForegroundColor White
Write-Host ""
