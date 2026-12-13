#!/usr/bin/env python3
"""
Genera datos/alcampo_madrid.csv desde el localizador oficial de tiendas de Alcampo.

Fuente verificada el 2026-12-13:
  - Página: https://store-locator.bckts.are.external.alcampo.es/
  - Su JS (js/config.js, js/main-min.js) consulta la API pública de Woosmap
    https://api.woosmap.com/stores/search/?key=...&lat=..&lng=..&limit=30
    con la cabecera Referer del propio localizador (restricción por dominio).
  - La API devuelve por tienda: nombre, tipo (hip/sup/gas), dirección, municipio,
    CP, teléfono, email, horario habitual, coordenadas y enlace a Google Maps.

Este script hace una rejilla de puntos sobre la Comunidad de Madrid, deduplica
por store_id y por dirección+CP, excluye las provincias limítrofes que la
rejilla alcanza (Ávila, Cuenca, Guadalajara, Salamanca, Toledo, Valladolid)
y guarda el resultado con cabecera CSV apta para Java y .NET.

Nota de privacidad: el localizador oficial NO publica nombres personales de
directores/as. Por eso «persona_referencia» guarda el rol institucional
(dirección de tienda / atención al cliente), nunca un nombre inventado.

Uso:  python3 tools/generar_datos.py
"""
import csv
import json
import time
import urllib.request
from collections import Counter
from pathlib import Path

KEY = "woos-e9aea8a9-8bc2-3821-8cdd-e0b0c91aafa4"  # clave pública del localizador
REFERER = "https://store-locator.bckts.are.external.alcampo.es/"
OUT = Path(__file__).resolve().parent.parent / "datos" / "alcampo_madrid.csv"

EXCLUIR_CIUDADES = {"Ávila", "Avila", "Cuenca", "Guadalajara", "Salamanca",
                    "Toledo", "Laguna De Duero", "Tudela De Duero", "Casavieja"}
# Correcciones de municipio cuando la línea de dirección lo evidencia:
FIX_CIUDAD = {
    "sup_895_15408836792148429193": "Móstoles",                # Av. Dos de Mayo, 64 (28934)
    "sup_906_15670950296124155784": "San Fernando de Henares",  # Av. Somorrostro, 46 (28830)
    "sup_ptocode12_9439586966043399178": "Villalbilla",         # ...parques Naturales 28, Villalbilla
    "sup_754_7215039715349599007": "Pozuelo de Alarcón",
    "sup_742_5009707611612860829": "Aravaca (Madrid)",
}
DIAS = ["Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"]  # Woosmap: 1=Lunes … 7=Domingo


def horario_legible(props):
    usual = (props.get("opening_hours") or {}).get("usual") or {}
    vals = []
    for d in "1234567":
        h = usual.get(d)
        if h:
            vals.append((h[0].get("start"), h[0].get("end")))
    if not vals:
        return ""
    if len(set(vals)) == 1:
        return f"Lunes a domingo {vals[0][0]}-{vals[0][1]}"
    partes = [f"{DIAS[i]} {a}-{b}" for i, (a, b) in enumerate(vals)]
    if len(partes) == 7 and len({v for _, v in
                                  [(x.split(" ", 1)[0], x.split(" ", 1)[1]) for x in partes[:5]]}) == 1:
        partes = [f"Lun-Vie {partes[0].split(' ', 1)[1]}", partes[5], partes[6]]
    return ", ".join(partes)


def buscar(lat, lng):
    url = f"https://api.woosmap.com/stores/search/?key={KEY}&lat={lat}&lng={lng}&limit=30"
    req = urllib.request.Request(url, headers={"Referer": REFERER,
                                               "Origin": REFERER.rstrip("/"),
                                               "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=20) as r:
        return json.load(r).get("features", [])


def main():
    tiendas = {}
    lat = 39.95
    while lat <= 40.85:
        lng = -4.65
        while lng <= -2.95:
            for f in buscar(round(lat, 4), round(lng, 4)):
                tiendas[f["properties"]["store_id"]] = f
            time.sleep(0.15)
            lng += 0.14
        lat += 0.11

    filas, vistas = [], set()
    for f in tiendas.values():
        p = f["properties"]
        a = p["address"]
        ciudad = a.get("city", "").strip()
        cp = str(a.get("zipcode", ""))
        if ciudad in EXCLUIR_CIUDADES or not cp.startswith("28"):
            continue
        ciudad = FIX_CIUDAD.get(p["store_id"], ciudad).replace("De ", "de ").replace("Del ", "del ")
        direccion = ", ".join(a.get("lines") or [])
        clave = (direccion.lower(), cp)
        if clave in vistas:
            continue
        vistas.add(clave)
        prefijo, nombre = p["store_id"].split("_")[0], p.get("name", "Alcampo")
        tipo = {"hip": "hipermercado", "gas": "gasolinera"}.get(
            prefijo, "supermercado (Mi Alcampo)" if nombre.lower().startswith("mi alcampo") else "supermercado")
        if prefijo == "hip":
            persona, rol = "Dirección del hipermercado Alcampo", "Dirección de tienda"
        elif prefijo == "gas":
            persona, rol = "Responsable de la gasolinera Alcampo", "Responsable de instalación"
        else:
            persona = "Atención al Cliente Alcampo / Dirección de tienda"
            rol = "Atención al cliente y dirección de tienda"
        coords = f.get("geometry", {}).get("coordinates", [None, None])
        maps = (p.get("user_properties") or {}).get("mapsUri") or f"https://www.google.com/maps?q={coords[1]},{coords[0]}"
        filas.append({
            "id": p["store_id"], "nombre": nombre, "tipo": tipo, "municipio": ciudad,
            "codigo_postal": cp, "direccion": direccion,
            "telefono": (p.get("contact") or {}).get("phone", ""),
            "email": (p.get("contact") or {}).get("email", ""),
            "persona_referencia": persona, "rol": rol, "horario": horario_legible(p),
            "latitud": coords[1] if len(coords) > 1 else "", "longitud": coords[0] if coords else "",
            "google_maps": maps,
            "pagina_tienda": f"https://www.compraonline.alcampo.es/content/{p['store_id']}" if prefijo in ("hip", "sup") else "",
        })

    filas.sort(key=lambda r: (r["municipio"].lower(), r["nombre"].lower(), r["direccion"].lower()))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with OUT.open("w", newline="", encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=list(filas[0].keys()))
        w.writeheader()
        w.writerows(filas)
    print(f"Escritas {len(filas)} filas en {OUT}: {Counter(r['tipo'] for r in filas)}")


if __name__ == "__main__":
    main()
