@echo off
setlocal

set "ROOT_DIR=%~dp0"
set "DO_PAUSE=1"
if /I "%~1"=="--no-pause" set "DO_PAUSE=0"
if "%NO_PAUSE%"=="1" set "DO_PAUSE=0"

docker info >nul 2>&1
if errorlevel 1 (
    echo [INFO] Docker ez dago aktibo / Docker no esta activo.
    goto :done
)

pushd "%ROOT_DIR%"
docker compose down
popd
echo [OK] MySQL edukiontzia geldituta (datuak gordeta mantentzen dira).
echo      Contenedor MySQL detenido (los datos se conservan).

:done
if "%DO_PAUSE%"=="1" pause
