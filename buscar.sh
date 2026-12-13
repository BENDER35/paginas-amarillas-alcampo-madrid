#!/bin/bash
# Páginas Amarillas de los Alcampo de Madrid — lanzador Linux (Java)
# Uso: ./buscar.sh "Monforte"   |   ./buscar.sh --tipo hipermercado   |   ./buscar.sh --interactivo
set -euo pipefail
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DIR"
if [ ! -f java/AlcampoSearch.class ]; then
  echo "Compilando versión Java…" >&2
  javac -encoding UTF-8 -d java java/AlcampoSearch.java
fi
exec java -cp java AlcampoSearch "$@"
