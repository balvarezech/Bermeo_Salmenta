#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
    (cd "$ROOT_DIR" && docker compose down)
    echo "[OK] MySQL edukiontzia geldituta (datuak gordeta mantentzen dira)."
    echo "     Contenedor MySQL detenido (los datos se conservan)."
else
    echo "[INFO] Docker ez dago aktibo / Docker no esta activo."
fi
