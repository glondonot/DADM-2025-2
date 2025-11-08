#!/bin/bash

echo "🔧 Script de Limpieza y Compilación - Triqui Online"
echo "===================================================="
echo ""

# Colores
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}⚠️  IMPORTANTE: Cierra Android Studio antes de ejecutar este script${NC}"
echo ""
read -p "¿Has cerrado Android Studio? (s/n): " confirm

if [[ $confirm != [sS] ]]; then
    echo -e "${RED}Por favor cierra Android Studio y vuelve a ejecutar el script${NC}"
    exit 1
fi

echo ""
echo "1. Deteniendo Gradle Daemon..."
./gradlew --stop
sleep 2

echo ""
echo "2. Matando procesos Java (Gradle)..."
pkill -f gradle || echo "No se encontraron procesos Gradle"
sleep 2

echo ""
echo "3. Eliminando carpeta build (intentando)..."
rm -rf app/build 2>/dev/null || echo -e "${YELLOW}⚠️  Algunos archivos no pudieron eliminarse (normal)${NC}"
rm -rf build 2>/dev/null || echo -e "${YELLOW}⚠️  Algunos archivos no pudieron eliminarse (normal)${NC}"
sleep 1

echo ""
echo "4. Compilando proyecto..."
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}=========================================${NC}"
    echo -e "${GREEN}✅ Compilación exitosa${NC}"
    echo -e "${GREEN}=========================================${NC}"
    echo ""
    echo "APK generado en: app/build/outputs/apk/debug/app-debug.apk"
else
    echo ""
    echo -e "${RED}=========================================${NC}"
    echo -e "${RED}❌ Error en compilación${NC}"
    echo -e "${RED}=========================================${NC}"
    echo ""
    echo "Intenta lo siguiente:"
    echo "1. Reinicia tu computadora"
    echo "2. Ejecuta este script nuevamente"
    echo "3. O abre el proyecto en Android Studio y compila desde ahí"
fi
