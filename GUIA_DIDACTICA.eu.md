# Gida didaktikoa — Madrilgo Alcampo denden Orri Horiak

*Egiten ikasteko: atal bakoitza terminala duen ordenagailuan jarrai daiteke.
Aurrez ikusitako denbora: 45–60 minutu. Hizkuntzak: [ES](GUIA_DIDACTICA.md) · [EN](GUIA_DIDACTICA.en.md) · EU · [AST](GUIA_DIDACTICA.ast.md).*

## 1. Ideia esaldi bakarrean

Denden direktorio bat, badiotzaz, taula bat da: errenkadak = dendak,
zutabeak = datuak (izena, helbidea, telefonoa…). Programa hau taula horren
«bilatzailea» da, **birritan** idatzia (Java eta .NET) arazo berberak hizkuntza
desberdinetan modu berean konpontzen direla ikasteko.

## 2. Prestatu terrenoa

```bash
java -version            # 17 edo berriagoa izan behar du
javac -version
dotnet --version         # Windows bertsiorako (Linuxen ere konpila daiteke)

cd paginas_amarillas_alcampomad
ls                       # README.md  datos/  java/  windows/  buscar.sh …
```

Windowsen (PowerShell/CMD) baliokideak `java -version`, `dotnet --version` eta `dir` dira.

## 3. Exekutatu lehen bilaketa (Java/Linux)

```bash
./buscar.sh "Monforte"
```

Zer gertatu da? `buscar.sh`-k beharrezkoa bada konpilatzen du (`javac`) eta
`java -cp java AlcampoSearch "Monforte"` exekutatzen du **proiektuaren
errotik**, programak `datos/alcampo_madrid.csv` aurkitzeko. Irteerak denda,
udalerria, helbidea, telefonoa, posta elektronikoa, ordutegia,
erreferentziazko pertsona eta mapa erakusten ditu.

Probatu ere:

```bash
./buscar.sh "28029"                 # posta-kodearen arabera
./buscar.sh --tipo hipermercado     # hipermerkatuak soilik
./buscar.sh "leganes"               # azenturik gabe: Leganés ere aurkitzen du
```

> 💡 **Kontzeptua — normalizazioa:** programak testua minuskulaz bihurtzen du
> eta tildeak kentzen ditu (Javan `Normalizer`rekin eta .NETen
> `String.Normalize(FormD)`ekin) konparatu aurretik. Horregatik `LEGÁNÉS`,
> `Leganes` eta `leganés` bilaketa bera dira.

## 4. Aukerak, banan-banan

```bash
./buscar.sh "Madrid" --location Madrid --tipo supermercado   # iragazkiak konbinatu
./buscar.sh "Dirección" --persona                            # pertsona/rolean bilatu
./buscar.sh --listar --formato csv | head                    # dena, CSVn
./buscar.sh "Pablo Iglesias" --formato json                  # JSON beste programentzako
./buscar.sh --interactivo                                    # galdera-zikloa; idatzi: salir
```

- `--location`-ek udalerriaren arabera iragazten du; `--tipo`-k, denda motaren arabera.
- `--persona`-k kontsulta `persona_referencia` + `rol`-ean begiratzen du.
- `--formato json|csv`-ri esker programak beste batzuekin kateatu daitezke (`… | python3 -m json.tool`).
- `--datos beste.csv`-k **zure** direktorio propioa egitura berberarekin erabiltzeko aukera ematen du.
- `--help`-ek barneko laguntza inprimatzen du.

### Irteera-kodeak (garrantzitsua scriptetarako!)

```bash
./buscar.sh "Monforte" >/dev/null; echo $?   # 0 → emaitzak daude
./buscar.sh "zzz"        >/dev/null; echo $?   # 1 → ez dago emaitzarik
./buscar.sh --aukera-txarra;            echo $?   # 2 → erabilera/datuen errorea
```

Programa «hezi» batek horrela abisatzen dio deitzen dion scriptari. Horregatik
emaitzarik gabeko bilaketek `1` kodearekin irteten dira, arrakasta itxuratu beharrean.

## 5. Begiratu kodeari (beldurrik gabe)

| Fitxategia | Zer egiten duen |
|---|---|
| `java/AlcampoSearch.java` | `main`-ek argumentuak irakurtzen ditu; `cargarDatos`-ek CSVa irakurtzen du; `filtrar`/`buscarPorPersona`-k bilatzen dute; `imprimir*`-ek inprimatzen dute. `record Contacto` = errenkada bat. |
| `windows/AlcampoSearch/Program.cs` | Gauza bera, C#n: `record Contacto`-a, `Main`-ek irteera-kodea itzultzen du. |
| `datos/alcampo_madrid.csv` | Taula. Ireki editore batekin: komatxoek helbidetako komak babesten dituzte (`"Avenida de Monforte de Lemos, 36, CC La Vaguada"`). |
| `tools/generar_datos.py` | Datuen «meatzaria»: Alcamporen lokalizatzaile ofiziala kontsultatzen du eta CSVa idazten du. |

Praktika-ideiak (ordena horretan):

1. Asmatutako errenkada bat gehitu CSVaren amaieran (zure auzoko denda bat) eta bilatu.
2. Aldatu errenkada baten `persona_referencia` zuk duzun kontaktu-izena
   jartzeko (zure tokiko kopian) eta egiaztatu `--persona`-k aurkitzen duela.
3. Javan, aldatu laguntza-mezua eta birkonpilatu `java/compilar.sh`-rekin.
4. .NETen, aldatu goiburua eta birkonpilatu `windows/compilar.bat`-ekin.

## 6. Windows bertsioa (.NET)

```bat
buscar.bat "Monforte"
windows\compilar.bat                 :: bin\Release\net10.0\AlcampoSearch.exe sortzen du
windows\publicar.bat                 :: .exe bakarra eta autonomoa (win-x64) windows\publish\win-x64\ karpetan
```

`.csproj`-k `alcampo_madrid.csv` exekutagarriaren ondoan kopiatzen du
(`CopyToOutputDirectory`), eta programak `..\datos\` karpetan eta
`--datos`-en ere bilatzen du. Horregatik `dotnet run`-ekin zein `.exe`
soltearekin funtzionatzen du, CSVak harekin batera badago.

## 7. Proba automatikoa

```bash
./tests/probar_todo.sh
```

Bi bertsioak konpilatzen ditu eta egiaztatzen du: helbidearen eta PKaren
arabera bilatzea, motaren arabera iragaztea, ondo eratutako JSONa (`python3`rekin
balidatua), `--persona`, modu interaktiboa eta `0/1` irteera-kodeak. Zerbait
huts egiten badu, probak esan eta `1` kodearekin irteten da — aldaketa
bakoitzaren ondoren erabili, edozein proiektu serioetan bezala.

## 8. Nondik datoz datuak? (eta zer EZ duten)

Errenkada bakoitza Alcamporen lokalizatzaile ofizialetik (Woosmap) dator
2026-12-13an: izena, mota, helbidea, PK, telefonoa (gehienetan zentrala,
913 68 78 57 / atencioncliente@alcampo.es), ordutegia, koordenatuak eta mapa.
**Ez du izen pertsonalik**, Alcampok ez duelako argitaratzen:
«erreferentziazko pertsona» rola da (zuzendaritza/bezeroarentzako arreta).
Izenak asmatzeak osatuta diruditen arren, faltsuak izango lirateke — benetako
direktorio batean hori datu hura ez edukitzea baino okerragoa da.
Birsortzeko: `python3 tools/generar_datos.py`.

## 9. GitHub ↔ GitLab mirrorra (norabide bikoa eta automatikoa)

Hiru segurtasun-sare, edozein lekutan egindako commit batek bestaldera irits
dadin:

1. **Hodeia**: GitHuben push → `mirror-to-gitlab.yml` Action-a; GitLaben
   push → `mirror-a-github` lana. Beste zerbitzuan idazteko baimena duen token
   bat behar dute (GitHuben `GITLAB_TOKEN` sekretua; GitLaben maskaratutako
   `GITHUB_MIRROR_TOKEN` aldagaia). Tokenik gabe, lan-fluxuak abisua ematen du eta ez du ezer hausten.
2. **Zure tokiko klona**: `./mirror_sync.sh`-k alde bietatik `fetch` egiten
   du, fast-forward egiten du eta bietara **force gabe** bidaltzen du.
   Dibertitzen badira, gelditu egiten da eta azaldu egiten du.
   `./mirror_sync.sh --dry-run`-ek ezer ukitu gabe zer egingo lukeen erakusten du.
3. **Automatikoa Linuxen** (erabiltzailearen systemd tenporizadorea, 10 minuturo):

```bash
mkdir -p ~/.config/systemd/user
cp systemd/paginas-amarillas-alcampo-mirror.* ~/.config/systemd/user/
systemctl --user daemon-reload
systemctl --user enable --now paginas-amarillas-alcampo-mirror.timer
systemctl --user list-timers | grep paginas   # egiaztatu
```

> ⚠️ Mirrorraren urrezko araua: **adarr batean** (`main`) lan egin eta ez egin
> force-pushik alde bietan; scriptak lan txikitzea ukatzen du.

## 10. Azken ariketa (egiazta daitekeen erantzunarekin)

> «Aurki ezazu argitaratutako telefonoa 913 68 78 57 ez den Madrilgo
> Erkidegoko hipermerkatua… edo baieztatu ez dagoela datu hauetan halakorik».

Iradokizuna: `./buscar.sh --tipo hipermercado --formato csv` eta begiratu
`telefono` zutabea. (2026-12-13ko datuetan hirurek zentrala argitaratzen
dute; telefono propioak supermerkatu batzuetan ageri dira, adib. Getafe
Centro 916 82 10 12.)

## 11. Ohiko arazoak

| Sintoma | Balitekeen kausa / konponbidea |
|---|---|
| «No se encuentra alcampo_madrid.csv» | Exekutatu proiektuaren errotik edo erabili `--datos datos/alcampo_madrid.csv`. |
| `javac: command not found` | Instalatu JDK 17+ bat (adib. `sudo apt install default-jdk`). |
| .NETek ez du 8 runtime-a aurkitzen | Proiektu hau `net10.0`-ra apuntatzen du; erabili SDK 10 edo `publicar.bat`-eko argitalpen autonomoa. |
| Azenturik gabeko bilaketak ez du ezer aurkitzen | Egiaztatu azken konpilazioa erabiltzen duzula (`./tests/probar_todo.sh`). |
| Mirrorrak «dibergentzia» esaten du | Eskuz batu adarrak (`git merge`) eta berriz exekutatu `mirror_sync.sh`. |

## 12. Jarraitzeko

- `--formato json`-tik HTML orri sinple batera esportatu.
- Windowsen programatu: `mirror_sync.sh` Ataza-programatzailearekin (Git Bash bertsioa) edo antzeko ataza bat sortu `git pull/push`-ekin.
