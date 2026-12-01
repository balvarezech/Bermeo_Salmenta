#!/usr/bin/env bash
set -e
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "=== Bermeo Salmenta v2.0.0 - Konpilazioa eta Paketatzea ==="
mvn -f "$ROOT_DIR/Programazioa/Bermeo_Salmenta/Erronka/pom.xml" clean package

mkdir -p "$ROOT_DIR/dist"
cp "$ROOT_DIR/Programazioa/Bermeo_Salmenta/Erronka/target/bermeo-salmenta-2.0.0.jar" "$ROOT_DIR/dist/bermeo-salmenta-2.0.0.jar"
cp "$ROOT_DIR/Programazioa/Bermeo_Salmenta/Erronka/config.properties.example" "$ROOT_DIR/dist/config.properties.example"
cp "$ROOT_DIR/salmenta.xml" "$ROOT_DIR/dist/salmenta.xml"

echo "[OK] Prest! Exekutagarria hemen dago: dist/bermeo-salmenta-2.0.0.jar"
echo "Abiarazteko exekutatu: ./run.sh"
