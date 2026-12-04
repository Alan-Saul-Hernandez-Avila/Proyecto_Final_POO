@echo off
REM Compila la libreria y la aplicacion y crea los .jar en las carpetas dist (Windows).
cd /d "%~dp0"

if exist MotorAmortizacion\build rmdir /s /q MotorAmortizacion\build
if exist MotorAmortizacion\dist rmdir /s /q MotorAmortizacion\dist
mkdir MotorAmortizacion\build\classes
mkdir MotorAmortizacion\dist
javac --release 11 -encoding UTF-8 -d MotorAmortizacion\build\classes MotorAmortizacion\src\amortizacion\*.java || goto error
jar cf MotorAmortizacion\dist\MotorAmortizacion.jar -C MotorAmortizacion\build\classes . || goto error

if exist BancoApp\build rmdir /s /q BancoApp\build
if exist BancoApp\dist rmdir /s /q BancoApp\dist
mkdir BancoApp\build\classes
mkdir BancoApp\dist\lib
copy /y MotorAmortizacion\dist\MotorAmortizacion.jar BancoApp\dist\lib\ >nul
javac --release 11 -encoding UTF-8 -cp MotorAmortizacion\dist\MotorAmortizacion.jar -d BancoApp\build\classes BancoApp\src\banco\*.java BancoApp\src\banco\modelo\*.java BancoApp\src\banco\datos\*.java BancoApp\src\banco\controlador\*.java BancoApp\src\banco\vista\*.java || goto error
(echo Manifest-Version: 1.0& echo Main-Class: banco.Main& echo Class-Path: lib/MotorAmortizacion.jar) > BancoApp\build\manifest.txt
jar cfm BancoApp\dist\BancoApp.jar BancoApp\build\manifest.txt -C BancoApp\build\classes . || goto error

echo Listo. Ejecuta ejecutar.bat
goto fin
:error
echo Hubo un error al compilar.
:fin
pause
