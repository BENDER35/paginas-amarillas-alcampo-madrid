# Yellow Pages of the Alcampo Stores of Madrid

> Search contact details (address, phone, email, opening hours and map) and the **reference person** — understood as an institutional role — of Alcampo stores in the **Community of Madrid**.
> **Windows (.NET)** and **Linux (Java)** versions, sharing the same database and the same options.

📖 [Español](README.md) · **English** · [Euskara](README.eu.md) · [Asturianu/Bable](README.ast.md) ·
Didactic guide: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md)

---

## What is it?

A console program ("script") that queries a local directory,
[`datos/alcampo_madrid.csv`](datos/alcampo_madrid.csv), with **126 stores**
(64 in the municipality of Madrid and 62 in the rest of the Community:
Alcalá de Henares, Alcobendas, Alcorcón, Fuenlabrada, Getafe, Leganés, Pozuelo…):
3 hypermarkets, 117 supermarkets (including the "Mi Alcampo" ones) and 6 petrol stations.

The data (name, type, address, municipality, postcode, phone — usually
913 68 78 57 —, email `atencioncliente@alcampo.es`, usual opening hours,
coordinates, Google Maps link and page at compraonline.alcampo.es) were taken
from **Alcampo's official store locator** on 13-12-2026. The full, reproducible
procedure is in [`tools/generar_datos.py`](tools/generar_datos.py).

### About the "reference person"

Alcampo's official locator **does not publish personal names** of store
managers, and this program **does not invent any**. The reference person is the
**institutional role** Alcampo does publish as a contact channel: *Atención al
Cliente Alcampo / Dirección de tienda* (in hypermarkets, *Dirección del
hipermercado Alcampo*). Search it with `--persona`, e.g. `--persona "Dirección"`.
If Alcampo ever publishes a name, just edit the `persona_referencia` column of the CSV.

## Requirements

| Version | Platform | You need |
|---|---|---|
| **Java** | Linux (also macOS/Windows) | JDK 17 or newer (`javac` + `java`) |
| **.NET** | Windows (also builds on Linux/macOS) | .NET SDK 10 to build; `windows\publicar.bat` produces a self-contained `.exe` that needs no .NET installed |

No external libraries: only the standard library in both cases.

## Quick use

### Linux — Java

```bash
./buscar.sh "Monforte"                       # searches names/addresses/postcodes/phones…
./buscar.sh "28029"                          # postcode (La Vaguada and P.º de la Dirección)
./buscar.sh --tipo hipermercado              # the 3 hypermarkets of the Community
./buscar.sh "Leganés" --tipo hipermercado    # Alcampo of Parquesur
./buscar.sh "Dirección" --persona            # reference persons/roles
./buscar.sh "Pablo Iglesias" --formato json  # JSON output for scripts
./buscar.sh --listar --location Madrid       # everything in one municipality
./buscar.sh --interactivo                    # question/answer mode (type: salir)
```

With no arguments it prints help. Exit codes: `0` results found, `1` no
results, `2` usage/data error.

### Windows — .NET

```bat
buscar.bat "Monforte"
buscar.bat --tipo hipermercado
buscar.bat "Leganés" --tipo hipermercado --formato json
```

Or compiled (see `windows\compilar.bat`):

```bat
windows\AlcampoSearch\bin\Release\net10.0\AlcampoSearch.exe "Monforte"
```

In PowerShell the equivalent is `.\buscar.bat "Monforte"` or
`dotnet run --project windows\AlcampoSearch -- "Monforte"`.

### Options (identical in Java and .NET)

| Option | Meaning |
|---|---|
| `"<query>"` | Text searched in name, type, municipality, postcode, address, phone, email and id. Case- **and accent-insensitive** (`leganes` finds `Leganés`). |
| `--location <town>` / `-l` | Limit to a municipality (aliases: `--localidad`, `--municipio`). |
| `--tipo <type>` / `-t` | `hipermercado`, `supermercado`, `Mi Alcampo`, `gasolinera`… |
| `--persona` / `-p` | Search the query in the reference person and their role. |
| `--listar` | List everything (combine with `--tipo`/`--location`). |
| `--formato texto\|json\|csv` | Output format (default: text). |
| `--datos <file.csv>` | Use another CSV. The `PAGINAS_AMARILLAS_DATOS` environment variable also works. |
| `--interactivo` / `-i` | Interactive question loop. |
| `--help` / `-h` | Help. |

The database is looked for, in this order: `--datos`, the
`PAGINAS_AMARILLAS_DATOS` variable, `./datos/alcampo_madrid.csv`, next to the
executable/jar and in parent folders (`../datos/…`). That is why the published
`.exe` travels with its copy of `alcampo_madrid.csv`.

## Structure

```
paginas_amarillas_alcampomad/
├── README.md / README.en.md / README.eu.md / README.ast.md   # This document in 4 languages
├── GUIA_DIDACTICA*.md                                        # Step-by-step guide in 4 languages
├── datos/alcampo_madrid.csv                                  # 126 stores (local source)
├── java/AlcampoSearch.java                                   # Java version (Linux)
│   ├── compilar.sh
├── windows/AlcampoSearch/Program.cs                          # .NET version (Windows)
│   ├── AlcampoSearch.csproj
│   ├── compilar.bat  publicar.bat                            # publicar: self-contained win-x64 .exe
├── buscar.sh / buscar.bat                                    # Launchers
├── tests/probar_todo.sh                                      # Automatic test (Java + .NET)
├── tools/generar_datos.py                                    # Regenerates the CSV from Alcampo
├── mirror_sync.sh  systemd/                                  # Automatic GitHub↔GitLab mirror
└── .github/workflows/  .gitlab-ci.yml                        # Cloud mirror + CI
```

## Tests

```bash
./tests/probar_todo.sh     # builds Java and .NET and checks searches, JSON, --persona, exit codes…
```

## Repositories and bidirectional mirror

- GitHub (primary): <https://github.com/BENDER35/paginas-amarillas-alcampo-madrid>
- GitLab (mirror): <https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo-madrid>

The mirror is **bidirectional and automatic** through three reinforcing paths:

1. **In the cloud**: every push on GitHub triggers `mirror-to-gitlab.yml` and
   every push on GitLab triggers the `mirror-a-github` job of `.gitlab-ci.yml`
   (they need the tokens described in the didactic guide).
2. **On your machine**: `mirror_sync.sh` (fetch from both, fast-forward and
   push to both, **no force**; if they diverge it warns and touches nothing).
3. **Automatic on Linux**: user systemd timer in `systemd/` (every 10 min;
   instructions in `GUIA_DIDACTICA.md` §9).

## ZIP release

Every version publishes `paginas-amarillas-alcampo-madrid-vX.Y.Z.zip` on
GitHub Releases (sources + CSV + pre-built Windows `.exe` + Java `.class`/jar +
documentation). On GitLab the tag and release are mirrored as well.

## Licence and trademarks

MIT (see [LICENSE](LICENSE)). Store data: Alcampo's public locator, verified
on 2026-12-13. Alcampo® is a trademark of its owner; this educational project
is not affiliated with Alcampo. If Alcampo changes hours/phones, regenerate
the database with `tools/generar_datos.py`.

---

## Legal notice

- **Unofficial nature:** This is a citizen, information-only initiative, with no affiliation to the administration, body or company whose data are collected here. It is not an official service or processing channel.
- **Accuracy and updates:** The data come from public, official sources where stated, but may contain errors or become outdated without prior notice. Always verify the information at the official source before any official or relevant use.
- **Personal data:** Only public contact data are included (public offices, switchboard/service phone numbers and institutional websites). If you are an affected person and wish to request correction, updating or deletion of your data, please open an issue in this repository or contact the project owner. Processing complies with Regulation (EU) 2016/679 (GDPR) and Spanish Organic Law 3/2018 (LOPDGDD).
- **Intellectual property and reuse:** The code is distributed under the licence stated in `LICENSE`, if any. Third-party data and content belong to their respective owners and must be reused in accordance with the terms published by each source (for example, open data terms or the ODbL licence where applicable).
- **Liability:** The author is not liable for how the information is used, for damage arising from decisions based on it, or for the content of linked sites. Using this project implies acceptance of this notice.
- **Emergencies and submitting CVs:** Do not use the phone numbers, email addresses or postal addresses in this directory for emergencies or to send your CV to the human resources department of any body or company listed here. In an emergency call 112 or contact the relevant official service directly, and to submit your CV use only the official employment channels of each body or company. This project is only an information directory and is not an official channel for assistance, processing or staff recruitment.

<!-- email-linkedin-v1.1.0 -->
## Search by email and LinkedIn (v1.1.0, 2026-12-13)

Every database in this series supports searching by email address and by LinkedIn account. Common dependency-free tool:

```bash
python3 buscar_contactos.py --email text
python3 buscar_contactos.py --linkedin company
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

The `email_verificacion` column shows each email's status (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) and the `linkedin` column holds the verified corporate page when one exists. Per-repository detail: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
