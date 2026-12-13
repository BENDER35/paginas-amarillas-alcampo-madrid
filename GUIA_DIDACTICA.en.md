# Didactic guide — Yellow Pages of the Alcampo Stores of Madrid

*Learn by doing: every section can be followed at a computer with a terminal.
Estimated time: 45–60 minutes. Languages: [ES](GUIA_DIDACTICA.md) · EN · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md).*

## 1. The idea in one sentence

A store directory is, deep down, a table: rows = stores, columns = data (name,
address, phone…). This program is a "search engine" for that table, written
**twice** (Java and .NET) to learn that the same problem is solved the same way
in different languages.

## 2. Prepare the ground

```bash
# Linux: check Java and .NET
java -version            # must say 17 or newer
javac -version
dotnet --version         # for the Windows version (you can also build it on Linux)

cd paginas_amarillas_alcampomad
ls                       # README.md  datos/  java/  windows/  buscar.sh …
```

On Windows (PowerShell/CMD) the equivalents are `java -version`, `dotnet --version` and `dir`.

## 3. Run your first search (Java/Linux)

```bash
./buscar.sh "Monforte"
```

What happened? `buscar.sh` compiles if needed (`javac`) and runs
`java -cp java AlcampoSearch "Monforte"` **from the project root**, so the
program finds `datos/alcampo_madrid.csv`. The output shows store, municipality,
address, phone, email, opening hours, reference person and map.

Also try:

```bash
./buscar.sh "28029"                 # by postcode
./buscar.sh --tipo hipermercado     # hypermarkets only
./buscar.sh "leganes"               # without accent: it still finds Leganés
```

> 💡 **Concept — normalisation:** the program lower-cases the text and removes
> accents (with `Normalizer` in Java and `String.Normalize(FormD)` in .NET)
> before comparing. That is why `LEGÁNÉS`, `Leganes` and `leganés` are the same search.

## 4. The options, one by one

```bash
./buscar.sh "Madrid" --location Madrid --tipo supermercado   # combine filters
./buscar.sh "Dirección" --persona                            # search in person/role
./buscar.sh --listar --formato csv | head                    # everything, as CSV
./buscar.sh "Pablo Iglesias" --formato json                  # JSON for other programs
./buscar.sh --interactivo                                    # question loop; type: salir
```

- `--location` filters by municipality; `--tipo`, by store type.
- `--persona` looks at the query in `persona_referencia` + `rol`.
- `--formato json|csv` lets you chain the program with others (`… | python3 -m json.tool`).
- `--datos other.csv` lets you use **your own** directory with the same structure.
- `--help` prints the built-in help.

### Exit codes (important for scripts!)

```bash
./buscar.sh "Monforte" >/dev/null; echo $?   # 0 → there are results
./buscar.sh "zzz"        >/dev/null; echo $?   # 1 → no results
./buscar.sh --bad-option;               echo $?   # 2 → usage/data error
```

A "well-mannered" program tells the calling script this way. That is why
searches with no results exit with `1` instead of pretending success.

## 5. Look at the code (no fear)

| File | What it does |
|---|---|
| `java/AlcampoSearch.java` | `main` reads the arguments; `cargarDatos` reads the CSV; `filtrar`/`buscarPorPersona` search; `imprimir*` print. A `record Contacto` = one row. |
| `windows/AlcampoSearch/Program.cs` | The same, in C#: `record Contacto`, `Main` returns the exit code. |
| `datos/alcampo_madrid.csv` | The table. Open it in an editor: quotes protect the commas in addresses (`"Avenida de Monforte de Lemos, 36, CC La Vaguada"`). |
| `tools/generar_datos.py` | The data "miner": queries Alcampo's official locator and writes the CSV. |

Practice ideas (in order):

1. Add an invented row at the end of the CSV (a store in your neighbourhood) and search for it.
2. Change `persona_referencia` of a row to a contact name you have (in your
   local copy) and check that `--persona` finds it.
3. In Java, change the help message and recompile with `java/compilar.sh`.
4. In .NET, change the title and recompile with `windows/compilar.bat`.

## 6. Windows version (.NET)

```bat
buscar.bat "Monforte"
windows\compilar.bat                 :: generates bin\Release\net10.0\AlcampoSearch.exe
windows\publicar.bat                 :: single self-contained .exe (win-x64) in windows\publish\win-x64\
```

The `.csproj` copies `alcampo_madrid.csv` next to the executable
(`CopyToOutputDirectory`), and the program also looks in `..\datos\` and in
`--datos`. That is why it works both with `dotnet run` and with the loose
`.exe` as long as the CSV travels with it.

## 7. Automatic test

```bash
./tests/probar_todo.sh
```

It builds both versions and checks: search by address and postcode, filter by
type, well-formed JSON (validated with `python3`), `--persona`, interactive
mode and the `0/1` exit codes. If something fails, the test says so and exits
with `1` — use it after every change, as in any serious project.

## 8. Where does the data come from? (and what it does NOT contain)

Every row came from Alcampo's official locator (Woosmap) on 2026-12-13: name,
type, address, postcode, phone (usually the central 913 68 78 57 /
atencioncliente@alcampo.es), opening hours, coordinates and map. **It contains
no personal names** because Alcampo does not publish any: the "reference
person" is the role (management/customer service). Inventing names would look
complete but would be false — in a real directory that is worse than not
having the datum. To regenerate: `python3 tools/generar_datos.py`.

## 9. GitHub ↔ GitLab mirror (bidirectional and automatic)

Three safety nets, so a commit made anywhere reaches the other side:

1. **Cloud**: push on GitHub → Action `mirror-to-gitlab.yml`; push on GitLab →
   job `mirror-a-github`. They need a token with write permission on the other
   service (secret `GITLAB_TOKEN` on GitHub; masked variable
   `GITHUB_MIRROR_TOKEN` on GitLab). Without a token, the workflow warns and breaks nothing.
2. **Your local clone**: `./mirror_sync.sh` fetches both, fast-forwards and
   pushes to both **without force**. If they diverge, it stops and explains.
   `./mirror_sync.sh --dry-run` shows what it would do without touching anything.
3. **Automatic on Linux** (user systemd timer, every 10 min):

```bash
mkdir -p ~/.config/systemd/user
cp systemd/paginas-amarillas-alcampo-mirror.* ~/.config/systemd/user/
systemctl --user daemon-reload
systemctl --user enable --now paginas-amarillas-alcampo-mirror.timer
systemctl --user list-timers | grep paginas   # check
```

> ⚠️ Golden rule of the mirror: work on **one** branch (`main`) and never
> force-push on either side; the script refuses to trample work.

## 10. Final exercise (with a checkable answer)

> "Find the hypermarket of the Community of Madrid whose published phone
> differs from 913 68 78 57… or confirm that none exists in these data."

Hint: `./buscar.sh --tipo hipermercado --formato csv` and look at the `telefono`
column. (In the 2026-12-13 data all three hypermarkets publish the central
913 68 78 57; own phones appear on some supermarkets, e.g. Getafe Centro 916 82 10 12.)

## 11. Frequent problems

| Symptom | Likely cause / fix |
|---|---|
| "No se encuentra alcampo_madrid.csv" | Run from the project root or use `--datos datos/alcampo_madrid.csv`. |
| `javac: command not found` | Install a JDK 17+ (e.g. `sudo apt install default-jdk`). |
| .NET cannot find runtime 8 | This project targets `net10.0`; use SDK 10 or the self-contained publish from `publicar.bat`. |
| Accent-less search finds nothing | Check you are using the latest build (`./tests/probar_todo.sh`). |
| Mirror says "divergence" | Merge the branches by hand (`git merge`) and run `mirror_sync.sh` again. |

## 12. To go further

- Export to a simple HTML page from `--formato json`.
- Schedule on Windows: programme `mirror_sync.sh` with Task Scheduler (Git Bash version) or create an equivalent task with `git pull/push`.
