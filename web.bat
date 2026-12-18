@echo off
setlocal

set "ROOT_DIR=%~dp0"
set "JAR_PATH=%ROOT_DIR%dist\bermeo-salmenta-2.0.0.jar"

if not exist "%JAR_PATH%" (
    echo [INFO] JAR fitxategia ez da aurkitu. Lehenik deploy.bat exekutatzen...
    echo [INFO] JAR no encontrado. Ejecutando deploy.bat primero...
    call "%ROOT_DIR%deploy.bat" --no-pause
    if errorlevel 1 exit /b %errorlevel%
)

docker info >nul 2>&1
if not errorlevel 1 (
    pushd "%ROOT_DIR%"
    docker compose up -d >nul 2>&1
    popd
)

if not exist "%ROOT_DIR%dist\config.properties" (
    copy /Y "%ROOT_DIR%config.properties.example" "%ROOT_DIR%dist\config.properties" >nul
)

pushd "%ROOT_DIR%dist"
start "" http://localhost:8080
java -cp bermeo-salmenta-2.0.0.jar web.KatalogoWebZerbitzaria
popd
