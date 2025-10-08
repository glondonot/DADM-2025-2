#!/bin/bash

# Script para hot reload en desarrollo Android
echo "🚀 Iniciando desarrollo con hot reload..."

# Función para compilar e instalar
deploy_app() {
    echo "📦 Compilando aplicación..."
    ./gradlew assembleDebug
    
    if [ $? -eq 0 ]; then
        echo "📱 Instalando en dispositivo/emulador..."
        adb install -r app/build/outputs/apk/debug/app-debug.apk
        
        if [ $? -eq 0 ]; then
            echo "🎯 Lanzando aplicación..."
            adb shell am start -n com.glondonot.tictactoe/.MainActivity
            echo "✅ Aplicación desplegada exitosamente!"
        else
            echo "❌ Error al instalar la aplicación"
        fi
    else
        echo "❌ Error al compilar la aplicación"
    fi
}

# Verificar si hay dispositivos conectados
if ! adb devices | grep -q "device$"; then
    echo "⚠️  No se detectaron dispositivos conectados. Iniciando emulador..."
    emulator -avd Pixel_9a &
    echo "⏳ Esperando que el emulador inicie..."
    adb wait-for-device
fi

# Despliegue inicial
deploy_app

echo "👀 Monitoreando cambios en archivos..."
echo "💡 Presiona Ctrl+C para detener el monitoreo"

# Monitorear cambios (requiere inotify-tools en Linux/WSL)
# Para Windows, usaremos un enfoque diferente con powershell
if command -v inotifywait >/dev/null 2>&1; then
    # Linux/WSL approach
    while inotifywait -r -e modify,create,delete --exclude='build/|\.git/' app/src/; do
        echo "🔄 Cambios detectados, recompilando..."
        deploy_app
    done
else
    echo "ℹ️  Monitoreo automático no disponible en Windows."
    echo "ℹ️  Usa 'Build and Run (Hot Deploy)' desde VS Code para despliegues manuales."
fi