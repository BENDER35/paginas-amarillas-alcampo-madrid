# Guía didáctica — Páginas Amarillas de los Alcampo de Madrid

*Para aprender haciendo: cada sección se puede seguir en el ordenador con una
terminal. Tiempo estimado: 45–60 minutos. Idiomas: ES · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md).*

## 1. La idea en una frase

Un directorio de tiendas es, en el fondo, una tabla: filas = tiendas,
columnas = datos (nombre, dirección, teléfono…). Este programa es un
«buscador» de esa tabla, escrito **dos veces** (Java y .NET) para aprender que
el mismo problema se resuelve igual en lenguajes distintos.

## 2. Prepara el terreno

```bash
# Linux: comprueba Java y .NET
java -version            # debe salir 17 o superior
javac -version
dotnet --version         # para la versión Windows (puedes compilarla también en Linux)

cd paginas_amarillas_alcampomad
ls                       # README.md  datos/  java/  windows/  buscar.sh …
```

En Windows (PowerShell/CMD) lo equivalente es `java -version`, `dotnet --version` y `dir`.

## 3. Ejecuta tu primera búsqueda (Java/Linux)

```bash
./buscar.sh "Monforte"
```

¿Qué ha pasado? `buscar.sh` compila si hace falta (`javac`) y ejecuta
`java -cp java AlcampoSearch "Monforte"` **desde la raíz del proyecto**, así el
programa encuentra `datos/alcampo_madrid.csv`. La salida muestra tienda,
municipio, dirección, teléfono, email, horario, persona de referencia y mapa.

Prueba también:

```bash
./buscar.sh "28029"                 # por código postal
./buscar.sh --tipo hipermercado     # solo hipermercados
./buscar.sh "leganes"               # sin acento: también encuentra Leganés
```

> 💡 **Concepto — normalización:** el programa convierte el texto a
> minúsculas y quita las tildes (con `Normalizer` en Java y
> `String.Normalize(FormD)` en .NET) antes de comparar. Por eso
> `LEGÁNÉS`, `Leganes` y `leganés` son la misma búsqueda.

## 4. Las opciones, una a una

```bash
./buscar.sh "Madrid" --location Madrid --tipo supermercado   # combina filtros
./buscar.sh "Dirección" --persona                            # busca en persona/rol
./buscar.sh --listar --formato csv | head                    # todo, en CSV
./buscar.sh "Pablo Iglesias" --formato json                  # JSON para otros programas
./buscar.sh --interactivo                                    # preguntas en bucle; escribe: salir
```

- `--location` filtra por municipio; `--tipo`, por tipo de tienda.
- `--persona` mira la consulta en `persona_referencia` + `rol`.
- `--formato json|csv` permite encadenar el programa con otros (`… | python3 -m json.tool`).
- `--datos otra.csv` permite usar **tu propio** directorio con la misma estructura.
- `--help` imprime la ayuda integrada.

### Los códigos de salida (¡importante para scripts!)

```bash
./buscar.sh "Monforte" >/dev/null; echo $?   # 0 → hay resultados
./buscar.sh "zzz"        >/dev/null; echo $?   # 1 → sin resultados
./buscar.sh --opcion-mal;               echo $?   # 2 → error de uso/datos
```

Un programa «bien educado» avisa así al guión que lo llama. Por eso las
búsquedas sin resultado salen con `1` en vez de fingir éxito.

## 5. Mira el código (sin miedo)

| Fichero | Qué hace |
|---|---|
| `java/AlcampoSearch.java` | `main` lee los argumentos; `cargarDatos` lee el CSV; `filtrar`/`buscarPorPersona` buscan; `imprimir*` muestran. Un `record Contacto` = una fila. |
| `windows/AlcampoSearch/Program.cs` | Lo mismo, en C#: `record Contacto`, `Main` devuelve el código de salida. |
| `datos/alcampo_madrid.csv` | La tabla. Ábrela con un editor: comillas protegen las comas de las direcciones (`"Avenida de Monforte de Lemos, 36, CC La Vaguada"`). |
| `tools/generar_datos.py` | El «minero» de datos: consulta el localizador oficial y escribe el CSV. |

Ideas para practicar (en orden):

1. Añade una fila inventada al final del CSV (una tienda de tu barrio) y búscala.
2. Cambia `persona_referencia` de una fila por el nombre de un contacto que
   tengas (en tu copia local) y comprueba que `--persona` lo encuentra.
3. En Java, cambia el mensaje de ayuda y recompila con `java/compilar.sh`.
4. En .NET, cambia el color/título y recompila con `windows/compilar.bat`.

## 6. Versión Windows (.NET)

```bat
buscar.bat "Monforte"
windows\compilar.bat                 :: genera bin\Release\net10.0\AlcampoSearch.exe
windows\publicar.bat                 :: .exe único y autocontenido (win-x64) en windows\publish\win-x64\
```

El `.csproj` copia `alcampo_madrid.csv` junto al ejecutable
(`CopyToOutputDirectory`), y el programa también busca en `..\datos\` y en
`--datos`. Por eso funciona tanto con `dotnet run` como con el `.exe` suelto
siempre que el CSV lo acompañe.

## 7. Prueba automática

```bash
./tests/probar_todo.sh
```

Compila ambas versiones y comprueba: búsqueda por dirección y CP, filtro por
tipo, JSON bien formado (lo valida con `python3`), `--persona`, modo
interactivo y los códigos de salida `0/1`. Si algo falla, el test lo dice y
sale con código `1` — úsalo tras cada cambio, como en cualquier proyecto serio.

## 8. ¿De dónde salen los datos? (y qué NO contienen)

Cada fila salió del localizador oficial de Alcampo (Woosmap) el 2026-12-13:
nombre, tipo, dirección, CP, teléfono (en la mayoría, la central
913 68 78 57 / atencioncliente@alcampo.es), horario, coordenadas y mapa.
**No contiene nombres personales** porque Alcampo no los publica: la
«persona de referencia» es el rol (dirección/atención al cliente). Inventar
nombres parecería completo, pero sería falso — en un directorio real eso es
peor que no tener el dato. Para regenerar: `python3 tools/generar_datos.py`.

## 9. Mirror GitHub ↔ GitLab (bidireccional y automático)

Tres redes de seguridad, para que un commit hecho en cualquier sitio llegue al otro:

1. **Nube**: push en GitHub → Action `mirror-to-gitlab.yml`; push en GitLab →
   job `mirror-a-github`. Necesitan un token con permiso de escritura en el
   otro servicio (secreto `GITLAB_TOKEN` en GitHub; variable enmascarada
   `GITHUB_MIRROR_TOKEN` en GitLab). Sin token, el workflow avisa y no rompe nada.
2. **Tu clon local**: `./mirror_sync.sh` hace `fetch` de ambos, fast-forwards
   y empuja a ambos **sin force**. Si divergen, se detiene y te lo explica.
   `./mirror_sync.sh --dry-run` enseña qué haría sin tocar nada.
3. **Automático en Linux** (timer systemd de usuario, cada 10 min):

```bash
mkdir -p ~/.config/systemd/user
cp systemd/paginas-amarillas-alcampo-mirror.* ~/.config/systemd/user/
systemctl --user daemon-reload
systemctl --user enable --now paginas-amarillas-alcampo-mirror.timer
systemctl --user list-timers | grep paginas   # comprobar
```

> ⚠️ Regla de oro del mirror: trabaja en **una** rama (`main`) y no hagas
> force-push en ninguno de los dos lados; el script se niega a pisar trabajo.

## 10. Ejercicio final (con solución que puedes comprobar)

> «Encuentra el hipermercado de la Comunidad de Madrid cuyo teléfono
> publicado sea distinto de 913 68 78 57… o confirma que no existe con estos datos».

Pista: `./buscar.sh --tipo hipermercado --formato csv` y mira la columna
`telefono`. (En los datos del 2026-12-13 los tres hipermercados publican la
central 913 68 78 57; los teléfonos propios aparecen en algunos supermercados,
p. ej. Getafe Centro 916 82 10 12.)

## 11. Problemas frecuentes

| Síntoma | Causa probable / arreglo |
|---|---|
| «No se encuentra alcampo_madrid.csv» | Ejecuta desde la raíz del proyecto o usa `--datos datos/alcampo_madrid.csv`. |
| `javac: command not found` | Instala un JDK 17+ (p. ej. `sudo apt install default-jdk`). |
| `.NET` no encuentra el runtime 8 | Este proyecto apunta a `net10.0`; usa el SDK 10 o la publicación autocontenido de `publicar.bat`. |
| Búsqueda sin acentos no encuentra | Revisa que usas la última versión compilada (`./tests/probar_todo.sh`). |
| Mirror dice «divergencia» | Une las ramas a mano (`git merge`) y vuelve a lanzar `mirror_sync.sh`. |

## 12. Para seguir

- Añade `--cp` como alias de buscar por código postal ya cubierto por la consulta libre.
- Exporta a una página HTML sencilla desde `--formato json`.
- Cron/systemd en Windows: programa `mirror_sync.sh` con el *Programador de tareas* (versión Git Bash) o crea una tarea equivalente con `git pull/push`.
