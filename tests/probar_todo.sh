#!/bin/bash
# Prueba de funcionamiento: versión Java (Linux) y versión .NET (Windows, compilable también en Linux).
# Sale con código 0 solo si TODAS las comprobaciones pasan.
set -uo pipefail   # sin -e: queremos seguir contando fallos aunque uno falle
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$DIR"
FALLOS=0

comprobar() { # nombre, condicion(0 ok)
  if [ "$2" -eq 0 ]; then echo "  OK   $1"; else echo "  FALLO $1"; FALLOS=$((FALLOS+1)); fi
}

echo "== JAVA (Linux) =="
javac -encoding UTF-8 -d java java/AlcampoSearch.java 2>&1 >/dev/null
comprobar "javac compila sin errores" $?

SAL=$(java -cp java AlcampoSearch "Monforte" 2>&1); COD=$?
echo "$SAL" >/dev/null
comprobar "busqueda por direccion 'Monforte' (exit 0)" $([ $COD -eq 0 ]; echo $?)
echo "$SAL" | grep -q "CC La Vaguada"; comprobar "encuentra CC La Vaguada 28029" $?
echo "$SAL" | grep -q "913 68 78 57"; comprobar "muestra telefono oficial" $?
echo "$SAL" | grep -q "atencioncliente@alcampo.es"; comprobar "muestra email oficial" $?

SAL=$(java -cp java AlcampoSearch --tipo hipermercado 2>&1); COD=$?
comprobar "--tipo hipermercado (exit 0)" $([ $COD -eq 0 ]; echo $?)
echo "$SAL" | grep -q "Parquesur"; comprobar "hipermercado de Leganes/Parquesur" $?
echo "$SAL" | grep -q "Pablo Iglesias, 17"; comprobar "hipermercado de Fuenlabrada" $?

SAL=$(java -cp java AlcampoSearch "leganes" --tipo hipermercado --formato json 2>&1); COD=$?
comprobar "busqueda sin acentos + tipo + json (exit 0)" $([ $COD -eq 0 ]; echo $?)
echo "$SAL" | grep -q '"municipio":"Leganés"'; comprobar "JSON valido con Leganes" $?
echo "$SAL" | python3 -c "import json,sys; d=json.load(sys.stdin); assert len(d)==1 and d[0]['tipo']=='hipermercado'" 2>/dev/null
comprobar "JSON parseable, 1 hipermercado" $?

SAL=$(java -cp java AlcampoSearch "28029" 2>&1); COD=$?
comprobar "busqueda por CP 28029 (exit 0)" $([ $COD -eq 0 ]; echo $?)
echo "$SAL" | grep -q "Resultados.*: 3"; comprobar "CP 28029 devuelve 3 tiendas (Vaguada, Pº Dirección, Paseo de la Castellana)" $?

SAL=$(java -cp java AlcampoSearch "Dirección" --persona 2>&1)
case "$SAL" in *"Persona de referencia:"*"Dirección de tienda"*) comprobar "--persona Direccion lista personas/roles" 0;; *) comprobar "--persona Direccion lista personas/roles" 1;; esac

SAL=$(java -cp java AlcampoSearch "zzz-inexistente" 2>&1); COD=$?
comprobar "sin resultados sale con codigo 1" $([ $COD -eq 1 ]; echo $?)

SAL=$(printf 'Eloisa\nsalir\n' | java -cp java AlcampoSearch --interactivo 2>&1)
echo "$SAL" | grep -qi "resultados"; comprobar "modo interactivo responde" $?

SAL=$(java -cp java AlcampoSearch --listar --formato csv 2>&1)
FILAS=$(echo "$SAL" | wc -l)
comprobar "listar csv (>=100 filas de datos: $FILAS lineas)" $([ "$FILAS" -ge 100 ]; echo $?)

echo "== .NET (Windows) =="
dotnet build windows/AlcampoSearch/AlcampoSearch.csproj -c Release -v q --nologo >/tmp/opencode/dotnet_build.log 2>&1
comprobar "dotnet build sin errores (ver /tmp/opencode/dotnet_build.log)" $?
SAL=$(dotnet windows/AlcampoSearch/bin/Release/net10.0/AlcampoSearch.dll "Monforte" 2>&1); COD=$?
comprobar "dotnet busqueda 'Monforte' (exit 0)" $([ $COD -eq 0 ]; echo $?)
echo "$SAL" | grep -q "CC La Vaguada"; comprobar "dotnet encuentra CC La Vaguada" $?

SAL=$(dotnet windows/AlcampoSearch/bin/Release/net10.0/AlcampoSearch.dll --tipo hipermercado --formato json 2>&1)
echo "$SAL" | python3 -c "import json,sys; d=json.load(sys.stdin); assert len(d)==3 and all(x['tipo']=='hipermercado' for x in d)" 2>/dev/null
comprobar "dotnet json: 3 hipermercados" $?

SAL=$(dotnet windows/AlcampoSearch/bin/Release/net10.0/AlcampoSearch.dll "Leganes" --persona 2>&1); COD=$?
comprobar "dotnet --persona sin coincidencia sale 1" $([ $COD -eq 1 ]; echo $?)

echo
if [ $FALLOS -eq 0 ]; then echo "RESULTADO: TODAS LAS PRUEBAS PASAN"; exit 0
else echo "RESULTADO: $FALLOS prueba(s) fallan"; exit 1; fi
