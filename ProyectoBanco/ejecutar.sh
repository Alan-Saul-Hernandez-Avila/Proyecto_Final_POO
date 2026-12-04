#!/bin/sh
# Ejecuta la aplicacion (primero compilar con ./compilar.sh)
cd "$(dirname "$0")/BancoApp"
java -jar dist/BancoApp.jar
