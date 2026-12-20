# Páginas Amarillas de los Alcampo de Madrid

> Buscador de datos de contacto (dirección, teléfono, email, horario y mapa) y de la **persona de referencia** —entendida como rol institucional— de las tiendas Alcampo de la **Comunidad de Madrid**.  
> Versión para **Windows en .NET** y versión para **Linux en Java**, con la misma base de datos y las mismas opciones.

[![Mirror GitHub↔GitLab](https://img.shields.io/badge/mirror-GitHub%20%E2%86%94%20GitLab-2ea44f)](mirror_sync.sh)
![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00) ![.NET 10](https://img.shields.io/badge/.NET-10-512BD4)

📖 Documentación por idioma / Language / Hizkuntza / Llingua:
[Español](README.md) · [English](README.en.md) · [Euskara](README.eu.md) · [Asturianu/Bable](README.ast.md) ·
Guía didáctica: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md)

---

## ¿Qué es?

Un programa de consola («script») que consulta un directorio local
[`datos/alcampo_madrid.csv`](datos/alcampo_madrid.csv) con **126 tiendas**
(64 en el municipio de Madrid y 62 en el resto de la Comunidad: Alcalá de
Henares, Alcobendas, Alcorcón, Fuenlabrada, Getafe, Leganés, Pozuelo…):
3 hipermercados, 117 supermercados (incluidos los «Mi Alcampo») y 6 gasolineras.

Los datos (nombre, tipo, dirección, municipio, código postal, teléfono
—habitualmente 913 68 78 57—, email `atencioncliente@alcampo.es`, horario
habitual, coordenadas, enlace a Google Maps y ficha en compraonline.alcampo.es)
se obtuvieron del **localizador oficial de Alcampo** el 13-12-2026.
El procedimiento completo y reproducible está en [`tools/generar_datos.py`](tools/generar_datos.py).

### Sobre la «persona de referencia»

El localizador oficial de Alcampo **no publica nombres personales** de
directores/as de tienda, y este programa **no inventa nombres**. La persona
de referencia es el **rol institucional** que Alcampo sí publica como canal de
contacto: *Atención al Cliente Alcampo / Dirección de tienda* (en hipermercados,
*Dirección del hipermercado Alcampo*). Se busca con `--persona`, por ejemplo
`--persona "Dirección"`. Si un día Alcampo publica un nombre, basta editar la
columna `persona_referencia` del CSV.

## Requisitos

| Versión | Plataforma | Necesitas |
|---|---|---|
| **Java** | Linux (también macOS/Windows) | JDK 17 o superior (`javac` + `java`) |
| **.NET** | Windows (compila también en Linux/macOS) | .NET SDK 10 para compilar; la publicación con `windows\publicar.bat` genera un `.exe` autocontenido que no necesita .NET instalado |

No usa librerías externas: solo la biblioteca estándar en ambos casos.

## Uso rápido

### Linux — Java

```bash
./buscar.sh "Monforte"                       # busca en direcciones/nombres/CP/teléfono…
./buscar.sh "28029"                          # código postal (La Vaguada, P.º de la Dirección, Paseo de la Castellana)
./buscar.sh --tipo hipermercado              # los 3 hipermercados de la Comunidad
./buscar.sh "Leganés" --tipo hipermercado    # Alcampo de Parquesur
./buscar.sh "Dirección" --persona            # personas/roles de referencia
./buscar.sh "Pablo Iglesias" --formato json  # salida JSON para scripts
./buscar.sh --listar --location Madrid       # todas las de un municipio
./buscar.sh --interactivo                    # modo pregunta/respuesta (salir para acabar)
```

Sin argumentos imprime la ayuda. Códigos de salida: `0` hay resultados,
`1` sin resultados, `2` error de uso o de datos.

### Windows — .NET

```bat
buscar.bat "Monforte"
buscar.bat --tipo hipermercado
buscar.bat "Leganés" --tipo hipermercado --formato json
```

O compilado (ver `windows\compilar.bat`):

```bat
windows\AlcampoSearch\bin\Release\net10.0\AlcampoSearch.exe "Monforte"
```

Desde PowerShell el equivalente es `.\buscar.bat "Monforte"` o
`dotnet run --project windows\AlcampoSearch -- "Monforte"`.

### Opciones (idénticas en Java y .NET)

| Opción | Significado |
|---|---|
| `"<consulta>"` | Texto a buscar en nombre, tipo, municipio, CP, dirección, teléfono, email e id. Insensible a mayúsculas **y a acentos** (`leganes` encuentra `Leganés`). |
| `--location <municipio>` / `-l` | Limita al municipio (acepta también `--localidad`, `--municipio`). |
| `--tipo <tipo>` / `-t` | `hipermercado`, `supermercado`, `Mi Alcampo`, `gasolinera`… |
| `--persona` / `-p` | Busca la consulta en la persona de referencia y su rol. |
| `--listar` | Lista todo (con `--tipo`/`--location` para filtrar). |
| `--formato texto\|json\|csv` | Formato de salida (por defecto, texto). |
| `--datos <ruta.csv>` | Otro CSV. También vale la variable `PAGINAS_AMARILLAS_DATOS`. |
| `--interactivo` / `-i` | Bucle de preguntas por pantalla. |
| `--help` / `-h` | Ayuda. |

La base de datos se busca, en este orden: `--datos`, variable
`PAGINAS_AMARILLAS_DATOS`, `./datos/alcampo_madrid.csv`, junto al
ejecutable/jar y en carpetas padre (`../datos/…`). Por eso el `.exe`
publicado viaja acompañado de su copia de `alcampo_madrid.csv`.

## Estructura

```
paginas_amarillas_alcampomad/
├── README.md / README.en.md / README.eu.md / README.ast.md   # Este documento en 4 idiomas
├── GUIA_DIDACTICA*.md                                        # Guía paso a paso en 4 idiomas
├── datos/alcampo_madrid.csv                                  # 126 tiendas (fuente local)
├── java/AlcampoSearch.java                                   # Versión Java (Linux)
│   ├── compilar.sh
├── windows/AlcampoSearch/Program.cs                          # Versión .NET (Windows)
│   ├── AlcampoSearch.csproj
│   ├── compilar.bat  publicar.bat                            # publicar: .exe win-x64 autocontenido
├── buscar.sh / buscar.bat                                    # Lanzadores
├── tests/probar_todo.sh                                      # Prueba automática (Java + .NET)
├── tools/generar_datos.py                                    # Regenera el CSV desde Alcampo
├── mirror_sync.sh  systemd/                                  # Mirror GitHub↔GitLab automático
└── .github/workflows/  .gitlab-ci.yml                        # Mirror en la nube + CI
```

## Pruebas

```bash
./tests/probar_todo.sh     # compila Java y .NET y verifica búsquedas, JSON, --persona, códigos de salida…
```

## Repositorios y mirror bidireccional

- GitHub (principal): <https://github.com/BENDER35/paginas-amarillas-alcampo-madrid>
- GitLab (espejo): <https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo-madrid>

El mirror es **bidireccional y automático** por tres vías que se refuerzan:

1. **En la nube**: cada push en GitHub dispara `mirror-to-gitlab.yml` y cada
   push en GitLab dispara el job `mirror-a-github` de `.gitlab-ci.yml`
   (requieren los secretos/tokens descritos en la guía didáctica).
2. **En tu máquina**: `mirror_sync.sh` (fetch a ambos, fast-forward y push a
   ambos, **sin force**; si divergen, avisa y no toca nada).
3. **Automático en Linux**: timer systemd de usuario en `systemd/`
   (cada 10 min; instrucciones en `GUIA_DIDACTICA.md` §9).

## Release en ZIP

Cada versión publica `paginas-amarillas-alcampo-madrid-vX.Y.Z.zip` en GitHub
Releases (fuentes + CSV + `.exe` de Windows ya compilado + `.class`/jar de Java
+ documentación). En GitLab el tag y la release se espejan igual.

## Licencia y marcas

MIT (ver [LICENSE](LICENSE)). Datos de tiendas: localizador público de Alcampo,
verificado el 2026-12-13. Alcampo® es marca de su titular; este proyecto
educativo no está afiliado a Alcampo ni recibe datos personales de sus clientes.
Si Alcampo cambia horarios/teléfonos, regenera la base con `tools/generar_datos.py`.

---

## Aviso legal

- **Carácter no oficial:** Este proyecto es una iniciativa ciudadana e informativa, sin vinculación con la administración, organismo o empresa cuyos datos se recopilan. No es un canal oficial de atención ni de tramitación.
- **Veracidad y actualización:** Los datos proceden de fuentes públicas y oficiales cuando así se indica, pero pueden contener errores o quedar desactualizados sin previo aviso. Verifica siempre la información en la fuente oficial antes de cualquier uso oficial o relevante.
- **Datos personales:** Solo se incluyen datos de contacto públicos (cargos, teléfonos de centralita/servicios y webs institucionales). Si eres una persona afectada y quieres solicitar la corrección, actualización o eliminación de tus datos, abre un *issue* en este repositorio o contacta con la persona titular del proyecto. El tratamiento se realiza conforme al Reglamento (UE) 2016/679 (RGPD) y la Ley Orgánica 3/2018 (LOPDGDD).
- **Propiedad intelectual y reutilización:** El código se distribuye bajo la licencia indicada en `LICENSE`, si existe. Los datos y contenidos de terceros pertenecen a sus respectivos titulares y deben reutilizarse respetando las condiciones publicadas por cada fuente (por ejemplo, términos de *open data* o licencia ODbL cuando proceda).
- **Responsabilidad:** La persona autora no responde del uso que se haga de la información ni de los daños derivados de decisiones tomadas basándose en ella, ni de los contenidos de los sitios enlazados. El uso de este proyecto implica aceptar este aviso.
- **Emergencias y envío de currículums:** No utilices los teléfonos, correos electrónicos ni direcciones de este directorio para casos de emergencia ni para enviar tu currículum al departamento de recursos humanos de ningún organismo o empresa. En caso de emergencia llama al 112 o contacta directamente con el servicio oficial correspondiente, y para enviar tu currículum utiliza únicamente los canales oficiales de empleo de cada organismo o empresa. Este proyecto es solo un directorio informativo y no es un canal oficial de atención, tramitación ni selección de personal.

<!-- email-linkedin-v1.1.0 -->
## Búsqueda por correo y LinkedIn (v1.1.0, 2026-12-13)

Todas las bases de datos de esta serie aceptan búsqueda por correo electrónico y por cuenta de LinkedIn. Herramienta común sin dependencias:

```bash
python3 buscar_contactos.py --email texto
python3 buscar_contactos.py --linkedin empresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

La columna `email_verificacion` indica el estado de cada correo (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) y la columna `linkedin` contiene la página corporativa verificada cuando existe. Detalle por repositorio: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.

---

## Versión para Linux de bajos recursos / equipos antiguos (release aparte)

Se publica una release separada **`v2026.12.20-lowres`** pensada para equipos con pocos recursos o hardware antiguo.

### Qué incluye (cuando aplica)
- `*-lowres-linux-x86_64.zip` / `.tar.gz`: paquete portable para Linux (incluye scripts `.py`/`.sh`, `.jar` Java si existe, y datos). Funciona en PCs antiguos con Linux 32/64-bit y pocos recursos.
- `*_lowres_amd64.deb`: paquete Debian/Ubuntu (amd64) que instala el contenido en `/opt/<app>/` y un lanzador en `/usr/local/bin/`.
- Para repos con Java: se incluye JAR ejecutable (`java -jar ...`) compatible con JRE 8+ (apto para equipos antiguos).
- Para repos con Python: script ejecutable con Python 3 (sin dependencias pesadas).
- Para repos con .NET: se incluye código fuente y se recomienda la build framework-dependent para bajo consumo; binarios self-contained solo en arquitecturas soportadas.

### Recomendaciones para equipos antiguos / bajos recursos
- Linux: usar el `.deb` o el `.tar.gz` portable. Preferir el JAR/script (mínimo consumo de RAM).
- Windows antiguo: usar el `.jar` con JRE 8+ o el `.exe` si se incluye.
- Evitar ejecutar varias búsquedas en paralelo; usar `--help` para opciones de límite.
- No requiere GPU ni servicios en segundo plano.
