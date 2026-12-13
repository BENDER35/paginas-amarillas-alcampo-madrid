#!/bin/bash
# Compila la versión Java (Linux). Requiere JDK 17 o superior (usa records).
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
javac -encoding UTF-8 -d "$DIR" "$DIR/AlcampoSearch.java"
echo "Compilado: java/AlcampoSearch.class"
echo "Prueba:    java -cp java AlcampoSearch \"Monforte\""
