#!/bin/bash

echo "🛠️ Limpiando proyecto SQLiteStoring..."
echo ""

# Detener daemon de Gradle
echo "1. Deteniendo Gradle daemon..."
./gradlew --stop 2>/dev/null

# Matar procesos Java relacionados con Gradle (solo en Windows con Git Bash)
if command -v taskkill &> /dev/null; then
    echo "2. Cerrando procesos Java/Gradle..."
    taskkill //F //IM java.exe //T 2>/dev/null
    taskkill //F //IM gradle.exe //T 2>/dev/null
fi

# Esperar un momento
echo "3. Esperando 3 segundos..."
sleep 3

# Eliminar carpetas build
echo "4. Eliminando carpetas build..."
rm -rf app/build 2>/dev/null && echo "   ✓ app/build eliminada"
rm -rf build 2>/dev/null && echo "   ✓ build eliminada"
rm -rf .gradle 2>/dev/null && echo "   ✓ .gradle eliminada"

echo ""
echo "✅ Limpieza completada!"
echo ""
echo "Ahora puedes ejecutar:"
echo "  ./gradlew assembleDebug"
echo ""
