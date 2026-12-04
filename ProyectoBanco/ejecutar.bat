@echo off
REM Ejecuta la aplicacion (primero compilar con compilar.bat)
cd /d "%~dp0BancoApp"
java -jar dist\BancoApp.jar
