@echo off
rem Lanzador del Sistema de Facturacion.
rem Se ejecuta desde la carpeta del .bat para que la carpeta "datos" quede junto al JAR.
cd /d "%~dp0"
start "" javaw -jar "Facturacion.jar"
