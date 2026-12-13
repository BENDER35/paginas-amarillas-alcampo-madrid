# Páxines Amarilles de los Alcampo de Madrid

> Buscador de datos de contautu (direición, teléfonu, corréu electrónicu, horariu y mapa) y de la **persona de referencia** —entendida como rol institucional— de les tiendes Alcampo de la **Comunidá de Madrid**.
> Versión pa **Windows en .NET** y versión pa **Linux en Java**, cola mesma base de datos y les mesmes opciones.

📖 [Español](README.md) · [English](README.en.md) · [Euskara](README.eu.md) · **Asturianu/Bable** ·
Guía didáctica: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md)

---

## ¿Qué ye?

Un programa de consola («script») que consulta un direutoriu llocal,
[`datos/alcampo_madrid.csv`](datos/alcampo_madrid.csv), con **126 tiendes**
(64 nel conceyu de Madrid y 62 nel restu de la Comunidá: Alcalá de Henares,
Alcobendas, Alcorcón, Fuenlabrada, Getafe, Leganés, Pozuelo…):
3 hipermercaos, 117 supermercos (incluyíos los «Mi Alcampo») y 6 gasolineres.

Los datos (nome, tipu, direición, conceyu, códigu postal, teléfonu
—habitualmente 913 68 78 57—, corréu `atencioncliente@alcampo.es`,
horariu habitual, coordenaes, enllaz a Google Maps y ficha en
compraonline.alcampo.es) obtuviéronse del **localizador oficial d'Alcampo**
el 13-12-2026. El procedimientu completu y reproducible ta en
[`tools/generar_datos.py`](tools/generar_datos.py).

### Sobre la «persona de referencia»

El localizador oficial d'Alcampo **nun publica nomes personales** de
direutores/as de tienda, y esti programa **nun inventa nomes**. La persona
de referencia ye'l **rol institucional** que Alcampo sí publica como canal
de contautu: *Atención al Cliente Alcampo / Dirección de tienda* (nos
hipermercaos, *Dirección del hipermercado Alcampo*). Búscase con `--persona`,
por exemplu `--persona "Dirección"`. Si dalgún día Alcampo publica un nome,
basta editar la columna `persona_referencia` del CSV.

## Requisitos

| Versión | Plataforma | Necesites |
|---|---|---|
| **Java** | Linux (tamién macOS/Windows) | JDK 17 o superior (`javac` + `java`) |
| **.NET** | Windows (compila tamién en Linux/macOS) | .NET SDK 10 pa compilar; `windows\publicar.bat` genera un `.exe` autoconteníu que nun necesita .NET instaláu |

Nun usa llibreríes externes: solo la biblioteca estándar en dambos casos.

## Usu rápidu

### Linux — Java

```bash
./buscar.sh "Monforte"                       # busca en nomes/direiciones/CP/teléfonos…
./buscar.sh "28029"                          # códigu postal (La Vaguada, P.º de la Dirección, Paseo de la Castellana)
./buscar.sh --tipo hipermercado              # los 3 hipermercaos de la Comunidá
./buscar.sh "Leganés" --tipo hipermercado    # Alcampo de Parquesur
./buscar.sh "Dirección" --persona            # persones/roles de referencia
./buscar.sh "Pablo Iglesias" --formato json  # salida JSON pa scripts
./buscar.sh --listar --location Madrid       # toes les d'un conceyu
./buscar.sh --interactivo                    # mou pregunta/respuesta (escribe: salir)
```

Ensin argumentos imprime la ayuda. Códigos de salida: `0` hai resultáu,
`1` ensin resultáu, `2` error d'usu o de datos.

### Windows — .NET

```bat
buscar.bat "Monforte"
buscar.bat --tipo hipermercado
buscar.bat "Leganés" --tipo hipermercado --formato json
```

O compilaú (ver `windows\compilar.bat`):

```bat
windows\AlcampoSearch\bin\Release\net10.0\AlcampoSearch.exe "Monforte"
```

En PowerShell l'equivalente ye `.\buscar.bat "Monforte"` o
`dotnet run --project windows\AlcampoSearch -- "Monforte"`.

### Opciones (idéntiques en Java y .NET)

| Opción | Significáu |
|---|---|
| `"<consulta>"` | Testu a buscar en nome, tipu, conceyu, CP, direición, teléfonu, corréu ya id. Insensible a mayúscules **y a acentos** (`leganes` atopa `Leganés`). |
| `--location <conceyu>` / `-l` | Llenda a un conceyu (acepta tamién `--localidad`, `--municipio`). |
| `--tipo <tipu>` / `-t` | `hipermercado`, `supermercado`, `Mi Alcampo`, `gasolinera`… |
| `--persona` / `-p` | Busca la consulta na persona de referencia y el so rol. |
| `--listar` | Llista too (con `--tipo`/`--location` pa filtrar). |
| `--formato texto\|json\|csv` | Formatu de salida (por defeutu, testu). |
| `--datos <ruta.csv>` | Otru CSV. Tamién val la variable `PAGINAS_AMARILLAS_DATOS`. |
| `--interactivo` / `-i` | Bucle de preguntes por pantalla. |
| `--help` / `-h` | Ayuda. |

La base de datos búscase, nesti orde: `--datos`, variable
`PAGINAS_AMARILLAS_DATOS`, `./datos/alcampo_madrid.csv`, xunto al
executable/jar y en carpetes padre (`../datos/…`). Por eso l'`.exe`
publicáu viaxa acompañáu de la so copia de `alcampo_madrid.csv`.

## Estructura

```
paginas_amarillas_alcampomad/
├── README.md / README.en.md / README.eu.md / README.ast.md   # Esti documentu en 4 llingües
├── GUIA_DIDACTICA*.md                                        # Guía pasu a pasu en 4 llingües
├── datos/alcampo_madrid.csv                                  # 126 tiendes (fonte llocal)
├── java/AlcampoSearch.java                                   # Versión Java (Linux)
│   ├── compilar.sh
├── windows/AlcampoSearch/Program.cs                          # Versión .NET (Windows)
│   ├── AlcampoSearch.csproj
│   ├── compilar.bat  publicar.bat                            # publicar: .exe win-x64 autoconteníu
├── buscar.sh / buscar.bat                                    # Lanzadores
├── tests/probar_todo.sh                                      # Prueba automática (Java + .NET)
├── tools/generar_datos.py                                    # Rexenera'l CSV dende Alcampo
├── mirror_sync.sh  systemd/                                  # Mirror GitHub↔GitLab automáticu
└── .github/workflows/  .gitlab-ci.yml                        # Mirror na nube + CI
```

## Pruebes

```bash
./tests/probar_todo.sh     # compila Java y .NET y verifica búsquedes, JSON, --persona, códigos de salida…
```

## Repositorios y mirror bidireicional

- GitHub (principal): <https://github.com/BENDER35/paginas-amarillas-alcampo-madrid>
- GitLab (espeyu): <https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo-madrid>

El mirror ye **bidireicional y automáticu** por tres víes que se refuercen:

1. **Na nube**: cada push en GitHub dispara `mirror-to-gitlab.yml` y cada
   push en GitLab dispara'l trabayu `mirror-a-github` de `.gitlab-ci.yml`
   (precisen los tokens descritos na guía didáctica).
2. **Na to máquina**: `mirror_sync.sh` (fetch d'ambos, fast-forward y push a
   dambos, **ensin force**; si diverxen, avisa y nun toca nada).
3. **Automáticu en Linux**: timer systemd d'usuariu en `systemd/`
   (cada 10 min; instrucciones en `GUIA_DIDACTICA.md` §9).

## Release en ZIP

Cada versión publica `paginas-amarillas-alcampo-madrid-vX.Y.Z.zip` en GitHub
Releases (fontes + CSV + `.exe` de Windows yá compilaú + `.class`/jar de Java
+ documentación). En GitLab la etiqueta y la release espéyense igual.

## Llicencia y marques

MIT (ver [LICENSE](LICENSE)). Datos de tiendes: localizador públicu d'Alcampo,
verificáu'l 2026-12-13. Alcampo® ye marca del so titular; esti proyeutu
educativu nun ta afiliáu a Alcampo. Si Alcampo camuda horarios/teléfonos,
rexenera la base con `tools/generar_datos.py`.

---

## Avisu llegal

- **Carácter non oficial:** Esti proyeutu ye una iniciativa ciudadana ya informativa, ensin vinculación cola alministración, organismu o empresa de la que se recueyen los datos. Nun ye un canal oficial d'atención nin de tramitación.
- **Veracidá y actualización:** Los datos vienen de fontes públiques y oficiales cuando asina s'indica, pero pueden contener fallos o quedar desactualizaos ensin preavisu. Verifica siempre la información na fonte oficial enantes de cualquier usu oficial o relevante.
- **Datos personales:** Solo s'inclúin datos de contautu públicos (cargos, teléfonos de centralina/servicios y webs institucionales). Si yes una persona afeutada y quies solicitar la correición, actualización o eliminación de los tos datos, abre un *issue* nesti repositoriu o contauta cola persona titular del proyeutu. El tratamientu realízase conforme al Reglamentu (UE) 2016/679 (RGPD) y la Llei Orgánica 3/2018 (LOPDGDD).
- **Propiedá intelectual y reutilización:** El códigu distribúise baxo la llicencia indicada en `LICENSE`, si esiste. Los datos y conteníos de terceros pertenecen a los sos correspondientes titulares y tienen que reutilizase respetando les condiciones publicaes por cada fonte (por exemplu, términos d'*open data* o llicencia ODbL cuando proceda).
- **Responsabilidá:** La persona autora nun responde del usu que se faiga de la información nin de los daños derivaos de decisiones tomaes basándose nella, nin de los conteníos de los sitios enllazaos. L'usu d'esti proyeutu implica aceptar esti avisu.
- **Emerxencies y unviu de currículums:** Nun uses los teléfonos, correos electrónicos nin direiciones d'esti direutoriu pa casos d'emerxencia nin pa unviar el tos currículum al departamentu de recursos humanos de nengún organismu nin empresa. Nuna emerxencia llama al 112 o contauta direutamente col serviciu oficial correspondiente, y pa unviar el tos currículum usa namái los canales oficiales d'emplegu de cada organismu o empresa. Esti proyeutu ye namái un direutoriu informativu y nun ye un canal oficial d'atención, tramitación nin selección de personal.

<!-- email-linkedin-v1.1.0 -->
## Busca por corréu electrónicu y LinkedIn (v1.1.0, 2026-12-13)

Toles les bases de datos d'esta serie acepten busca por corréu electrónicu y por cuenta de LinkedIn. Ferramienta común ensin dependencies:

```bash
python3 buscar_contactos.py --email testu
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

La columna `email_verificacion` amuesa l'estáu de cada corréu (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) y la columna `linkedin` contién la páxina corporativa verificada cuando esiste. Detalle por repositoriu: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
