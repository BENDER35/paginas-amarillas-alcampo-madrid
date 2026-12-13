# Guía didáctica — Páxines Amarilles de los Alcampo de Madrid

*P'aprender faciendo: cada seición puede siguise nun ordenador con terminal.
Tiempu envaloráu: 45–60 minutos. Llingües: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · AST.*

## 1. La idea nuna frase

Un direutoriu de tiendes ye, nel fondu, una tabla: files = tiendes,
columnes = datos (nome, direición, teléfonu…). Esti programa ye un
«buscador» d'esa tabla, escritu **dos veces** (Java y .NET) pa aprender que
el mesmu problema resuélvese igual en llinguaxes distintos.

## 2. Prepara'l terrén

```bash
java -version            # tien que salir 17 o superior
javac -version
dotnet --version         # pa la versión Windows (puedes compilala tamién en Linux)

cd paginas_amarillas_alcampomad
ls                       # README.md  datos/  java/  windows/  buscar.sh …
```

En Windows (PowerShell/CMD) l'equivalente ye `java -version`, `dotnet --version` y `dir`.

## 3. Executa la to primer búsqueda (Java/Linux)

```bash
./buscar.sh "Monforte"
```

¿Qué pasó? `buscar.sh` compila si ye menester (`javac`) y executa
`java -cp java AlcampoSearch "Monforte"` **dende la raíz del proyeutu**, asin
el programa atopa `datos/alcampo_madrid.csv`. La salida amuesa tienda,
conceyu, direición, teléfonu, corréu, horariu, persona de referencia y mapa.

Prueba tamién:

```bash
./buscar.sh "28029"                 # por códigu postal
./buscar.sh --tipo hipermercado     # solo hipermercaos
./buscar.sh "leganes"               # ensin acentu: tamién atopa Leganés
```

> 💡 **Conceptu — normalización:** el programa pasa'l testu a minúscules y
> quita les tildes (con `Normalizer` en Java y `String.Normalize(FormD)` en
> .NET) enantes de comparar. Por eso `LEGÁNÉS`, `Leganes` y `leganés` son la
> mesma búsqueda.

## 4. Les opciones, una a una

```bash
./buscar.sh "Madrid" --location Madrid --tipo supermercado   # combina filtres
./buscar.sh "Dirección" --persona                            # busca en persona/rol
./buscar.sh --listar --formato csv | head                    # too, en CSV
./buscar.sh "Pablo Iglesias" --formato json                  # JSON pa otros programes
./buscar.sh --interactivo                                    # bucle de preguntes; escribe: salir
```

- `--location` filtra por conceyu; `--tipo`, por tipu de tienda.
- `--persona` mira la consulta en `persona_referencia` + `rol`.
- `--formato json|csv` permite encadenar el programa con otros (`… | python3 -m json.tool`).
- `--datos otra.csv` permite usar **el to propiu** direutoriu cola mesma estructura.
- `--help` imprime l'ayuda integrada.

### Los códigos de salida (¡importante pa scripts!)

```bash
./buscar.sh "Monforte" >/dev/null; echo $?   # 0 → hai resultáu
./buscar.sh "zzz"        >/dev/null; echo $?   # 1 → ensin resultáu
./buscar.sh --opcion-mala;              echo $?   # 2 → error d'usu/datos
```

Un programa «bien educáu» avisa asina al script que lu llama. Por eso les
búsquedes ensin resultáu salen con `1` en cuenta de fingir ésitu.

## 5. Mira'l códigu (ensin mieu)

| Ficheru | Qué fai |
|---|---|
| `java/AlcampoSearch.java` | `main` lle los argumentos; `cargarDatos` lle'l CSV; `filtrar`/`buscarPorPersona` busquen; `imprimir*` amuesen. Un `record Contacto` = una fila. |
| `windows/AlcampoSearch/Program.cs` | Lo mesmu, en C#: `record Contacto`, `Main` devuelve'l códigu de salida. |
| `datos/alcampo_madrid.csv` | La tabla. Ábrela con un editor: les comines protexen les comes de les direiciones (`"Avenida de Monforte de Lemos, 36, CC La Vaguada"`). |
| `tools/generar_datos.py` | El «minerador» de datos: consulta'l localizador oficial y escribe'l CSV. |

Idees pa practicar (n'or):

1. Añade una fila inventada al final del CSV (una tienda del to barriu) y búscala.
2. Camuda `persona_referencia` d'una fila pol nome d'un contautu que tengas
   (na to copia llocal) y comprueba que `--persona` lu atopa.
3. En Java, camuda'l mensaxe d'ayuda y recompila con `java/compilar.sh`.
4. En .NET, camuda'l títulu y recompila con `windows/compilar.bat`.

## 6. Versión Windows (.NET)

```bat
buscar.bat "Monforte"
windows\compilar.bat                 :: xenera bin\Release\net10.0\AlcampoSearch.exe
windows\publicar.bat                 :: .exe únicu y autoconteníu (win-x64) en windows\publish\win-x64\
```

El `.csproj` copia `alcampo_madrid.csv` xunto al executables
(`CopyToOutputDirectory`), y el programa tamién busca en `..\datos\` y en
`--datos`. Por eso funciona tanto con `dotnet run` como col `.exe` sueltu
siempres que'l CSV lu acompañe.

## 7. Prueba automática

```bash
./tests/probar_todo.sh
```

Compila dambes versiones y comprueba: búsqueda por direición y CP, filtru por
tipu, JSON bien formáu (valídalu con `python3`), `--persona`, mou
interactivu y los códigos de salida `0/1`. Si daqué falla, la prueba lu diz
y sale con códigu `1` — úsala tres cada cambiu, como en cualquier proyeutu seriu.

## 8. ¿De dónde salen los datos? (y qué NON contienen)

Cada fila salió del localizador oficial d'Alcampo (Woosmap) el 2026-12-13:
nome, tipu, direición, CP, teléfonu (na mayoría, la central 913 68 78 57 /
atencioncliente@alcampo.es), horariu, coordenaes y mapa. **Nun contién nomes
personales** porque Alcampo nun los publica: la «persona de referencia» ye'l
rol (direición/atención al cliente). Inventar nomes paecería completu, pero
sería falsu — nun direutoriu real eso ye peor que nun tener el datu.
Pa rexenerar: `python3 tools/generar_datos.py`.

## 9. Mirror GitHub ↔ GitLab (bidireicional y automáticu)

Tres redes de seguridá, pa que un commit fechu en cualquier sitiu llegue al otru:

1. **Na nube**: push en GitHub → Action `mirror-to-gitlab.yml`; push en GitLab →
   trabayu `mirror-a-github`. Precisen un token con permisu d'escritura nel
   otru serviciu (secretu `GITLAB_TOKEN` en GitHub; variable enmascarada
   `GITHUB_MIRROR_TOKEN` en GitLab). Ensin token, el workflow avisa y nun rompe nada.
2. **El to clon llocal**: `./mirror_sync.sh` fai `fetch` d'ambos, fast-forwards
   y empuja a dambos **ensin force**. Si diverxen, párase y explícalo.
   `./mirror_sync.sh --dry-run` amuesa qué fadría ensin tocar nada.
3. **Automáticu en Linux** (timer systemd d'usuariu, cada 10 min):

```bash
mkdir -p ~/.config/systemd/user
cp systemd/paginas-amarillas-alcampo-mirror.* ~/.config/systemd/user/
systemctl --user daemon-reload
systemctl --user enable --now paginas-amarillas-alcampo-mirror.timer
systemctl --user list-timers | grep paginas   # comprobar
```

> ⚠️ Regla d'oru del mirror: trabaya nuna **única** rama (`main`) y nun faigas
> force-push en nengún de los dos llaos; el script niégase a pisar trabayu.

## 10. Exerciciu final (con solución que puedes comprobar)

> «Atopa l'hipermercaú de la Comunidá de Madrid que'l so teléfonu publicáu
> seya distintu de 913 68 78 57… o confirma que nun esiste con estos datos».

Pista: `./buscar.sh --tipo hipermercado --formato csv` y mira la columna
`telefono`. (Nos datos del 2026-12-13 los trés hipermercaos publiquen la
central 913 68 78 57; los teléfonos propios apaecen en dalgunos supermercaos,
p. ex. Getafe Centro 916 82 10 12.)

## 11. Problemes frecuentes

| Síntoma | Causa probable / arreglu |
|---|---|
| «No se encuentra alcampo_madrid.csv» | Executa dende la raíz del proyeutu o usa `--datos datos/alcampo_madrid.csv`. |
| `javac: command not found` | Instala un JDK 17+ (p. ex. `sudo apt install default-jdk`). |
| .NET nun atopa'l runtime 8 | Esti proyeutu apunta a `net10.0`; usa'l SDK 10 o la publicación autoconteníu de `publicar.bat`. |
| Búsqueda ensin acentos nun atopa nada | Revisa que uses la última versión compilada (`./tests/probar_todo.sh`). |
| Mirror diz «diverxencia» | Xune les rames a mano (`git merge`) y vuelve llanzar `mirror_sync.sh`. |

## 12. Pa siguir

- Exporta a una páxina HTML sencilla dende `--formato json`.
- Programa en Windows: programa `mirror_sync.sh` col *Programador de tareas* (versión Git Bash) o crea una xera equivalente con `git pull/push`.

> Nota: "bable" es el nombre tradicional asturiano de este mismo texto (fichero .bs = .ast).
