@echo off
title Inventario POS Web (Puerto 3001)
cd /d "%~dp0"

echo ========================================================
echo Iniciando Inventario POS Web en http://localhost:3001
echo ========================================================
node server.js
pause
