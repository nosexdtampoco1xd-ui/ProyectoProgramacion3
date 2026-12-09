@echo off
title Inventario API (Spring Boot - Puerto 8081)
cd /d "%~dp0"

REM Si JAVA_HOME apunta a una ruta invalida o a Java 8 (incompatible con Spring Boot 3), reiniciarlo
if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME="
)
if defined JAVA_HOME (
    echo "%JAVA_HOME%" | findstr /C:"1.8" >nul && set "JAVA_HOME="
)

REM Detectar automaticamente la instalacion de Java (JDK 17+)
if not defined JAVA_HOME (
    if exist "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.1"
)
if not defined JAVA_HOME (
    for /d %%D in ("C:\Program Files\Java\jdk-*") do (
        if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
    )
)
if not defined JAVA_HOME (
    for /d %%D in ("C:\Program Files\Java\latest\jdk-*") do (
        if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
    )
)
if not defined JAVA_HOME (
    for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-*") do (
        if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
    )
)
if not defined JAVA_HOME (
    if exist "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.0.1\jbr\bin\java.exe" set "JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.0.1\jbr"
    if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
)

if not defined JAVA_HOME (
    echo [ERROR] No se pudo detectar una instalacion de Java JDK compatible.
    pause
    exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ========================================================
echo JAVA_HOME detectado: %JAVA_HOME%
echo Iniciando Inventario API (Spring Boot 3 en puerto 8081)
echo Swagger UI: http://localhost:8081/swagger-ui.html
echo ========================================================
call mvnw.cmd spring-boot:run
pause
