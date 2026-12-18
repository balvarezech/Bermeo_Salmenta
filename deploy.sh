#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "============================================================================"
echo "  Bermeo Salmenta v2.0.0 - Hedapen Automatikoa / Despliegue Automatico"
echo "============================================================================"
echo ""

if ! command -v java >/dev/null 2>&1; then
    echo "[ERROREA / ERROR] Java ez da aurkitu PATH-ean / No se encontro Java en PATH."
    echo "Instalatu Java 17 edo berriagoa / Instala Java 17 o superior."
    exit 1
fi

if command -v mvn >/dev/null 2>&1; then
    echo "[1/3] Aplikazioa konpilatzen eta testak exekutatzen..."
    echo "      Compilando aplicacion y ejecutando pruebas..."
    mvn -f "$ROOT_DIR/app/pom.xml" clean package
    mkdir -p "$ROOT_DIR/dist"
    cp "$ROOT_DIR/app/target/bermeo-salmenta-2.0.0.jar" "$ROOT_DIR/dist/bermeo-salmenta-2.0.0.jar"
elif [ -f "$ROOT_DIR/dist/bermeo-salmenta-2.0.0.jar" ]; then
    echo "[OHARRA / AVISO] Maven ez da aurkitu, aurretik dagoen JAR fitxategia erabiliko da."
    echo "                 Maven no encontrado, se usara el JAR existente en dist/."
else
    echo "[ERROREA / ERROR] Maven ez dago instalatuta eta ez dago JARrik dist/ karpetan."
    echo "                  Maven no esta instalado y no existe dist/bermeo-salmenta-2.0.0.jar."
    exit 1
fi

mkdir -p "$ROOT_DIR/dist"
cp "$ROOT_DIR/config.properties.example" "$ROOT_DIR/dist/config.properties.example"
if [ ! -f "$ROOT_DIR/dist/config.properties" ]; then
    cp "$ROOT_DIR/config.properties.example" "$ROOT_DIR/dist/config.properties"
fi
echo "[OK] dist/bermeo-salmenta-2.0.0.jar prest / listo."
echo ""

echo "[2/3] Datu-basea prestatzen / Preparando base de datos..."
if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
    if [ ! -f "$ROOT_DIR/.env" ]; then
        cp "$ROOT_DIR/.env.example" "$ROOT_DIR/.env"
    fi
    (cd "$ROOT_DIR" && docker compose up -d)

    echo "[3/3] MySQL prest egon arte itxaroten (gehienez 90s)..."
    echo "      Esperando a que MySQL este listo (max 90s)..."
    READY=0
    for _ in $(seq 1 45); do
        STATUS="$(docker inspect -f '{{.State.Health.Status}}' bermeo_mysql_db 2>/dev/null || true)"
        if [ "$STATUS" = "healthy" ]; then
            READY=1
            break
        fi
        sleep 2
    done

    if [ "$READY" -eq 1 ]; then
        echo "[OK] MySQL 8.0 prest eta osasuntsu dago (bermeo_mysql_db)."
        echo "     MySQL 8.0 listo y saludable (bermeo_mysql_db)."
    else
        echo "[OHARRA / AVISO] Edukiontzia abiarazi da baina healthcheck-a ez da oraindik amaitu."
        echo "                 Contenedor iniciado; verifica su estado con: docker compose ps"
    fi
else
    echo "[OHARRA / AVISO] Docker ez dago martxan edo instalatuta."
    echo "                 Docker no esta instalado o no esta ejecutandose."
    if command -v mysql >/dev/null 2>&1; then
        echo "[INFO] MySQL lokala erabiltzeko exekutatu / Para crear la BD local ejecuta:"
        echo "       mysql -u root -p < \"$ROOT_DIR/db/init_all.sql\""
    else
        echo "[INFO] Inportatu phpMyAdmin edo MySQL-en fitxategi hau: db/init_all.sql"
        echo "       Importa en phpMyAdmin o MySQL el archivo: db/init_all.sql"
    fi
fi

echo ""
echo "============================================================================"
echo "  HEDAPENA PREST / DESPLIEGUE COMPLETADO"
echo "  Abiarazteko / Para iniciar la aplicacion: ./start.sh"
echo "  Erabiltzaileak / Usuarios: jartetxe/1234 | amendi/abcd | mgoiko/5678"
echo "============================================================================"
