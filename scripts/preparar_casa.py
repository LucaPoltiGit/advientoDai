"""Recorta los muebles de la casa del juego del 16.

Uso: python scripts/preparar_casa.py "cosas son terminar/juego del 16/Decoracion de habitacion" app/src/main/assets/house [mueble ...]

Con nombres de muebles al final (p. ej. `egg_chair pool`) recorta solo esos y deja el resto del manifest.

Cada hoja trae el mueble 4 veces, en 2 x 2: arriba frente y espalda; abajo de costado, con el frente
mirando a la izquierda y a la derecha. Cada vista se separa por su silueta (no por celdas parejas: los
dibujos no están centrados en su cuarto de hoja), se le saca el fondo blanco y la sombra gris del piso
(la sombra la dibuja la app, igual para todos) y se guarda en furniture/<id>_<vista>.webp. Arma
manifest.json con el tamaño de cada vista.
"""
import json
import os
import sys

import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage

SRC, OUT = sys.argv[1], sys.argv[2]
ONLY = set(sys.argv[3:])

# id (el de FurnitureKind en minúsculas) -> archivo de la hoja.
SHEETS = {
    'bed': 'Cama.jpg',
    'nightstand': 'Mesita de Luz.jpg',
    'cat_bed': 'Cama gato.jpg',
    'fridge': 'Heladera.jpg',
    'stove': 'Cocina.jpg',
    'cat_bowls': 'Comedero gatos.jpg',
    'washer': 'Lavaropas.jpg',
    'toilet': 'Inodoro.jpg',
    'sink': 'Lavamanos.jpg',
    'shower': 'Ducha.jpg',
    'dining_table': 'Mesa.jpg',
    'sofa': 'Sillon de 2 cuerpos.jpg',
    'armchair': 'Sillon de 1 cuerpo.jpg',
    'tv': 'Tele.jpg',
    'bookcase': 'Biblioteca.jpg',
    'desk': 'Escritorio.jpg',
    'bookbinding': 'Mueble de encuadernacion.jpg',
    'wardrobe': 'Placard.jpg',
    'mirror': 'Espejo.jpg',
    'vanity': 'Maquillaje.jpg',
    'egg_chair': 'Silla huevito.jpg',
    'cat_tower': 'Estacion gatos(-).jpg',
    'avocado_tree': 'Arbol palta.jpg',
    'pool': 'Pileta.jpg',
    'lounger': 'Reposera.jpg',
    'counter': 'Mesada de cocina.jpg',
    # Los muebles viejos, con los que empieza la casa.
    'old_mattress': '../Muebles viejos/colchon.jpg',
    'old_crate': '../Muebles viejos/caja.jpg',
    'old_cardboard': '../Muebles viejos/caja_carton_abierta.jpg',
    'old_stove': '../Muebles viejos/anafe.jpg',
    'old_fridge': '../Muebles viejos/heladera.jpg',
    'old_armchair': '../Muebles viejos/sillon.jpg',
    'old_tv': '../Muebles viejos/tele.jpg',
    'old_table': '../Muebles viejos/mesa.jpg',
    'old_toilet': '../Muebles viejos/inodoro.jpg',
    'old_chair': '../Muebles viejos/silla.jpg',
}

# Hojas con una sola vista (se usa de frente para todas).
SINGLE = {'avocado_tree'}
# Hojas con las de costado mal giradas: se usan solo frente y espalda.
FRONT_BACK_ONLY = {'cat_tower'}

# Huecos blancos encerrados que se sacan, a partir de esa cantidad de px (entre los barrotes de las sillas,
# el mimbre de la silla huevito, la manija de la heladera, las ramas del palto...). Los muebles con partes
# blancas (inodoro, placard, lavamanos, lavarropas, mesada, ducha) no: su blanco es el mueble.
HOLES = {
    'dining_table': 30, 'egg_chair': 8, 'fridge': 30, 'avocado_tree': 25, 'pool': 15,
    'desk': 150, 'mirror': 150, 'vanity': 250, 'bookbinding': 120, 'lounger': 120, 'cat_tower': 250,
    'cat_bowls': 250, 'armchair': 120, 'sofa': 120, 'stove': 60, 'bed': 120,
    'old_crate': 60, 'old_table': 60, 'old_chair': 40, 'old_toilet': 60, 'old_armchair': 60, 'old_tv': 60,
}

# Muebles con partes blancas o gris claro abajo (también la manija de la heladera y las patas de la pileta):
# de la sombra se saca solo lo que toca el fondo.
# Con vidrio: cuánto se ve lo de atrás (0 nada, 1 todo).
SEE_THROUGH = {'shower'}
GLASS = 0.62
# Entre qué alturas está el vidrio de cada vista (fracción del alto): arriba del frente hay azulejos, abajo
# está la bandeja y atrás es un panel.
GLASS_ZONE = {'front': (0.24, 0.75), 'left': (0, 0.75), 'right': (0, 0.75), 'back': (0, 0.2)}
WHITE_BASE = {'fridge', 'pool', 'toilet', 'sink', 'washer', 'wardrobe', 'counter', 'shower', 'vanity', 'tv', 'cat_tower', 'cat_bed', 'mirror',
              'old_mattress', 'old_toilet', 'old_chair', 'old_stove', 'old_tv', 'old_table', 'old_armchair'}
# La sombra del palto es un aro un poco tostado (agarra color de la tierra).
SHADOW_SAT = {'avocado_tree': 32, 'dining_table': 24}
SHADOW_ZONE = 0.24  # la sombra está en la franja de abajo de cada vista (fracción del alto)
# Sin partes blancas y con sombra a la vista más arriba (entre los barrotes de las sillas): todo el alto.
SHADOW_ZONE_BY_KEY = {'dining_table': 1.0}


def drop_shadow(key, a, al):
    """Saca la sombra gris del piso que quedó: gris claro casi sin color, en la franja de abajo, que toca
    el fondo o (en los muebles sin partes blancas) queda encerrada, como dentro de la base de la silla huevito."""
    lum = a.mean(axis=2)
    sat = a.max(axis=2) - a.min(axis=2)
    gray = (sat <= SHADOW_SAT.get(key, 14)) & (lum >= 188) & (lum <= 242)
    zone = np.zeros(al.shape, bool)
    zone[int(al.shape[0] * (1 - SHADOW_ZONE_BY_KEY.get(key, SHADOW_ZONE))):] = True
    clear = al < 0.05
    cand = (gray & zone) | clear
    lab, n = ndimage.label(cand)
    touching = set(np.unique(lab[clear])) - {0}
    remove = np.isin(lab, list(touching)) & ~clear
    if key not in WHITE_BASE:
        lab2, n2 = ndimage.label(gray & zone & ~remove)
        if n2:
            sizes = ndimage.sum(np.ones_like(al), lab2, range(1, n2 + 1))
            remove |= np.isin(lab2, [i + 1 for i, sz in enumerate(sizes) if sz >= 30])
    out = al.copy()
    out[remove] = 0
    ring = ndimage.binary_dilation(remove, iterations=1) & ~remove
    out[ring] *= 0.5
    return out, remove


VIEWS = ['front', 'back', 'left', 'right']  # cuartos: arriba izq, arriba der, abajo izq, abajo der
MAX_WIDTH = 420  # px de la vista más ancha: alcanza para un mueble de 3 celdas en pantalla


def matte(a, solid, clear, holes_min):
    """Saca el blanco conectado al borde (y la sombra gris clara, que lo toca). Borde suave sin halo."""
    d = np.abs(a - 255).max(axis=2)
    near = d < solid
    lab, _ = ndimage.label(near)
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    bg = np.isin(lab, list(border))
    if holes_min:
        quiet = d < 10
        hl, n = ndimage.label(quiet & ~bg)
        if n:
            areas = ndimage.sum(quiet, hl, range(1, n + 1))
            big = [i + 1 for i, s in enumerate(areas) if s >= holes_min]
            bg |= ndimage.binary_dilation(np.isin(hl, big), iterations=1) & near
    soft = np.clip((d - clear) / (solid - clear), 0, 1)
    edge = ndimage.binary_dilation(bg, iterations=3) & ~bg
    alpha = np.where(bg, 0.0, np.where(edge, soft, 1.0))
    solid_px = alpha >= 0.999
    _, (iy, ix) = ndimage.distance_transform_edt(~solid_px, return_indices=True)
    rgb = np.where((alpha < 0.999)[..., None], a[iy, ix], a)
    alpha = np.minimum(alpha, ndimage.gaussian_filter(alpha, 0.6) * 1.15)
    return rgb, np.clip(alpha, 0, 1)


def views(rgb, alpha, single):
    """Separa las vistas: cada mancha va al cuarto de hoja donde cae su centro."""
    h, w = alpha.shape
    fg = alpha > 0.5
    # Las partes de una vista (patas, sillas) se juntan con un engorde; las vistas están lejos entre sí.
    lab, n = ndimage.label(ndimage.binary_dilation(fg, iterations=10))
    groups = {v: np.zeros_like(fg) for v in VIEWS}
    for i in range(1, n + 1):
        part = (lab == i) & fg
        if part.sum() < 300:
            continue
        ys, xs = np.where(part)
        if single:
            groups['front'] |= part
            continue
        q = (1 if xs.mean() > w / 2 else 0) + (2 if ys.mean() > h / 2 else 0)
        groups[VIEWS[q]] |= part
    out = {}
    for v, mask in groups.items():
        if not mask.any():
            continue
        keep = ndimage.binary_dilation(mask, iterations=3)
        ys, xs = np.where(mask)
        y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
        al = np.where(keep, alpha, 0.0)[y0:y1, x0:x1]
        out[v] = (rgb[y0:y1, x0:x1], al)
    return out


def see_through(a, al, view):
    """El vidrio (lo celeste claro) semitransparente: se ve la pared del ambiente. Caños, azulejos, marco y
    juntas, que son grises o más oscuros, quedan igual, y también la bandeja del piso. El celeste se mide
    suavizado, porque la imagen comprimida lo trae en bloques."""
    rgb = a.astype(np.float32)
    soft = np.asarray(Image.fromarray(a.astype(np.uint8)).filter(ImageFilter.GaussianBlur(5))).astype(np.float32)
    blue = np.clip((soft[..., 2] - soft[..., 0] - 6.5) / 4, 0, 1)
    light = np.clip((rgb.min(axis=2) - 196) / 14, 0, 1)
    top, bottom = GLASS_ZONE[view]
    y = np.arange(a.shape[0])[:, None] / a.shape[0]
    zone = np.clip((bottom - y) / 0.01, 0, 1) * (y >= top)
    return al * (1 - GLASS * blue * light * zone)


def solid_inside(al):
    """Todo lo que queda adentro del contorno, opaco: la base blanca se borraba junto con la sombra."""
    line = ndimage.binary_closing(np.pad(al > 0.35, 4), structure=np.ones((3, 3)), iterations=2)
    return np.where(ndimage.binary_fill_holes(line)[4:-4, 4:-4], 1.0, al)


def main():
    old = [n for k, n in SHEETS.items() if '(-)' in n and k != 'cat_tower']
    assert not old, f'hojas viejas (-) en uso: {old}'
    os.makedirs(os.path.join(OUT, 'furniture'), exist_ok=True)
    manifest = {}
    manifest_path = os.path.join(OUT, 'manifest.json')
    if ONLY and os.path.exists(manifest_path):
        with open(manifest_path, encoding='utf-8') as f:
            manifest = json.load(f)['furniture']
    for key, name in SHEETS.items():
        if ONLY and key not in ONLY:
            continue
        path = os.path.join(SRC, name)
        if not os.path.exists(path):
            print('falta', name)
            continue
        a = np.asarray(Image.open(path).convert('RGB')).astype(int)
        rgb, alpha = matte(a, solid=48, clear=14, holes_min=HOLES.get(key, 0))
        found = views(rgb, alpha, key in SINGLE)
        if key in FRONT_BACK_ONLY:
            found = {v: found[v] for v in ('front', 'back') if v in found}
        widest = max(c.shape[1] for c, _ in found.values())
        scale = min(1.0, MAX_WIDTH / widest)
        entry = {}
        for v, (c, al) in found.items():
            al, _ = drop_shadow(key, c, al)
            if key in SEE_THROUGH:
                al = see_through(c, solid_inside(al), v)
            img = Image.fromarray(np.dstack([c, al * 255]).astype(np.uint8), 'RGBA')
            if scale < 1:
                img = img.resize((round(img.width * scale), round(img.height * scale)), Image.LANCZOS)
            asset = f'furniture/{key}_{v}.webp'
            img.save(os.path.join(OUT, asset), 'WEBP', quality=90, method=6)
            entry[v] = {'asset': f'house/{asset}', 'width': img.width, 'height': img.height}
        manifest[key] = entry
        print(key, {v: (e['width'], e['height']) for v, e in entry.items()})
    manifest = {k: manifest[k] for k in SHEETS if k in manifest}
    with open(manifest_path, 'w', encoding='utf-8') as f:
        json.dump({'furniture': manifest}, f, indent=1)
    print('listo')


if __name__ == '__main__':
    main()
