@echo off
rem ==================================================================
rem  VetCare - prepara la base de datos en un PC con Oracle Database Free
rem  1. Crea el usuario VETCARE (contrasena VetCare2026)
rem  2. Crea las tablas, secuencias y triggers
rem  3. Carga los roles y el usuario admin
rem  Uso: doble clic sobre este archivo (debe estar junto a los .sql)
rem ==================================================================
setlocal
cd /d "%~dp0"
rem Para que las tildes de los .sql se guarden bien
set NLS_LANG=SPANISH_COLOMBIA.AL32UTF8
set "BD=localhost:1521/FREEPDB1"

where sqlplus >nul 2>nul
if errorlevel 1 (
    echo [ERROR] No se encontro sqlplus. Instale Oracle Database Free primero
    echo         y vuelva a abrir este archivo.
    pause
    exit /b 1
)

echo Escriba la contrasena que le puso a SYSTEM al instalar Oracle:
set /p "SYSPWD=> "

echo.
echo [1/3] Creando el usuario VETCARE...
sqlplus -S -L "system/%SYSPWD%@%BD%" @00_crear_usuario.sql
if errorlevel 1 (
    echo [ERROR] No se pudo crear el usuario. Revise la contrasena de SYSTEM,
    echo         que Oracle este encendido, o si el usuario VETCARE ya existe.
    pause
    exit /b 1
)

echo [2/3] Creando las tablas...
(echo @01_create_tables.sql& echo exit) | sqlplus -S -L "vetcare/VetCare2026@%BD%" > instalar_bd.log
if errorlevel 1 (
    echo [ERROR] Fallo la creacion de las tablas. Revise instalar_bd.log
    pause
    exit /b 1
)

echo [3/3] Cargando los datos iniciales...
(echo @02_datos_iniciales.sql& echo exit) | sqlplus -S -L "vetcare/VetCare2026@%BD%" >> instalar_bd.log

findstr /c:"ORA-" instalar_bd.log >nul
if not errorlevel 1 (
    echo [AVISO] Hubo errores. Revise instalar_bd.log
) else (
    echo.
    echo Listo. Ya puede abrir VetCare.exe e ingresar con  admin / Adminvetcare
)
pause
