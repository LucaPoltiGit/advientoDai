"""Prepara las animaciones de usar los muebles de la casa de AlmePist (el juego del 16).

Uso: py -3.12 scripts/preparar_animaciones_casa.py "cosas son terminar/juego del 16/Animacion habitacion" app/src/main/assets/house

Cada hoja trae 16 cuadros en 4 x 4, sobre fondo blanco. Para cada una:
- corre los cuadros para que el mueble quede quieto (no caen siempre en el mismo lugar de su celda);
- saca el fondo: la sombra y los brillos quedan semitransparentes, porque la ventanita de la app dibuja
  atrás la pared y el piso del ambiente;
- guarda animations/<clave>.webp y su lugar en animations.json: la entrada (una vez) y el bucle.

La clave es la de FurnitureKind o, si cada gato tiene su hoja, <mueble>_<habitante>. Para sumar una:
dejar la hoja en la carpeta, agregarla a SHEETS y correr el script. Con claves al final prepara solo esas.
"""
import json
import os
import sys
from multiprocessing import Pool

import numpy as np
from PIL import Image
from scipy import ndimage

SRC, OUT = sys.argv[1], sys.argv[2]
ONLY = sys.argv[3:]
GRID = 4
FRAME = 320  # px de cada cuadro en la app
WHITE = 250


def run(a, b):
    return list(range(a, b + 1))


# clave -> (hoja, cuadros de la entrada, cuadros del bucle, fps de la entrada, fps del bucle).
# Se saltean los cuadros que no encajan: sin el mueble, con la puerta para el otro lado, sin la olla o con
# el mueble en otro lugar (el inodoro).
SHEETS = {
    'bed': ('Cama.jpg', run(0, 8), [11, 12, 14, 15], 4, 1.5),
    'nightstand': ('Mesita_de_luz.jpg', run(0, 7), [10, 11, 13, 14, 15, 12], 5, 2.5),
    'cat_bed_pistacho': ('Cama_gato_pistacho.jpg', run(1, 6), run(7, 15), 4, 2),
    'cat_bed_almendra': ('Cama_gato_almendra.jpg', run(1, 6), run(7, 15), 4, 2),
    'fridge': ('Heladera.jpg', [0, 1, 5, 6, 7, 8, 9], [11, 11, 12, 12], 4, 2),
    'stove': ('Cocina.jpg', [0, 1, 2, 3, 6, 7, 8], run(9, 15), 4, 5),
    'cat_bowls_pistacho': ('Comedero_gatos_Pistacho.jpg', run(1, 3), run(4, 15), 4, 4),
    'cat_bowls_almendra': ('Comedero_gatos_Almendra.jpg', run(1, 4), run(5, 15), 4, 4),
    'washer': ('Lavaropa.jpg', [0, 2, 3, 4, 6, 7], run(8, 14), 4, 6),
    'toilet': ('inodoro.jpg', run(2, 7), [8, 9, 10, 11, 12, 14], 4, 3),
    'shower': ('Ducha.jpg', [0, 2, 3, 4, 5, 6, 7], run(8, 15), 4, 5),
    'dining_table': ('Mesa.jpg', run(0, 3), [4, 8, 9, 10, 11, 12, 13, 14, 15], 4, 3),
    'sofa': ('sillon_2_cuerpos.jpg', run(0, 6), [7, 8, 9, 11, 12, 13, 15], 4, 2),
    'armchair': ('sillon_1_cuerpo.jpg', [0, 2, 3, 4, 5], run(6, 15), 4, 4),
    'tv': ('Tele.jpg', run(0, 7), run(8, 15), 4, 3),
    'bookcase': ('Biblioteca.jpg', run(0, 7), run(8, 15), 4, 2.5),
    'desk': ('Compu.jpg', run(0, 7), run(8, 15), 4, 5),
    'bookbinding': ('Mueble_encuadernacion.jpg', run(0, 3), run(4, 15), 4, 4),
    'wardrobe': ('Ropero.jpg', run(0, 11), run(12, 15), 4, 2.5),
    'mirror': ('Espejo.jpg', run(0, 2), run(3, 15), 4, 3),
    'vanity': ('Maquillaje.jpg', run(0, 3), run(5, 15), 4, 3.5),
    'egg_chair': ('Huevito.jpg', run(3, 9), [10, 11, 12, 14, 15], 4, 2),
    'cat_tower': ('Estacion_gatos.jpg', run(0, 5), run(6, 15), 4, 5),
    'avocado_tree': ('Arbol_palta.jpg', run(0, 3), [4, 5, 6, 7, 8, 9, 10, 11, 13], 4, 3.5),
    'pool': ('Pileta.jpg', run(0, 7), run(8, 15), 4, 3),
    'lounger': ('Reposera.jpg', run(0, 3), [4, 5, 6, 7, 8, 10, 11, 12, 13, 14], 4, 3),
    'counter': ('Mesada.jpg', run(0, 12), [13, 14, 15, 14], 4, 2),
}
PENDING = {'sink': 'Lavamanos.jpg'}

# Muebles (o gatos) blancos: ahí el fondo se busca con más cuidado, porque si no se come el dibujo.
PALE = {'cat_tower', 'shower', 'toilet', 'washer', 'wardrobe', 'cat_bowls_pistacho', 'cat_bowls_almendra',
        'cat_bed_almendra', 'pool', 'vanity', 'sofa', 'counter', 'nightstand', 'bed', 'mirror', 'avocado_tree'}
# Huecos blancos encerrados (entre patas, barrotes o brazos) que se abren: área mínima y máxima, en px de
# la hoja. En los muebles blancos, ninguno salvo los de acá.
HOLES_DEFAULT = (22, 100_000)
HOLES = {'washer': (60, 900), 'vanity': (40, 100_000), 'pool': (25, 100_000), 'sofa': (40, 400), 'counter': (60, 1500),
         'cat_tower': (60, 100_000), 'nightstand': (30, 200), 'mirror': (25, 2000), 'avocado_tree': (6, 100_000), 'cat_bowls_pistacho': (12, 2000)}
# Los huecos se abren solo a la izquierda de esta parte de la celda (a la derecha está la fuente blanca).
HOLES_LEFT_OF = {'cat_bowls_pistacho': 0.6}
# Parte de abajo de la celda donde el fondo es solo blanco puro: la mesada es crema y llega hasta el borde.
CREAM_TO_THE_EDGE = {'counter': 0.6}
# Hojas que ya vienen alineadas (el buscador se confunde: hay más Dai que mueble).
ALIGNED = {'tv'}
# Con un resplandor de color alrededor (no es gris): también es fondo, pero semitransparente.
GLOW = {'nightstand', 'egg_chair'}
MARGIN = 4
REACH = 32  # cuánto se busca el corrimiento, en px de la hoja


def moved(a, dx, dy):
    """[a] corrida, rellenando con blanco."""
    h, w = a.shape[:2]
    out = np.full_like(a, 255)
    out[max(0, dy):h + min(0, dy), max(0, dx):w + min(0, dx)] = a[max(0, -dy):h + min(0, -dy), max(0, -dx):w + min(0, -dx)]
    return out


def shift_to(gray, ref):
    """El corrimiento (dx, dy) con el que más px dibujados de [gray] caen sobre uno igual de [ref]. El
    mueble es igual en todos los cuadros y Dai no, así que gana el mueble. Primero a media resolución."""
    def search(g, r, xs, ys):
        drawn = r < 235
        best, at = -1, (0, 0)
        for dy in ys:
            for dx in xs:
                score = int(((np.abs(moved(g, dx, dy) - r) < 14) & drawn).sum())
                if score > best:
                    best, at = score, (dx, dy)
        return at
    half = REACH // 2
    dx, dy = search(gray[::2, ::2], ref[::2, ::2], range(-half, half + 1), range(-half, half + 1))
    return search(gray, ref, range(2 * dx - 2, 2 * dx + 3), range(2 * dy - 2, 2 * dy + 3))


def unwhite(rgb):
    """Lo que, puesto sobre blanco, se ve como [rgb]: una sombra gris pasa a negro semitransparente."""
    c = rgb.astype(np.float32) / 255
    alpha = 1 - c.min(axis=2)
    color = np.where(alpha[..., None] > 0.001, (c - (1 - alpha[..., None])) / np.maximum(alpha[..., None], 0.001), 0)
    return np.clip(color, 0, 1), alpha


def cut(key, rgb):
    """[rgb] sin el fondo blanco, en RGBA."""
    low = rgb.min(axis=2).astype(int)
    high = rgb.max(axis=2).astype(int)
    pale = key in PALE
    h, w = low.shape
    row = np.arange(h)[:, None]
    r, g, b = (rgb[..., i].astype(int) for i in range(3))
    # Las sombras son grises y, abajo de los pies, beige.
    backdrop = (low >= 196) & (high - low <= 12) if pale else (low >= 190) & (high - low <= 12 + (255 - high) * 0.6)
    bottom = row > np.flatnonzero((low < 200).any(axis=1)).max() - 0.16 * h
    if pale:
        backdrop |= bottom & (low >= 165) & (high - low <= 45) & (high - low >= 6) & (r >= g) & (g >= b)
    if key in CREAM_TO_THE_EDGE:
        backdrop &= (row < CREAM_TO_THE_EDGE[key] * h) | (low >= 254)
    if key in GLOW:
        backdrop |= (r >= 244) & (g >= 226) & (b >= 120) & (r >= g) & (g >= b)
    labels, count = ndimage.label(backdrop, structure=None if pale else np.ones((3, 3)))
    border = np.unique(np.concatenate([labels[0], labels[-1], labels[:, 0], labels[:, -1]]))
    outside = np.isin(labels, border[border > 0])
    index = range(1, count + 1)
    areas = ndimage.sum_labels(np.ones_like(low), labels, index)
    tops = ndimage.maximum(low, labels, index)
    white = ndimage.sum_labels(low >= WHITE, labels, index)
    smallest, largest = HOLES.get(key, (1, 0) if pale else HOLES_DEFAULT)
    holes = (areas >= smallest) & (areas <= largest) & (tops >= 254) & (white >= areas * 0.35)
    if key in HOLES_LEFT_OF and count:
        centers = np.array(ndimage.center_of_mass(np.ones_like(low), labels, index))
        holes &= centers[:, 1] < REACH + (w - 2 * REACH) * HOLES_LEFT_OF[key]
    outside |= np.isin(labels, np.flatnonzero(holes) + 1)
    # Motitas: lo casi blanco pegado al fondo también es fondo, y lo dibujado suelto de pocos px no es nada.
    light = (low >= (238 if pale else 226)) & (high - low <= 22)
    outside |= ndimage.binary_dilation(outside, iterations=1 if pale else 2) & light & (backdrop | (key not in CREAM_TO_THE_EDGE))
    islands, n = ndimage.label(~outside, structure=np.ones((3, 3)))
    sizes = ndimage.sum_labels(np.ones_like(low), islands, range(1, n + 1))
    outside |= np.isin(islands, np.flatnonzero(sizes < 14) + 1)
    color, soft = unwhite(rgb)
    soft = np.where(soft < 0.025, 0, soft)
    out_color = np.where(outside[..., None], color, rgb / 255)
    alpha = np.where(outside, soft, 1.0)
    # Borde suavizado: los px pegados al fondo son mezcla de blanco y contorno. Se les pone el color más
    # oscuro que tengan al lado y la parte de contorno que tenían.
    edge = ~outside & ndimage.binary_dilation(outside, iterations=1)
    inner = np.where(outside, 999, low)
    size = 3
    pad = np.pad(inner, 1, constant_values=999)
    stack = np.stack([pad[1 + dy:1 + dy + h, 1 + dx:1 + dx + w] for dy in (-1, 0, 1) for dx in (-1, 0, 1)])
    best = stack.argmin(axis=0)
    dark = stack.min(axis=0)
    ys, xs = np.mgrid[0:h, 0:w]
    ny = np.clip(ys + best // size - 1, 0, h - 1)
    nx = np.clip(xs + best % size - 1, 0, w - 1)
    cover = np.clip((255 - low) / np.maximum(255 - dark, 1), 0, 1)
    alpha = np.where(edge, cover, alpha)
    out_color = np.where(edge[..., None], rgb[ny, nx] / 255, out_color)
    return np.dstack([out_color, alpha]).astype(np.float32)


def scaled(rgba, box, size):
    """Recorta el cuadrado [box] y lo escala con el alfa premultiplicado (así no aparece un borde claro)."""
    pre = np.dstack([rgba[..., :3] * rgba[..., 3:], rgba[..., 3]])
    planes = [Image.fromarray(pre[..., i]).crop(box).resize((size, size), Image.LANCZOS) for i in range(4)]
    a = np.clip(np.asarray(planes[3]), 0, 1)
    rgb = np.stack([np.asarray(p) for p in planes[:3]], axis=2) / np.maximum(a[..., None], 1e-3)
    return Image.fromarray((np.clip(np.dstack([rgb, a]), 0, 1) * 255 + 0.5).astype(np.uint8), 'RGBA')


def build(key, name, used):
    img = Image.open(os.path.join(SRC, name)).convert('RGB')
    cw, ch = img.width // GRID, img.height // GRID
    sheet = np.asarray(img)
    cells = [sheet[r * ch:(r + 1) * ch, c * cw:(c + 1) * cw] for r in range(GRID) for c in range(GRID)]
    # Los bordes de una imagen comprimida no son blanco puro: se limpian para que no se vea la celda.
    cells = [np.where((c.min(axis=2) > 246)[..., None], 255, c).astype(np.uint8) for c in cells]
    # Margen blanco: al correr un cuadro no se corta a Dai cuando llega caminando por el borde.
    cells = [np.pad(c, ((REACH, REACH), (REACH, REACH), (0, 0)), constant_values=255) for c in cells]
    ref = cells[-1].mean(axis=2)
    shifts = {i: (0, 0) if key in ALIGNED else shift_to(cells[i].mean(axis=2), ref) for i in used}
    frames = [cut(key, moved(cells[i], *shifts[i])) for i in used]
    # El mismo cuadrado para todos, apoyado abajo y centrado: se ve lo más grande posible.
    drawn = np.any([f[..., 3] > 0.3 for f in frames], axis=0)
    ys, xs = np.where(drawn)
    side = int(max(xs.max() - xs.min(), ys.max() - ys.min())) + 1 + 2 * MARGIN
    x0 = int(xs.min() + xs.max() + 1 - side) // 2
    y0 = int(ys.max()) + 1 + MARGIN - side
    rows = (len(used) + GRID - 1) // GRID
    out = Image.new('RGBA', (FRAME * GRID, FRAME * rows))
    for n, frame in enumerate(frames):
        out.paste(scaled(frame, (x0, y0, x0 + side, y0 + side), FRAME), ((n % GRID) * FRAME, (n // GRID) * FRAME))
    out.save(os.path.join(OUT, 'animations', f'{key}.webp'), 'WEBP', quality=80, alpha_quality=85, method=6)
    print(key, list(shifts.values()), flush=True)


def main():
    os.makedirs(os.path.join(OUT, 'animations'), exist_ok=True)
    entries, jobs = {}, []
    for key, (name, intro, loop, fps, loop_fps) in SHEETS.items():
        used = sorted(set(intro + loop))
        if not ONLY or key in ONLY:
            jobs.append((key, name, used))
        entries[key] = {'asset': f'house/animations/{key}.webp', 'columns': GRID, 'frameSize': FRAME,
                        'intro': [used.index(i) for i in intro], 'loop': [used.index(i) for i in loop],
                        'fps': fps, 'loopFps': loop_fps}
    with Pool(3) as pool:
        pool.starmap(build, jobs, chunksize=1)
    with open(os.path.join(OUT, 'animations.json'), 'w', encoding='utf-8') as f:
        json.dump({'animations': entries}, f, indent=1)
    print(len(entries), 'listas. Faltan:', ', '.join(PENDING.values()))


if __name__ == '__main__':
    main()
