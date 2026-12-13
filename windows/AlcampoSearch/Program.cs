using System.Globalization;
using System.Text;

// Páginas Amarillas de los Alcampo de Madrid — Versión .NET (Windows).
//
// Busca tiendas Alcampo de la Comunidad de Madrid en datos/alcampo_madrid.csv
// (generado desde el localizador oficial de Alcampo, ver tools/generar_datos.py).
//
// Uso:
//   AlcampoSearch "Monforte" [--location Madrid] [--tipo supermercado]
//   AlcampoSearch "Leganés" --tipo hipermercado
//   AlcampoSearch "Dirección" --persona
//   AlcampoSearch --listar --tipo hipermercado
//   AlcampoSearch --interactivo
//
// Códigos de salida: 0 = hay resultados, 1 = sin resultados, 2 = error de uso/datos.

internal sealed record Contacto(
    string Id, string Nombre, string Tipo, string Municipio, string CodigoPostal,
    string Direccion, string Telefono, string Email, string PersonaReferencia,
    string Rol, string Horario, string Latitud, string Longitud,
    string GoogleMaps, string PaginaTienda);

internal static class Program
{
    private const string Programa = "Páginas Amarillas de los Alcampo de Madrid — .NET (Windows)";

    private static int Main(string[] args)
    {
        try { Console.OutputEncoding = Encoding.UTF8; } catch { /* consola sin UTF-8: se sigue igual */ }
        try
        {
            string query = ""; string? location = null, tipo = null, datosRuta = null; string formato = "texto";
            bool persona = false, listar = false, interactivo = false;

            for (int i = 0; i < args.Length; i++)
            {
                string a = args[i];
                switch (a)
                {
                    case "--help": case "-h": case "--ayuda":
                        ImprimirAyuda(); return 0;
                    case "--location": case "--localidad": case "--municipio": case "-l":
                        if (i + 1 >= args.Length) return Error("--location necesita un valor");
                        location = args[++i]; break;
                    case "--tipo": case "-t":
                        if (i + 1 >= args.Length) return Error("--tipo necesita un valor");
                        tipo = args[++i]; break;
                    case "--formato":
                        if (i + 1 >= args.Length) return Error("--formato necesita texto|json|csv");
                        formato = args[++i].ToLowerInvariant(); break;
                    case "--datos":
                        if (i + 1 >= args.Length) return Error("--datos necesita una ruta");
                        datosRuta = args[++i]; break;
                    case "--persona": case "-p":
                        persona = true;
                        if (i + 1 < args.Length && !args[i + 1].StartsWith("--") && query.Length > 0)
                            query = query + " " + args[++i];
                        break;
                    case "--listar": case "--list": case "--todos":
                        listar = true; break;
                    case "--interactivo": case "-i":
                        interactivo = true; break;
                    default:
                        if (a.StartsWith("--")) { Error("Opción desconocida: " + a); ImprimirAyuda(); return 2; }
                        query = query.Length == 0 ? a : query + " " + a;
                        break;
                }
            }

            var db = CargarDatos(datosRuta);

            if (interactivo) { ModoInteractivo(db); return 0; }

            if (!listar && query.Length == 0 && location == null && tipo == null)
            {
                Console.WriteLine(Programa);
                Console.WriteLine(new string('=', 70));
                Console.WriteLine($"Registros cargados: {db.Count}  (hipermercados, supermercados, Mi Alcampo y gasolineras de la Comunidad de Madrid)");
                ImprimirAyuda();
                return 0;
            }

            var resultados = listar
                ? Filtrar(db, "", location, tipo)
                : persona ? BuscarPorPersona(db, query, location, tipo)
                          : Filtrar(db, query, location, tipo);

            Imprimir(resultados, formato, persona ? $"persona '{query}'" : $"consulta '{query}'");
            return resultados.Count == 0 ? 1 : 0;
        }
        catch (Exception ex)
        {
            Console.Error.WriteLine("Error: " + ex.Message);
            return 2;
        }
    }

    // ------------------------------------------------------------------ datos
    private static List<Contacto> CargarDatos(string? rutaExplicita)
    {
        string ruta = LocalizarCsv(rutaExplicita)
            ?? throw new IOException("No se encuentra alcampo_madrid.csv. Ponlo en <raíz>/datos/ o una copia junto al ejecutable, o indica --datos <ruta> / PAGINAS_AMARILLAS_DATOS.");
        var filas = ParseCsv(File.ReadAllText(ruta, Encoding.UTF8));
        var lista = new List<Contacto>();
        if (filas.Count == 0) return lista;
        var idx = new Dictionary<string, int>();
        for (int i = 0; i < filas[0].Count; i++) idx[filas[0][i].Trim()] = i;
        string G(List<string> f, string col) => idx.TryGetValue(col, out var i) && i < f.Count ? f[i].Trim() : "";
        for (int r = 1; r < filas.Count; r++)
        {
            var c = filas[r];
            if (c.Count < 2) continue;
            lista.Add(new Contacto(G(c, "id"), G(c, "nombre"), G(c, "tipo"), G(c, "municipio"),
                G(c, "codigo_postal"), G(c, "direccion"), G(c, "telefono"), G(c, "email"),
                G(c, "persona_referencia"), G(c, "rol"), G(c, "horario"), G(c, "latitud"),
                G(c, "longitud"), G(c, "google_maps"), G(c, "pagina_tienda")));
        }
        return lista;
    }

    private static string? LocalizarCsv(string? explicita)
    {
        var candidatos = new List<string>();
        if (!string.IsNullOrWhiteSpace(explicita)) candidatos.Add(explicita);
        string? env = Environment.GetEnvironmentVariable("PAGINAS_AMARILLAS_DATOS");
        if (!string.IsNullOrWhiteSpace(env)) candidatos.Add(env);
        foreach (string baseDir in new[] { Environment.CurrentDirectory, AppContext.BaseDirectory })
        {
            DirectoryInfo? dir = new DirectoryInfo(Path.GetFullPath(baseDir));
            for (int n = 0; n < 7 && dir != null; n++)
            {
                candidatos.Add(Path.Combine(dir.FullName, "datos", "alcampo_madrid.csv"));
                candidatos.Add(Path.Combine(dir.FullName, "alcampo_madrid.csv"));
                candidatos.Add(Path.Combine(dir.FullName, "..", "datos", "alcampo_madrid.csv"));
                dir = dir.Parent;
            }
        }
        foreach (string c in candidatos)
            if (File.Exists(c)) return Path.GetFullPath(c);
        return null;
    }

    /// Parser CSV mínimo que respeta comillas y comillas dobles escapadas ("").
    private static List<List<string>> ParseCsv(string texto)
    {
        var filas = new List<List<string>>();
        var fila = new List<string>();
        var campo = new StringBuilder();
        bool enComillas = false;
        for (int i = 0; i < texto.Length; i++)
        {
            char ch = texto[i];
            if (enComillas)
            {
                if (ch == '"')
                {
                    if (i + 1 < texto.Length && texto[i + 1] == '"') { campo.Append('"'); i++; }
                    else enComillas = false;
                }
                else campo.Append(ch);
            }
            else if (ch == '"' && campo.Length == 0) enComillas = true;
            else if (ch == ',') { fila.Add(campo.ToString()); campo.Clear(); }
            else if (ch == '\n' || ch == '\r')
            {
                if (ch == '\r' && i + 1 < texto.Length && texto[i + 1] == '\n') i++;
                fila.Add(campo.ToString()); campo.Clear();
                filas.Add(new List<string>(fila)); fila.Clear();
            }
            else campo.Append(ch);
        }
        if (campo.Length > 0 || fila.Count > 0) { fila.Add(campo.ToString()); filas.Add(fila); }
        filas.RemoveAll(f => f.Count == 1 && string.IsNullOrWhiteSpace(f[0]));
        return filas;
    }

    // --------------------------------------------------------------- búsqueda
    private static string Normalizar(string? s)
    {
        if (string.IsNullOrEmpty(s)) return "";
        string d = s.Normalize(NormalizationForm.FormD);
        var sb = new StringBuilder();
        foreach (char c in d)
            if (CharUnicodeInfo.GetUnicodeCategory(c) != UnicodeCategory.NonSpacingMark)
                sb.Append(c);
        return string.Join(" ", sb.ToString().ToLowerInvariant().Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries));
    }

    private static List<Contacto> Filtrar(List<Contacto> db, string query, string? location, string? tipo)
    {
        string q = Normalizar(query), loc = Normalizar(location), tip = Normalizar(tipo);
        var outList = new List<Contacto>();
        foreach (var c in db)
        {
            string todo = Normalizar(string.Join(" ", c.Nombre, c.Tipo, c.Municipio, c.CodigoPostal, c.Direccion, c.Telefono, c.Email, c.Id));
            if (q.Length > 0 && !todo.Contains(q)) continue;
            if (loc.Length > 0 && !Normalizar(c.Municipio + " " + c.Direccion + " " + c.CodigoPostal).Contains(loc)) continue;
            if (tip.Length > 0 && !Normalizar(c.Tipo).Contains(tip) && !tip.Contains(Normalizar(c.Tipo))) continue;
            outList.Add(c);
        }
        return outList;
    }

    private static List<Contacto> BuscarPorPersona(List<Contacto> db, string query, string? location, string? tipo)
    {
        string q = Normalizar(query);
        var outList = new List<Contacto>();
        foreach (var c in Filtrar(db, "", location, tipo))
        {
            string s = Normalizar(c.PersonaReferencia + " " + c.Rol);
            if (q.Length == 0 || s.Contains(q)) outList.Add(c);
        }
        return outList;
    }

    // ----------------------------------------------------------------- salida
    private static void Imprimir(List<Contacto> rs, string formato, string descripcion)
    {
        switch (formato)
        {
            case "json": ImprimirJson(rs); break;
            case "csv": ImprimirCsv(rs); break;
            default:
                Console.WriteLine($"\nResultados ({descripcion}): {rs.Count}");
                Console.WriteLine(new string('=', 70));
                foreach (var c in rs)
                {
                    Console.WriteLine($"\nTienda: {c.Nombre} — {c.Tipo}");
                    Console.WriteLine($"Municipio: {c.Municipio} ({c.CodigoPostal})");
                    Console.WriteLine($"Dirección: {c.Direccion}");
                    Console.WriteLine($"Teléfono: {c.Telefono}  Email: {c.Email}");
                    if (c.Horario.Length > 0) Console.WriteLine($"Horario habitual: {c.Horario}");
                    Console.WriteLine($"Persona de referencia: {c.PersonaReferencia}");
                    Console.WriteLine($"Rol: {c.Rol}");
                    if (c.GoogleMaps.Length > 0) Console.WriteLine($"Mapa: {c.GoogleMaps}");
                    if (c.PaginaTienda.Length > 0) Console.WriteLine($"Ficha en compraonline.alcampo.es: {c.PaginaTienda}");
                }
                if (rs.Count == 0) Console.WriteLine("\nSin resultados. Prueba con --listar o con otra palabra (p. ej. Madrid, 28029, hipermercado).");
                break;
        }
    }

    private static void ImprimirJson(List<Contacto> rs)
    {
        Console.WriteLine("[");
        for (int i = 0; i < rs.Count; i++)
        {
            var c = rs[i];
            Console.WriteLine("  {\"nombre\":\"" + Esc(c.Nombre) + "\",\"tipo\":\"" + Esc(c.Tipo) +
                "\",\"municipio\":\"" + Esc(c.Municipio) + "\",\"codigo_postal\":\"" + Esc(c.CodigoPostal) +
                "\",\"direccion\":\"" + Esc(c.Direccion) + "\",\"telefono\":\"" + Esc(c.Telefono) +
                "\",\"email\":\"" + Esc(c.Email) + "\",\"persona_referencia\":\"" + Esc(c.PersonaReferencia) +
                "\",\"rol\":\"" + Esc(c.Rol) + "\",\"horario\":\"" + Esc(c.Horario) +
                "\",\"latitud\":\"" + Esc(c.Latitud) + "\",\"longitud\":\"" + Esc(c.Longitud) +
                "\",\"google_maps\":\"" + Esc(c.GoogleMaps) + "\"}" + (i + 1 < rs.Count ? "," : ""));
        }
        Console.WriteLine("]");
    }

    private static void ImprimirCsv(List<Contacto> rs)
    {
        Console.WriteLine("nombre,tipo,municipio,codigo_postal,direccion,telefono,email,persona_referencia,rol,horario");
        foreach (var c in rs)
            Console.WriteLine(string.Join(",", Csv(c.Nombre), Csv(c.Tipo), Csv(c.Municipio), Csv(c.CodigoPostal),
                Csv(c.Direccion), Csv(c.Telefono), Csv(c.Email), Csv(c.PersonaReferencia), Csv(c.Rol), Csv(c.Horario)));
    }

    private static string Esc(string s) => s.Replace("\\", "\\\\").Replace("\"", "\\\"");
    private static string Csv(string s) => "\"" + s.Replace("\"", "\"\"") + "\"";

    private static void ModoInteractivo(List<Contacto> db)
    {
        Console.WriteLine(Programa + " — modo interactivo (escribe 'salir' para terminar)");
        string? linea;
        while ((linea = Console.ReadLine()) != null)
        {
            linea = linea.Trim();
            if (linea.Length == 0) continue;
            if (linea.Equals("salir", StringComparison.OrdinalIgnoreCase) || linea.Equals("exit", StringComparison.OrdinalIgnoreCase)) break;
            bool pers = linea.ToLowerInvariant().Contains("--persona");
            string q = linea.Replace("--persona", "").Trim();
            var rs = pers ? BuscarPorPersona(db, q, null, null) : Filtrar(db, q, null, null);
            Imprimir(rs, "texto", $"consulta '{q}'");
            Console.Write("\nBuscar> ");
        }
    }

    private static void ImprimirAyuda()
    {
        Console.WriteLine("""
                Uso:
                  AlcampoSearch "<consulta>" [--location <municipio>] [--tipo <tipo>] [--persona] [--formato texto|json|csv]
                  AlcampoSearch --listar [--tipo hipermercado|supermercado|gasolinera] [--location Madrid]
                  AlcampoSearch --interactivo
                  AlcampoSearch --datos <ruta.csv> "<consulta>"

                Ejemplos:
                  AlcampoSearch "Monforte"                 (CC La Vaguada, Madrid)
                  AlcampoSearch "28029"                    (por código postal)
                  AlcampoSearch --tipo hipermercado        (Parquesur, Fuenlabrada, Colmenar Viejo…)
                  AlcampoSearch "Leganés" --tipo hipermercado
                  AlcampoSearch "Dirección" --persona
                  AlcampoSearch "Pablo Iglesias" --formato json

                La “persona de referencia” es el rol institucional (dirección/atención al cliente):
                el localizador oficial de Alcampo no publica nombres personales de directores.
                Ver README.md y GUIA_DIDACTICA.md.
                """);
    }

    private static int Error(string msg)
    {
        Console.Error.WriteLine("Error: " + msg);
        return 2;
    }
}
