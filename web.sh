#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_PATH="$ROOT_DIR/dist/bermeo-salmenta-2.0.0.jar"

if [ ! -f "$JAR_PATH" ]; then
    echo "[INFO] JAR fitxategia ez da aurkitu. Lehenik deploy.sh exekutatzen..."
    echo "[INFO] JAR no encontrado. Ejecutando deploy.sh primero..."
    "$ROOT_DIR/deploy.sh"
fi

if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
    (cd "$ROOT_DIR" && docker compose up -d >/dev/null 2>&1 || true)
fi

if [ ! -f "$ROOT_DIR/dist/config.properties" ]; then
    cp "$ROOT_DIR/config.properties.example" "$ROOT_DIR/dist/config.properties"
fi

cd "$ROOT_DIR/dist"
exec java -cp bermeo-salmenta-2.0.0.jar web.KatalogoWebZerbitzaria
