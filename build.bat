@echo off
setlocal
echo === Bermeo Salmenta v2.0.0 - Konpilazioa eta Paketatzea ===
call mvn -f "%~dp0Programazioa\Bermeo_Salmenta\Erronka\pom.xml" clean package
if %errorlevel% neq 0 (
    echo [ERROREA] Konpilazioak edo testek huts egin dute.
    exit /b %errorlevel%
)
if not exist "%~dp0dist" mkdir "%~dp0dist"
copy /Y "%~dp0Programazioa\Bermeo_Salmenta\Erronka\target\bermeo-salmenta-2.0.0.jar" "%~dp0dist\bermeo-salmenta-2.0.0.jar" >nul
copy /Y "%~dp0Programazioa\Bermeo_Salmenta\Erronka\config.properties.example" "%~dp0dist\config.properties.example" >nul
copy /Y "%~dp0salmenta.xml" "%~dp0dist\salmenta.xml" >nul
echo.
echo [OK] Prest! Exekutagarria hemen dago: dist\bermeo-salmenta-2.0.0.jar
echo Abiarazteko exekutatu: run.bat
