#!/bin/bash

# Script de ayuda para diagnosticar problemas de conexión
# Uso: ./debug_app.sh

echo "🔍 Herramienta de Diagnóstico - Puntos Posconsumo App"
echo "=================================================="
echo ""

# Verificar si adb está disponible
if ! command -v adb &> /dev/null; then
    echo "❌ ADB no encontrado. Instala Android SDK Platform Tools."
    exit 1
fi

# Verificar dispositivos conectados
echo "📱 Verificando dispositivos conectados..."
DEVICES=$(adb devices | grep -v "List" | grep "device" | wc -l)

if [ "$DEVICES" -eq 0 ]; then
    echo "❌ No hay dispositivos conectados."
    echo "   Conecta tu celular por USB y habilita depuración USB"
    exit 1
else
    echo "✅ Dispositivo(s) encontrado(s): $DEVICES"
fi

echo ""
echo "Selecciona una opción:"
echo "1) Ver logs en tiempo real"
echo "2) Capturar logs a archivo"
echo "3) Reinstalar app"
echo "4) Probar conectividad del dispositivo"
echo "5) Ver información del dispositivo"
echo "6) Salir"
echo ""
read -p "Opción: " option

case $option in
    1)
        echo "📡 Iniciando captura de logs... (Ctrl+C para detener)"
        echo "   Ahora abre la app y haz una búsqueda"
        echo ""
        adb logcat -s ApiClient:D ApiClient:E MainActivity:D MainActivity:E AndroidRuntime:E
        ;;
    2)
        FILENAME="app_debug_$(date +%Y%m%d_%H%M%S).txt"
        echo "💾 Capturando logs a $FILENAME..."
        echo "   Presiona Enter cuando termines de probar la app"
        adb logcat -c  # Limpiar logs anteriores
        adb logcat > "$FILENAME" &
        LOGCAT_PID=$!
        read -p ""
        kill $LOGCAT_PID
        echo "✅ Logs guardados en: $FILENAME"
        echo ""
        echo "Buscando errores..."
        grep -i "error\|exception\|failed" "$FILENAME" | head -20
        ;;
    3)
        echo "🔄 Reinstalando app..."
        adb uninstall com.glondonot.webservices
        echo "   Compilando..."
        ./gradlew assembleDebug --quiet
        echo "   Instalando..."
        adb install app/build/outputs/apk/debug/app-debug.apk
        echo "✅ App reinstalada"
        ;;
    4)
        echo "🌐 Probando conectividad del dispositivo..."
        echo ""
        echo "Test 1: Ping a Google DNS"
        adb shell ping -c 3 8.8.8.8
        echo ""
        echo "Test 2: Resolución DNS"
        adb shell ping -c 3 www.google.com
        echo ""
        echo "Test 3: Conexión HTTPS"
        adb shell "curl -I https://www.datos.gov.co 2>&1 | head -5"
        ;;
    5)
        echo "📊 Información del dispositivo:"
        echo ""
        echo "Modelo:"
        adb shell getprop ro.product.model
        echo ""
        echo "Versión Android:"
        adb shell getprop ro.build.version.release
        echo ""
        echo "API Level:"
        adb shell getprop ro.build.version.sdk
        echo ""
        echo "Estado de WiFi:"
        adb shell dumpsys wifi | grep "mNetworkInfo" | head -1
        echo ""
        echo "Estado de Datos Móviles:"
        adb shell dumpsys telephony.registry | grep "mDataConnectionState" | head -1
        ;;
    6)
        echo "👋 Saliendo..."
        exit 0
        ;;
    *)
        echo "❌ Opción inválida"
        exit 1
        ;;
esac

echo ""
echo "✅ Completado"
