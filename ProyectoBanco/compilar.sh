#!/bin/sh
# Compila la libreria y la aplicacion y crea los .jar en las carpetas dist (Linux / macOS).
set -e
cd "$(dirname "$0")"

# 1) Libreria MotorAmortizacion -> MotorAmortizacion/dist/MotorAmortizacion.jar
rm -rf MotorAmortizacion/build MotorAmortizacion/dist
mkdir -p MotorAmortizacion/build/classes MotorAmortizacion/dist
javac --release 11 -encoding UTF-8 -d MotorAmortizacion/build/classes $(find MotorAmortizacion/src -name "*.java")
jar cf MotorAmortizacion/dist/MotorAmortizacion.jar -C MotorAmortizacion/build/classes .

# 2) Aplicacion BancoApp -> BancoApp/dist/BancoApp.jar (ejecutable) y BancoApp/dist/lib/MotorAmortizacion.jar
rm -rf BancoApp/build BancoApp/dist
mkdir -p BancoApp/build/classes BancoApp/dist/lib
cp MotorAmortizacion/dist/MotorAmortizacion.jar BancoApp/dist/lib/
javac --release 11 -encoding UTF-8 -cp MotorAmortizacion/dist/MotorAmortizacion.jar -d BancoApp/build/classes $(find BancoApp/src -name "*.java")
printf 'Manifest-Version: 1.0\nMain-Class: banco.Main\nClass-Path: lib/MotorAmortizacion.jar\n' > BancoApp/build/manifest.txt
jar cfm BancoApp/dist/BancoApp.jar BancoApp/build/manifest.txt -C BancoApp/build/classes .

echo "Listo. Ejecuta ./ejecutar.sh"
