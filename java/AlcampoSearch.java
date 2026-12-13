import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.*;

/**
 * Páginas Amarillas de los Alcampo de Madrid — Versión Java (Linux).
 *
 * Busca tiendas Alcampo de la Comunidad de Madrid en datos/alcampo_madrid.csv
 * (generado desde el localizador oficial de Alcampo, ver tools/generar_datos.py).
 *
 * Uso:
 *   java AlcampoSearch "Monforte" [--location Madrid] [--tipo supermercado]
 *   java AlcampoSearch "Leganés" --tipo hipermercado
 *   java AlcampoSearch "Dirección" --persona
 *   java AlcampoSearch --listar --tipo hipermercado
 *   java AlcampoSearch --interactivo
 *
 * Códigos de salida: 0 = hay resultados, 1 = sin resultados, 2 = error de uso/datos.
 */
public class AlcampoSearch {

    public record Contacto(String id, String nombre, String tipo, String municipio,
                           String codigoPostal, String direccion, String telefono,
                           String email, String personaReferencia, String rol,
                           String horario, String latitud, String longitud,
                           String googleMaps, String paginaTienda) {}

    static final String PROGRAMA = "Páginas Amarillas de los Alcampo de Madrid — Java (Linux)";

    public static void main(String[] args) {
        try {
            List<Contacto> db = null;
            String query = "";
            String location = null, tipo = null, formato = "texto", datosRuta = null;
            boolean persona = false, listar = false, interactivo = false;

            for (int i = 0; i < args.length; i++) {
                String a = args[i];
                switch (a) {
                    case "--help", "-h", "--ayuda" -> { imprimirAyuda(); return; }
                    case "--location", "--localidad", "--municipio", "-l" -> {
                        if (i + 1 >= args.length) { error("--location necesita un valor"); return; }
                        location = args[++i];
                    }
                    case "--tipo", "-t" -> {
                        if (i + 1 >= args.length) { error("--tipo necesita un valor"); return; }
                        tipo = args[++i];
                    }
                    case "--formato" -> {
                        if (i + 1 >= args.length) { error("--formato necesita texto|json|csv"); return; }
                        formato = args[++i].toLowerCase(Locale.ROOT);
                    }
                    case "--datos" -> {
                        if (i + 1 >= args.length) { error("--datos necesita una ruta"); return; }
                        datosRuta = args[++i];
                    }
                    case "--persona", "-p" -> {
                        persona = true;
                        // "--persona Dirección": el término puede ir detrás de la bandera.
                        if (i + 1 < args.length && !args[i + 1].startsWith("--") && query.isEmpty()) {
                            // Se consume solo si aún no hay consulta; si ya la hay, el
                            // siguiente argumento suelto se une a la consulta (ver abajo).
                        } else if (i + 1 < args.length && !args[i + 1].startsWith("--") && !query.isEmpty()) {
                            query = query + " " + args[++i];
                        }
                    }
                    case "--listar", "--list", "--todos" -> listar = true;
                    case "--interactivo", "-i" -> interactivo = true;
                    default -> {
                        if (a.startsWith("--")) { error("Opción desconocida: " + a); imprimirAyuda(); System.exit(2); }
                        query = query.isEmpty() ? a : query + " " + a;
                    }
                }
            }

            db = cargarDatos(datosRuta);
            if (db.isEmpty()) {
                System.err.println("Aviso: no se encontró ningún registro en el CSV de datos.");
            }

            if (interactivo) {
                modoInteractivo(db);
                return;
            }

            if (!listar && query.isEmpty() && location == null && tipo == null) {
                System.out.println(PROGRAMA);
                System.out.println("=".repeat(70));
                System.out.println("Registros cargados: " + db.size() + "  (hipermercados, supermercados, Mi Alcampo y gasolineras de la Comunidad de Madrid)");
                imprimirAyuda();
                return;
            }

            List<Contacto> resultados = listar
                    ? filtrar(db, "", location, tipo)
                    : (persona ? buscarPorPersona(db, query, location, tipo)
                               : filtrar(db, query, location, tipo));

            imprimir(resultados, formato, persona ? "persona '" + query + "'" : "consulta '" + query + "'");
            System.exit(resultados.isEmpty() ? 1 : 0);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    // ------------------------------------------------------------------ datos
    static List<Contacto> cargarDatos(String rutaExplicita) throws IOException {
        Path ruta = localizarCsv(rutaExplicita);
        if (ruta == null) {
            throw new IOException("No se encuentra alcampo_madrid.csv. "
                    + "Ponlo en <raíz>/datos/ o indica --datos <ruta> o la variable PAGINAS_AMARILLAS_DATOS.");
        }
        List<List<String>> filas = parseCsv(Files.readString(ruta, StandardCharsets.UTF_8));
        List<Contacto> lista = new ArrayList<>();
        if (filas.isEmpty()) return lista;
        List<String> cab = filas.get(0);
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < cab.size(); i++) idx.put(cab.get(i).trim(), i);
        for (int r = 1; r < filas.size(); r++) {
            List<String> c = filas.get(r);
            if (c.size() < 2) continue;
            lista.add(new Contacto(
                    get(c, idx, "id"), get(c, idx, "nombre"), get(c, idx, "tipo"),
                    get(c, idx, "municipio"), get(c, idx, "codigo_postal"),
                    get(c, idx, "direccion"), get(c, idx, "telefono"), get(c, idx, "email"),
                    get(c, idx, "persona_referencia"), get(c, idx, "rol"),
                    get(c, idx, "horario"), get(c, idx, "latitud"), get(c, idx, "longitud"),
                    get(c, idx, "google_maps"), get(c, idx, "pagina_tienda")));
        }
        return lista;
    }

    static String get(List<String> fila, Map<String, Integer> idx, String col) {
        Integer i = idx.get(col);
        return (i != null && i < fila.size()) ? fila.get(i).trim() : "";
    }

    static Path localizarCsv(String explicita) {
        List<Path> candidatos = new ArrayList<>();
        if (explicita != null && !explicita.isBlank()) candidatos.add(Path.of(explicita));
        String env = System.getenv("PAGINAS_AMARILLAS_DATOS");
        if (env != null && !env.isBlank()) candidatos.add(Path.of(env));
        Path cwd = Path.of("").toAbsolutePath();
        candidatos.add(cwd.resolve("datos/alcampo_madrid.csv"));
        candidatos.add(cwd.resolve("../datos/alcampo_madrid.csv"));
        candidatos.add(cwd.resolve("alcampo_madrid.csv"));
        try {
            Path code = Path.of(AlcampoSearch.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            Path dir = Files.isDirectory(code) ? code : code.getParent();
            for (Path p = dir; p != null; p = p.getParent()) {
                candidatos.add(p.resolve("datos/alcampo_madrid.csv"));
                candidatos.add(p.resolve("alcampo_madrid.csv"));
                if (p.getParent() == null) break;
            }
        } catch (Exception ignored) { /* se siguen probando el resto de rutas */ }
        for (Path c : candidatos) if (Files.isRegularFile(c)) return c;
        return null;
    }

    /** Parser CSV mínimo que respeta comillas y comillas dobles escapadas (""). */
    static List<List<String>> parseCsv(String texto) {
        List<List<String>> filas = new ArrayList<>();
        List<String> fila = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean enComillas = false;
        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);
            if (enComillas) {
                if (ch == '"') {
                    if (i + 1 < texto.length() && texto.charAt(i + 1) == '"') { campo.append('"'); i++; }
                    else enComillas = false;
                } else campo.append(ch);
            } else if (ch == '"' && campo.isEmpty()) {
                enComillas = true;
            } else if (ch == ',') {
                fila.add(campo.toString()); campo.setLength(0);
            } else if (ch == '\n' || ch == '\r') {
                if (ch == '\r' && i + 1 < texto.length() && texto.charAt(i + 1) == '\n') i++;
                fila.add(campo.toString()); campo.setLength(0);
                filas.add(new ArrayList<>(fila)); fila.clear();
            } else campo.append(ch);
        }
        if (campo.length() > 0 || !fila.isEmpty()) { fila.add(campo.toString()); filas.add(fila); }
        filas.removeIf(f -> f.size() == 1 && f.get(0).isBlank());
        return filas;
    }

    // --------------------------------------------------------------- búsqueda
    static String normalizar(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    static List<Contacto> filtrar(List<Contacto> db, String query, String location, String tipo) {
        String q = normalizar(query), loc = normalizar(location), tip = normalizar(tipo);
        List<Contacto> out = new ArrayList<>();
        for (Contacto c : db) {
            String todo = normalizar(String.join(" ", c.nombre(), c.tipo(), c.municipio(),
                    c.codigoPostal(), c.direccion(), c.telefono(), c.email(), c.id()));
            if (!q.isEmpty() && !todo.contains(q)) continue;
            if (!loc.isEmpty() && !normalizar(c.municipio() + " " + c.direccion() + " " + c.codigoPostal()).contains(loc)) continue;
            if (!tip.isEmpty() && !normalizar(c.tipo()).contains(tip) && !tip.contains(normalizar(c.tipo()))) continue;
            out.add(c);
        }
        return out;
    }

    static List<Contacto> buscarPorPersona(List<Contacto> db, String query, String location, String tipo) {
        String q = normalizar(query);
        List<Contacto> out = new ArrayList<>();
        for (Contacto c : filtrar(db, "", location, tipo)) {
            String s = normalizar(c.personaReferencia() + " " + c.rol());
            if (q.isEmpty() || s.contains(q)) out.add(c);
        }
        return out;
    }

    // ----------------------------------------------------------------- salida
    static void imprimir(List<Contacto> rs, String formato, String descripcion) {
        switch (formato) {
            case "json" -> imprimirJson(rs);
            case "csv" -> imprimirCsv(rs);
            default -> {
                System.out.println("\nResultados (" + descripcion + "): " + rs.size());
                System.out.println("=".repeat(70));
                for (Contacto c : rs) {
                    System.out.println("\nTienda: " + c.nombre() + " — " + c.tipo());
                    System.out.println("Municipio: " + c.municipio() + " (" + c.codigoPostal() + ")");
                    System.out.println("Dirección: " + c.direccion());
                    System.out.println("Teléfono: " + c.telefono() + "  Email: " + c.email());
                    if (!c.horario().isBlank()) System.out.println("Horario habitual: " + c.horario());
                    System.out.println("Persona de referencia: " + c.personaReferencia());
                    System.out.println("Rol: " + c.rol());
                    if (!c.googleMaps().isBlank()) System.out.println("Mapa: " + c.googleMaps());
                    if (!c.paginaTienda().isBlank()) System.out.println("Ficha en compraonline.alcampo.es: " + c.paginaTienda());
                }
                if (rs.isEmpty()) System.out.println("\nSin resultados. Prueba con --listar o con otra palabra (p. ej. Madrid, 28029, hipermercado).");
            }
        }
    }

    static void imprimirJson(List<Contacto> rs) {
        System.out.println("[");
        for (int i = 0; i < rs.size(); i++) {
            Contacto c = rs.get(i);
            System.out.printf(Locale.ROOT,
                "  {\"nombre\":\"%s\",\"tipo\":\"%s\",\"municipio\":\"%s\",\"codigo_postal\":\"%s\",\"direccion\":\"%s\",\"telefono\":\"%s\",\"email\":\"%s\",\"persona_referencia\":\"%s\",\"rol\":\"%s\",\"horario\":\"%s\",\"latitud\":\"%s\",\"longitud\":\"%s\",\"google_maps\":\"%s\"}%s%n",
                esc(c.nombre()), esc(c.tipo()), esc(c.municipio()), esc(c.codigoPostal()), esc(c.direccion()),
                esc(c.telefono()), esc(c.email()), esc(c.personaReferencia()), esc(c.rol()), esc(c.horario()),
                esc(c.latitud()), esc(c.longitud()), esc(c.googleMaps()), i + 1 < rs.size() ? "," : "");
        }
        System.out.println("]");
    }

    static void imprimirCsv(List<Contacto> rs) {
        System.out.println("nombre,tipo,municipio,codigo_postal,direccion,telefono,email,persona_referencia,rol,horario");
        for (Contacto c : rs) {
            System.out.println(String.join(",", csv(c.nombre()), csv(c.tipo()), csv(c.municipio()),
                    csv(c.codigoPostal()), csv(c.direccion()), csv(c.telefono()), csv(c.email()),
                    csv(c.personaReferencia()), csv(c.rol()), csv(c.horario())));
        }
    }

    static String esc(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
    static String csv(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }

    static void modoInteractivo(List<Contacto> db) {
        System.out.println(PROGRAMA + " — modo interactivo (escribe 'salir' para terminar)");
        Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);
        while (true) {
            System.out.print("\nBuscar> ");
            if (!sc.hasNextLine()) break;
            String linea = sc.nextLine().trim();
            if (linea.isEmpty()) continue;
            if (linea.equalsIgnoreCase("salir") || linea.equalsIgnoreCase("exit")) break;
            boolean pers = linea.toLowerCase(Locale.ROOT).contains("--persona");
            String q = linea.replace("--persona", "").trim();
            List<Contacto> rs = pers ? buscarPorPersona(db, q, null, null) : filtrar(db, q, null, null);
            imprimir(rs, "texto", "consulta '" + q + "'");
        }
    }

    static void imprimirAyuda() {
        System.out.println("""
                Uso:
                  java AlcampoSearch "<consulta>" [--location <municipio>] [--tipo <tipo>] [--persona] [--formato texto|json|csv]
                  java AlcampoSearch --listar [--tipo hipermercado|supermercado|gasolinera] [--location Madrid]
                  java AlcampoSearch --interactivo
                  java AlcampoSearch --datos <ruta.csv> "<consulta>"

                Ejemplos:
                  java AlcampoSearch "Monforte"                 (CC La Vaguada, Madrid)
                  java AlcampoSearch "28029"                    (por código postal)
                  java AlcampoSearch --tipo hipermercado        (Parquesur, Fuenlabrada, Colmenar Viejo…)
                  java AlcampoSearch "Leganés" --tipo hipermercado
                  java AlcampoSearch "Dirección" --persona
                  java AlcampoSearch "Pablo Iglesias" --formato json

                La “persona de referencia” es el rol institucional (dirección/atención al cliente):
                el localizador oficial de Alcampo no publica nombres personales de directores.
                Ver README.md y GUIA_DIDACTICA.md.""");
    }

    static void error(String msg) {
        System.err.println("Error: " + msg);
        System.exit(2);
    }
}
