@echo off
setlocal
set JAR_PATH=%~dp0dist\bermeo-salmenta-2.0.0.jar
if not exist "%JAR_PATH%" (
    echo JAR fitxategia ez da aurkitu. Lehenik konpilatzen...
    call "%~dp0build.bat"
    if %errorlevel% neq 0 exit /b %errorlevel%
)
if not exist "%~dp0dist\config.properties" (
    copy /Y "%~dp0dist\config.properties.example" "%~dp0dist\config.properties" >nul
)
pushd "%~dp0dist"
start "" javaw -jar bermeo-salmenta-2.0.0.jar
popd
