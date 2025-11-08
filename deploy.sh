#!/bin/bash

# Script de compilación y despliegue para Triqui Online
# Uso: ./deploy.sh

echo "🎮 Triqui Online - Build & Deploy Script"
echo "========================================="
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verificar google-services.json
echo "Verificando google-services.json..."
if [ ! -f "app/google-services.json" ]; then
    echo -e "${RED}❌ ERROR: google-services.json no encontrado${NC}"
    echo ""
    echo "Por favor:"
    echo "1. Ve a Firebase Console (https://console.firebase.google.com/)"
    echo "2. Descarga google-services.json"
    echo "3. Colócalo en: app/google-services.json"
    echo ""
    exit 1
else
    echo -e "${GREEN}✓ google-services.json encontrado${NC}"
fi

# Limpiar build anterior
echo ""
echo "Limpiando build anterior..."
./gradlew clean
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Error en clean${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Clean exitoso${NC}"

# Compilar
echo ""
echo "Compilando proyecto..."
./gradlew assembleDebug
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Error en compilación${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Compilación exitosa${NC}"

# Verificar dispositivos conectados
echo ""
echo "Verificando dispositivos conectados..."
DEVICES=$(adb devices | grep -w "device" | wc -l)

if [ $DEVICES -eq 0 ]; then
    echo -e "${YELLOW}⚠ No hay dispositivos conectados${NC}"
    echo "Conecta al menos 1 dispositivo Android o inicia un emulador"
    echo ""
    echo "APK generado en: app/build/outputs/apk/debug/app-debug.apk"
    exit 0
fi

echo -e "${GREEN}✓ $DEVICES dispositivo(s) detectado(s)${NC}"
adb devices

# Instalar en dispositivos
echo ""
echo "Instalando app en dispositivos..."
./gradlew installDebug
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Error instalando app${NC}"
    exit 1
fi
echo -e "${GREEN}✓ App instalada exitosamente${NC}"

# Iniciar app
echo ""
echo "Iniciando app en dispositivos..."
adb shell am start -n com.glondonot.tictactoe/.MenuActivity

echo ""
echo -e "${GREEN}=========================================${NC}"
echo -e "${GREEN}✅ Deploy completado exitosamente${NC}"
echo -e "${GREEN}=========================================${NC}"
echo ""
echo "Comandos útiles:"
echo "  Ver logs:    adb logcat | grep GameRepository"
echo "  Limpiar app: adb shell pm clear com.glondonot.tictactoe"
echo "  Ver devices: adb devices"
echo ""
