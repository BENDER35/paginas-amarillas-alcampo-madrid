# Madrilgo Alcampo denden Orri Horiak

> Madrilgo Erkidegoko Alcampo denden kontakturako datuak (helbidea, telefonoa, posta elektronikoa, ordutegia eta mapa) eta **erreferentziazko pertsona** —rol instituzional gisa ulertuta— bilatzeko programa.
> **Windows (.NET)** bertsioa eta **Linux (Java)** bertsioa, datu-base eta aukera berberak partekatuz.

📖 [Español](README.md) · [English](README.en.md) · **Euskara** · [Asturianu/Bable](README.ast.md) ·
Gida didaktikoa: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · [EU](GUIA_DIDACTICA.eu.md) · [AST](GUIA_DIDACTICA.ast.md)

---

## Zer da?

Kontsola-programa bat («script») da, tokiko direktorio bat kontsultatzen duena:
[`datos/alcampo_madrid.csv`](datos/alcampo_madrid.csv), **126 dendarekin**
(64 Madril udalerrian eta 62 Erkidegoko gainerako lekuetan: Alcalá de
Henares, Alcobendas, Alcorcón, Fuenlabrada, Getafe, Leganés, Pozuelo…):
3 hipermerkatu, 117 supermerkatu («Mi Alcampo» barne) eta 6 gasolindegi.

Datuak (izena, mota, helbidea, udalerria, posta-kodea, telefonoa —gehienetan
913 68 78 57—, `atencioncliente@alcampo.es` posta elektronikoa, ohiko
ordutegia, koordenatuak, Google Maps esteka eta compraonline.alcampo.es-ko
fitxa) **Alcamporen lokalizatzaile ofizialetik** hartu ziren 2026-12-13an.
Prozedura osoa eta erreproduzigarria [`tools/generar_datos.py`](tools/generar_datos.py) fitxategian dago.

### «Erreferentziazko pertsona»ri buruz

Alcamporen lokalizatzaile ofizialak **ez ditu dendetako zuzendarien izen
pertsonalak argitaratzen**, eta programa honek **ez du izenik asmatzen**.
Erreferentziazko pertsona Alcassistantok kontaktu-kanal gisa argitaratzen duen
**rol instituzionala** da: *Atención al Cliente Alcampo / Dirección de tienda*
(hipermerkatuan, *Dirección del hipermercado Alcampo*). `--persona` aukerarekin
bilatzen da, adibidez `--persona "Dirección"`. Alcampok egunen batean izen bat
argitaratzen badu, nahikoa da CSVko `persona_referencia` zutabea aldatzea.

## Baldintzak

| Bertsioa | Plataforma | Behar duzuna |
|---|---|---|
| **Java** | Linux (macOS/Windows ere bai) | JDK 17 edo berriagoa (`javac` + `java`) |
| **.NET** | Windows (Linux/macOSen ere konpilatzen da) | .NET SDK 10 konpilatzeko; `windows\publicar.bat` aukerak bere buruan (.exe) nahikoa den fitxategi bat sortzen du, .NETik gabe erabil daitekeena |

Ez du kanpoko liburutegirik erabiltzen: bi kasuetan liburutegi estandarra soilik.

## Erabilera azkarra

### Linux — Java

```bash
./buscar.sh "Monforte"                       # izenetan/helbideetan/PK/telefonoetan bilatzen du…
./buscar.sh "28029"                          # posta-kodea (La Vaguada, P.º de la Dirección, Paseo de la Castellana)
./buscar.sh --tipo hipermercado              # Erkidegoko 3 hipermerkatuan
./buscar.sh "Leganés" --tipo hipermercado    # Parquesurreko Alcampo
./buscar.sh "Dirección" --persona            # erreferentziazko pertsonak/rolak
./buscar.sh "Pablo Iglesias" --formato json  # JSON irteera scriptetarako
./buscar.sh --listar --location Madrid       # udalerri bateko guztiak
./buscar.sh --interactivo                    # galdera-erantzun modua (salir idatzi amaitzeko)
```

Argumenturik gabe laguntza inprimatzen du. Irteera-kodeak: `0` emaitzak daude,
`1` ez dago emaitzarik, `2` erabilera/datuen errorea.

### Windows — .NET

```bat
buscar.bat "Monforte"
buscar.bat --tipo hipermercado
buscar.bat "Leganés" --tipo hipermercado --formato json
```

Edo konpilatuta (`windows\compilar.bat` ikusi):

```bat
windows\AlcampoSearch\bin\Release\net10.0\AlcampoSearch.exe "Monforte"
```

PowerShellen baliokidea `.\buscar.bat "Monforte"` da, edo
`dotnet run --project windows\AlcampoSearch -- "Monforte"`.

### Aukerak (berdinak Javan eta .NETen)

| Aukera | Esanahia |
|---|---|
| `"<kontsulta>"` | Izena, mota, udalerria, PK, helbidea, telefonoa, posta elektronikoa eta id zutabeetan bilatzen den testua. Maiuskula/minuskula eta **azentuarekiko** sentikortasunik gabea (`leganes`-ek `Leganés` aurkitzen du). |
| `--location <udalerria>` / `-l` | Udalerri batera mugatzen du (aliasak: `--localidad`, `--municipio`). |
| `--tipo <mota>` / `-t` | `hipermercado`, `supermercado`, `Mi Alcampo`, `gasolinera`… |
| `--persona` / `-p` | Kontsulta erreferentziazko pertsonan eta haren rolean bilatzen du. |
| `--listar` | Guztia zerrendatzen du (`--tipo`/`--location`ekin iragazi). |
| `--formato texto\|json\|csv` | Irteera-formatua (lehenezkoa, testua). |
| `--datos <fitxategia.csv>` | Beste CSV bat. `PAGINAS_AMARILLAS_DATOS` ingurune-aldagaia ere balio du. |
| `--interactivo` / `-i` | Galdera zikloa pantailan. |
| `--help` / `-h` | Laguntza. |

Datu-basea ordena honetan bilatzen da: `--datos`,
`PAGINAS_AMARILLAS_DATOS` aldagaia, `./datos/alcampo_madrid.csv`,
exekutagarriaren/jarraren ondoan eta guraso karpetetan (`../datos/…`).
Horregatik argitaratutako `.exe`a `alcampo_madrid.csv` kopiarekin batera doa.

## Egitura

```
paginas_amarillas_alcampomad/
├── README.md / README.en.md / README.eu.md / README.ast.md   # Dokumentu hau 4 hizkuntzatan
├── GUIA_DIDACTICA*.md                                        # Urratsez urratseko gida 4 hizkuntzatan
├── datos/alcampo_madrid.csv                                  # 126 denda (tokiko iturria)
├── java/AlcampoSearch.java                                   # Java bertsioa (Linux)
│   ├── compilar.sh
├── windows/AlcampoSearch/Program.cs                          # .NET bertsioa (Windows)
│   ├── AlcampoSearch.csproj
│   ├── compilar.bat  publicar.bat                            # publicar: win-x64 .exe autonomoa
├── buscar.sh / buscar.bat                                    # Abiarazleak
├── tests/probar_todo.sh                                      # Proba automatikoa (Java + .NET)
├── tools/generar_datos.py                                    # CSVa Alcampotik birsortzen du
├── mirror_sync.sh  systemd/                                  # GitHub↔GitLab mirror automatikoa
└── .github/workflows/  .gitlab-ci.yml                        # Hodeiko mirrorra + CI
```

## Probak

```bash
./tests/probar_todo.sh     # Java eta .NET konpilatzen ditu eta bilketak, JSON, --persona, irteera-kodeak… egiaztatzen ditu
```

## Biltegiak eta norabide biko mirrorra

- GitHub (nagusia): <https://github.com/BENDER35/paginas-amarillas-alcampo-madrid>
- GitLab (ispilu): <https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo-madrid>

Mirrorra **norabide bikoa eta automatikoa** da, elkar indartzen duten hiru bideren bidez:

1. **Hodeian**: GitHuben push bakoitzak `mirror-to-gitlab.yml` abiarazten du eta
   GitLaben push bakoitzak `.gitlab-ci.yml`ko `mirror-a-github` lana
   (gida didaktikoan deskribatutako tokenak behar dituzte).
2. **Zure makinan**: `mirror_sync.sh` (bi aldeetatik fetch, fast-forward eta
   bietara push, **force gabe**; dibertitzen badira, abisua ematen du eta ez du ezer ukitzen).
3. **Automatikoa Linuxen**: `systemd/` karpetako erabiltzailearen systemd
   tenporizadorea (10 minuturo; argibideak `GUIA_DIDACTICA.md` §9 atalean).

## ZIP kaleratzea

Bertsio bakoitzak `paginas-amarillas-alcampo-madrid-vX.Y.Z.zip` argitaratzen du
GitHub Releasesen (iturriak + CSV + aurrez konpilatutako Windows `.exe`a +
Java `.class`/jarra + dokumentazioa). GitLaben etiketa eta kaleratzea modu
berean islatzen dira.

## Lizentzia eta markak

MIT ([LICENSE](LICENSE) ikusi). Denden datuak: Alcamporen lokalizatzaile
publikoa, 2026-12-13an egiaztatua. Alcampo® bere titularraren marka da;
hezkuntza-proiektu hau ez dago Alcamporekin lotuta. Alcampok ordutegiak/
telefonoak aldatzen baditu, datu-basea `tools/generar_datos.py`rekin birsortu.

---

## Lege-oharra

- **Izaki ez-ofiziala:** Proiektu hau herritarren ekimen informatiboa da, eta ez du loturarik datuak biltzen diren administrazio, erakunde edo enpresarekin. Ez da arreta edo tramiteetarako bide ofizial bat.
- **Egiazintasuna eta eguneratzea:** Datuak iturri publiko eta ofizialetatik datoz, hala adierazita dagoenean, baina akatsak izan ditzakete edo eguneratu gabe gelditu daitezke aurretiko abisurik gabe. Egiaztatu informazioa beti iturri ofizialean, erabilera ofizial edo garrantzitsuren aurretik.
- **Datu pertsonalak:** Harremanetarako datu publikoak bakarrik sartzen dira (kargu publikoak, zentralitako eta zerbitzuetako telefonoak, eta erakunde-webguneak). Kaltetutako pertsona bazara eta zure datuen zuzenketa, eguneratzea edo ezabatzea eskatu nahi baduzu, ireki *issue* bat biltegi honetan edo jarri harremanetan proiektuaren titularrarekin. Tratamendua (EB) 2016/679 Erregelamenduaren (DBEO/GDPR) eta 3/2018 Lege Organikoaren (LOPDGDD) arabera egiten da.
- **Jabetza intelektuala eta berrerabilpena:** Kodea `LICENSE` fitxategian adierazitako lizentziaren babesean banatzen da, halakorik badago. Hirugarrenen datuak eta edukiak dagozkien titularrenak dira, eta iturri bakoitzak argitaratutako baldintzak errespetatuz berrerabili behar dira (adibidez, open data baldintzak edo ODbL lizentzia, hala dagokionean).
- **Erantzukizuna:** Egilea ez da informazioaren erabileraz, horretan oinarritutako erabakietatik sortutako kalteez, ezta estekatutako guneetako edukiez ere erantzule egiten. Proiektu hau erabiltzeak lege-oharra onartzea dakar.
- **Larrialdiak eta curriculumak bidaltzea:** Ez erabili direktorio honetako telefonoak, helbide elektronikoak ezta helbideak ere larrialdietarako edo erakunderen edo enpresaren giza baliabideen sailera zure curriculuma bidaltzeko. Larrialdi-kasu batean deitu 112 zenbakira edo jarri harremanetan zuzenean dagokion zerbitzu ofizialarekin, eta zure curriculuma bidaltzeko erabili erakunde edo enpresa bakoitzaren lan-kanal ofizialak bakarrik. Proiektu hau informazio-direktorio bat baino ez da, eta ez da arreta, izapide edo langileen hautaketarako bide ofizial bat.

<!-- email-linkedin-v1.1.0 -->
## Posta elektronikoaren eta LinkedInen bidezko bilaketa (v1.1.0, 2026-12-13)

Serie honetako datu-base guztiek posta elektronikoaren eta LinkedIn kontuaren bidezko bilaketa onartzen dute. Mendekotasunik gabeko tresna komun:

```bash
python3 buscar_contactos.py --email testua
python3 buscar_contactos.py --linkedin enpresa
python3 buscar_contactos.py --con-email
python3 buscar_contactos.py --con-linkedin
```

`email_verificacion` zutabeak posta bakoitzaren egoera erakusten du (`ok_mx`, `sintaxis_ok_sin_mx`, `sintaxis_invalida`, `sin_correo_publicado`) eta `linkedin` zutabeak egiaztatutako enpresa orria dauka existitzen bada. Xehetasunak: `VERIFICACION_EMAIL_LINKEDIN_2026-12-13.md`.
