#!/usr/bin/env bash
set -e
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR_PATH="$ROOT_DIR/dist/bermeo-salmenta-2.0.0.jar"

if [ ! -f "$JAR_PATH" ]; then
    echo "JAR fitxategia ez da aurkitu. Lehenik konpilatzen..."
    "$ROOT_DIR/build.sh"
fi

if [ ! -f "$ROOT_DIR/dist/config.properties" ]; then
    cp "$ROOT_DIR/dist/config.properties.example" "$ROOT_DIR/dist/config.properties"
fi

cd "$ROOT_DIR/dist"
java -jar bermeo-salmenta-2.0.0.jar
