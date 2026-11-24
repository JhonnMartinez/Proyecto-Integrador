@echo off
rem ==================================================================
rem  VetCare - genera la version portatil y el instalador para Windows
rem  Uso: doble clic sobre este archivo, o en la terminal de IntelliJ:
rem       cd vetcare
rem       empaquetar.bat
rem ==================================================================
setlocal
cd /d "%~dp0"

rem Ruta del JDK 23 (la misma que usa IntelliJ). Si la deja vacia se usa JAVA_HOME.
set "JDK=C:\Program Files\Java\jdk-23"
if "%JDK%"=="" set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\jpackage.exe" (
    echo [ERROR] No se encontro jpackage.exe en "%JDK%\bin".
    echo Abra empaquetar.bat y escriba la ruta de su JDK en la linea  set "JDK=..."
    pause
    exit /b 1
)
set "JAVA_HOME=%JDK%"

echo [1/4] Compilando VetCare con Maven...
call mvnw.cmd -q -B clean package -DskipTests
if errorlevel 1 (
    echo [ERROR] Fallo la compilacion.
    pause
    exit /b 1
)

set OPCIONES=--name VetCare --app-version 1.0.0 --vendor "Clinica Veterinaria Los Almendogs" --description "Sistema de gestion de la clinica veterinaria" --icon empaquetado\vetcare.ico --input target\libs --main-jar vetcare.jar --main-class co.edu.uniajc.vetcare.Launcher --dest target\dist

echo [2/4] Creando la version portatil (carpeta con VetCare.exe)...
"%JDK%\bin\jpackage.exe" --type app-image %OPCIONES%
if errorlevel 1 (
    echo [ERROR] Fallo jpackage al crear la version portatil.
    pause
    exit /b 1
)
copy /y src\main\resources\db.properties target\dist\VetCare\ >nul

echo [3/4] Comprimiendo VetCare-portable.zip...
powershell -NoProfile -Command "Compress-Archive -Path 'target\dist\VetCare' -DestinationPath 'target\dist\VetCare-portable.zip' -Force"

echo [4/4] Creando el instalador VetCare-1.0.0.exe (necesita WiX Toolset)...
"%JDK%\bin\jpackage.exe" --type exe %OPCIONES% --win-shortcut --win-menu --win-menu-group VetCare --win-per-user-install --win-dir-chooser --win-upgrade-uuid 6e7b03c4-20dc-427c-8a74-ee41ad5a4d0c
if errorlevel 1 (
    echo.
    echo [AVISO] No se pudo crear el instalador. Lo mas probable es que falte WiX Toolset.
    echo         La version portatil si quedo lista en target\dist.
)

echo.
echo Listo. Revise la carpeta target\dist
explorer target\dist
pause