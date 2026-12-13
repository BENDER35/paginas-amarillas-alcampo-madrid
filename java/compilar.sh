#!/bin/bash
# Compila la versión Java (Linux) y genera un .jar ejecutable. Requiere JDK 17 o superior (usa records).
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
javac -encoding UTF-8 -d "$DIR" "$DIR/AlcampoSearch.java"
# OJO: el jar debe incluir también la clase interna del record (AlcampoSearch$Contacto).
jar --create --file "$DIR/AlcampoSearch.jar" --main-class AlcampoSearch \
    -C "$DIR" AlcampoSearch.class \
    -C "$DIR" 'AlcampoSearch$Contacto.class'
echo "Compilado: java/AlcampoSearch.class y java/AlcampoSearch.jar"
echo "Pruebas:   java -cp java AlcampoSearch \"Monforte\"   |   java -jar java/AlcampoSearch.jar \"Monforte\""
