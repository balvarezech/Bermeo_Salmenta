@echo off
setlocal EnableDelayedExpansion

set "ROOT_DIR=%~dp0"
set "DO_PAUSE=1"
if /I "%~1"=="--no-pause" set "DO_PAUSE=0"
if "%NO_PAUSE%"=="1" set "DO_PAUSE=0"
set "EXIT_CODE=0"

echo ============================================================================
echo   Bermeo Salmenta v2.0.0 - Hedapen Automatikoa / Despliegue Automatico
echo ============================================================================
echo.

:: 1. Egiaztatu Java / Comprobar Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROREA / ERROR] Java ez da aurkitu PATH-ean / No se encontro Java en PATH.
    echo Instalatu Java 17 edo berriagoa / Instala Java 17 o superior.
    set "EXIT_CODE=1"
    goto :finish
)

:: 2. Konpilatu eta paketatu Maven bidez / Compilar y empaquetar con Maven
where mvn >nul 2>&1
if errorlevel 1 goto :no_maven

echo [1/3] Aplikazioa konpilatzen eta testak exekutatzen...
echo       Compilando aplicacion y ejecutando pruebas...
call mvn -f "%ROOT_DIR%app\pom.xml" clean package
if errorlevel 1 (
    echo.
    echo [ERROREA / ERROR] Konpilazioak edo testek huts egin dute.
    echo                   La compilacion o los tests han fallado.
    set "EXIT_CODE=1"
    goto :finish
)
if not exist "%ROOT_DIR%dist" mkdir "%ROOT_DIR%dist"
copy /Y "%ROOT_DIR%app\target\bermeo-salmenta-2.0.0.jar" "%ROOT_DIR%dist\bermeo-salmenta-2.0.0.jar" >nul
goto :after_build

:no_maven
if exist "%ROOT_DIR%dist\bermeo-salmenta-2.0.0.jar" (
    echo [OHARRA / AVISO] Maven ez dago instalatuta, aurretik dagoen JAR fitxategia erabiliko da.
    echo                  Maven no encontrado, se usara el JAR existente en dist\.
    goto :after_build
)
echo [ERROREA / ERROR] Maven ez dago instalatuta eta ez dago JARrik dist\ karpetan.
echo                   Maven no esta instalado y no existe dist\bermeo-salmenta-2.0.0.jar.
echo Instalatu Maven 3.8+ edo jarri Java 17+ eta Maven PATH-ean.
set "EXIT_CODE=1"
goto :finish

:after_build
if not exist "%ROOT_DIR%dist" mkdir "%ROOT_DIR%dist"
copy /Y "%ROOT_DIR%config.properties.example" "%ROOT_DIR%dist\config.properties.example" >nul
if not exist "%ROOT_DIR%dist\config.properties" (
    copy /Y "%ROOT_DIR%config.properties.example" "%ROOT_DIR%dist\config.properties" >nul
)
echo [OK] dist\bermeo-salmenta-2.0.0.jar prest / listo.
echo.

:: 3. Datu-basea abiarazi / Iniciar Base de Datos
echo [2/3] Datu-basea prestatzen / Preparando base de datos...
docker info >nul 2>&1
if errorlevel 1 goto :no_docker

if not exist "%ROOT_DIR%.env" (
    copy /Y "%ROOT_DIR%.env.example" "%ROOT_DIR%.env" >nul
)
pushd "%ROOT_DIR%"
docker compose up -d
if errorlevel 1 (
    popd
    echo [ERROREA / ERROR] Docker Compose-k huts egin du / Error al iniciar Docker Compose.
    set "EXIT_CODE=1"
    goto :finish
)

echo [3/3] MySQL prest egon arte itxaroten (gehienez 90s)...
echo       Esperando a que MySQL este listo (max 90s)...
set "READY=0"
for /L %%i in (1,1,45) do (
    for /f "delims=" %%s in ('docker inspect -f "{{.State.Health.Status}}" bermeo_mysql_db 2^>nul') do set "DB_STATUS=%%s"
    if /I "!DB_STATUS!"=="healthy" (
        set "READY=1"
        goto :db_ready
    )
    timeout /t 2 /nobreak >nul
)

:db_ready
popd
if "!READY!"=="1" (
    echo [OK] MySQL 8.0 prest eta osasuntsu dago - bermeo_mysql_db.
    echo      MySQL 8.0 listo y saludable - bermeo_mysql_db.
) else (
    echo [OHARRA / AVISO] Edukiontzia abiarazi da baina healthcheck-a ez da oraindik amaitu.
    echo                  Contenedor iniciado; verifica su estado con: docker compose ps
)
goto :summary

:no_docker
echo [OHARRA / AVISO] Docker ez dago martxan edo instalatuta.
echo                  Docker no esta instalado o no esta ejecutandose.
echo.
set "MYSQL_EXE="
where mysql >nul 2>&1 && set "MYSQL_EXE=mysql"
if not defined MYSQL_EXE if exist "C:\xampp\mysql\bin\mysql.exe" set "MYSQL_EXE=C:\xampp\mysql\bin\mysql.exe"
if defined MYSQL_EXE (
    echo [INFO] MySQL lokala aurkitu da: !MYSQL_EXE!
    echo        Datu-basea sortzeko exekutatu / Para crear la BD ejecuta:
    echo        "!MYSQL_EXE!" -u root -p ^< "%ROOT_DIR%db\init_all.sql"
) else (
    echo [INFO] XAMPP / MySQL lokala erabiltzeko:
    echo        Inportatu phpMyAdmin edo MySQL-en fitxategi hau: db\init_all.sql
    echo        Importa en phpMyAdmin o MySQL el archivo: db\init_all.sql
)
echo        Eta behar baduzu, egokitu pasahitza Login pantailako "DB ezarpenak / Config. BD" botoian.

:summary
echo.
echo ============================================================================
echo   HEDAPENA PREST / DESPLIEGUE COMPLETADO
echo   Abiarazteko / Para iniciar la aplicacion: start.bat
echo   Erabiltzaileak / Usuarios: jartetxe/1234 ^| amendi/abcd ^| mgoiko/5678
echo ============================================================================
set "EXIT_CODE=0"

:finish
if "%DO_PAUSE%"=="1" pause
exit /b %EXIT_CODE%
