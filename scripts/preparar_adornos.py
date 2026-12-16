"""Recorta los adornos de la casa de AlmePist (los que se ganan al terminar niveles).

Uso: py -3.12 scripts/preparar_adornos.py "cosas son terminar/juego del 16/adornos" app/src/main/assets/house

Escribe furniture/<adorno>_<vista>.webp y los suma a manifest.json (primero va `preparar_casa.py`):
- 1, 2 y 3.jpg: 9 adornos cada una, en 3 x 3, con una sola vista. estante.jpg: uno solo.
- alfombra.jpg: 9 partes que encajan (esquinas, bordes y centro). Cada una llena justo una celda.
- mesada_lisa.jpg: se endereza para que varias juntas parezcan una sola mesada: la tapa pasa a ser un
  rectángulo del fondo exacto de sus celdas. La esquina sale de la misma hoja, porque la dibujada
  (mesada_esquina.jpg) está en diagonal y no encaja con las demás.
"""
import json
import os
import sys

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from preparar_casa import OUT, SRC, matte  # noqa: E402  (toma las mismas dos rutas)

# Por hoja, de izquierda a derecha y de arriba hacia abajo: nombre y hueco blanco mínimo que se abre (0: ninguno).
GRIDS = {
    '1.jpg': [('plant', 20), ('floor_lamp', 0), ('basket', 40), ('books', 0), ('pouf', 0), ('round_rug', 0),
              ('gift', 0), ('scratcher', 20), ('yarn_ball', 20)],
    '2.jpg': [('cat_painting', 60), ('clock', 0), ('light_string', 30), ('round_mirror', 0), ('plant_shelf', 20),
              ('bunting', 0), ('window', 0), ('wreath', 60), ('poster', 60)],
    '3.jpg': [('rack', 60), ('plates', 0), ('cutlery', 30), ('fruit_basket', 60), ('small_rug', 0),
              ('ceiling_lamp', 0), ('towels', 0), ('water_bottle', 0), ('thermos', 30)],
}
MAX = 300  # px del lado más largo de un adorno
DEPTH = 0.58  # alto de una fila del piso, en celdas (igual que en RoomGeometry.kt)
CELL = 150  # px por celda de las mesadas
BODY = 0.70  # alto del frente de la mesada, en celdas
TOP = 0.42  # alto de la tapa de frente: con BODY, llega apenas arriba de la cintura de Dai
INK = (72, 60, 54)
entries = {}


def save(key, view, img):
    asset = f'furniture/{key}_{view}.webp'
    img.save(os.path.join(OUT, asset), 'WEBP', quality=90, method=6)
    entries.setdefault(key, {})[view] = {'asset': f'house/{asset}', 'width': img.width, 'height': img.height}


def load(name):
    return np.asarray(Image.open(os.path.join(SRC, name)).convert('RGB')).astype(int)


def decor(a, mask_cell, key, holes):
    rgb, alpha = matte(a, solid=40, clear=10, holes_min=holes)
    # La sombra que traen algunos en la pared: gris o beige claro, pegada al fondo.
    lum, sat = rgb.min(axis=2), rgb.max(axis=2) - rgb.min(axis=2)
    clear = alpha < 0.05
    least, most = (185, 45) if key in WALL_SHADOW else (205, 22)
    shade = ((lum >= least) & (sat <= most)) | clear
    lab, _ = ndimage.label(shade)
    alpha = np.where(np.isin(lab, np.setdiff1d(np.unique(lab[clear]), [0])) & (key not in KEEP_LIGHT), 0, alpha)
    alpha = np.where(mask_cell, alpha, 0)
    lab, n = ndimage.label(alpha > 0.4, structure=np.ones((3, 3)))
    sizes = ndimage.sum_labels(np.ones_like(alpha), lab, range(1, n + 1))
    keep = ndimage.binary_dilation(np.isin(lab, np.flatnonzero(sizes >= 40) + 1), iterations=2)
    alpha = np.where(keep, alpha, 0)
    ys, xs = np.where(alpha > 0.1)
    box = (xs.min(), ys.min(), xs.max() + 1, ys.max() + 1)
    img = Image.fromarray(np.dstack([rgb, alpha * 255]).astype(np.uint8), 'RGBA').crop(box)
    if max(img.size) > MAX:
        k = MAX / max(img.size)
        img = img.resize((round(img.width * k), round(img.height * k)), Image.LANCZOS)
    save(key, 'front', img)


# Claritos hasta el borde: sacarles la "sombra" se comería el dibujo.
# Con una sombra más marcada sobre la pared.
WALL_SHADOW = {'cat_painting', 'clock', 'round_mirror', 'plant_shelf', 'poster', 'window', 'wreath'}
KEEP_LIGHT = {'light_string', 'water_bottle', 'round_rug', 'plates', 'towels'}


def grids():
    for name, keys in GRIDS.items():
        a = load(name)
        h, w = a.shape[:2]
        drawn = np.abs(a - 255).max(axis=2) > 12
        lab, n = ndimage.label(ndimage.binary_dilation(drawn, iterations=6))
        centers = ndimage.center_of_mass(np.ones(lab.shape), lab, range(1, n + 1))
        owner = np.zeros(n + 1, int) - 1
        for i, (cy, cx) in enumerate(centers):
            owner[i + 1] = int(cy * 3 / h) * 3 + int(cx * 3 / w)
        where = owner[lab]
        for i, (key, holes) in enumerate(keys):
            decor(a, where == i, key, holes)
    a = load('estante.jpg')
    decor(a, np.ones(a.shape[:2], bool), 'shelf', 60)


def carpet():
    a = load('alfombra.jpg')
    # Las calles blancas que separan las partes.
    def strips(axis):
        dark = (a.min(axis=2) < 244).mean(axis=axis) > 0.12
        lab, n = ndimage.label(dark)
        runs = [np.flatnonzero(lab == i + 1) for i in range(n)]
        runs = [(r[0], r[-1] + 1) for r in runs if len(r) > 150]
        assert len(runs) == 3, runs
        return runs
    cols, rows = strips(0), strips(1)
    size = cols[1][1] - cols[1][0]
    names = [['nw', 'n', 'ne'], ['w', 'c', 'e'], ['sw', 's', 'se']]
    rgb, alpha = matte(a, solid=40, clear=10, holes_min=0)
    # Solo los flecos son transparentes: el resto es alfombra aunque sea crema.
    fringe = 18
    for x0, x1 in cols:
        for y0, y1 in rows:
            alpha[y0 + (fringe if y0 == rows[0][0] else 0):y1 - (fringe if y1 == rows[2][1] else 0),
                  x0 + (fringe if x0 == cols[0][0] else 0):x1 - (fringe if x1 == cols[2][1] else 0)] = 1
    sheet = Image.fromarray(np.dstack([rgb, alpha * 255]).astype(np.uint8), 'RGBA')
    for r in range(3):
        for c in range(3):
            # De las de los costados se toma el mismo largo que la del medio, desde el corte hacia afuera.
            x0, x1 = cols[c]
            y0, y1 = rows[r]
            if c == 0: x0 = x1 - size
            if c == 2: x1 = x0 + size
            if r == 0: y0 = y1 - size
            if r == 2: y1 = y0 + size
            # 2 px menos del lado del corte: ahí el dibujo se mezcla con el blanco.
            inset = (x0 + (2 if c else 0), y0 + (2 if r else 0), x1 - (2 if c < 2 else 0), y1 - (2 if r < 2 else 0))
            img = sheet.crop(inset).resize((256, 256), Image.LANCZOS)
            save(f'carpet_{names[r][c]}', 'front', img)


def counters():
    a = load('mesada_lisa.jpg')
    h, w = a.shape[:2]
    drawn = np.abs(a - 255).max(axis=2) > 60
    lab, n = ndimage.label(ndimage.binary_dilation(drawn, iterations=3))
    boxes = {}
    for i, sl in enumerate(ndimage.find_objects(lab)):
        if (lab[sl] == i + 1).sum() < 5000:
            continue
        cy, cx = (sl[0].start + sl[0].stop) / 2, (sl[1].start + sl[1].stop) / 2
        mask = drawn[sl] & (lab[sl] == i + 1)
        ys, xs = np.where(mask)
        boxes[('front', 'back', 'left', 'right')[(cy > h / 2) * 2 + (cx > w / 2)]] = (
            sl[1].start + xs.min(), sl[0].start + ys.min(), sl[1].start + xs.max() + 1, sl[0].start + ys.max() + 1)
    img = Image.fromarray(a.astype(np.uint8))
    x0, y0, x1, y1 = boxes['back']
    granite = img.crop((x0 + 30, y0 + 8, x1 - 30, y0 + 48))

    def module(view, columns, rows, cut=None):
        """La tapa rectangular (rows filas del piso) y abajo el frente de la hoja, ensanchado a sus celdas."""
        x0, y0, x1, y1 = boxes[view]
        lum = a[y0:y1, x0:x1].min(axis=2)
        # La tapa termina en el borde grueso: la primera línea oscura que cruza casi todo el ancho, sin contar la de arriba.
        line = np.flatnonzero((lum[12:] < 130).mean(axis=1) > 0.8)[0] + 12
        if view in ('front', 'back'):
            line -= 14  # el canto de la mesada
        wide, top, body = round(columns * CELL), round((rows * DEPTH if rows > 1 else TOP) * CELL), round(BODY * CELL)
        out = Image.new('RGBA', (wide, top + body))
        k = 1.4
        tile = granite.resize((round(granite.width * k), round(granite.height * k)), Image.LANCZOS)
        for ty in range(0, top, tile.height):
            for tx in range(0, wide, tile.width):
                piece = tile if (tx // tile.width + ty // tile.height) % 2 == 0 else tile.transpose(Image.FLIP_LEFT_RIGHT)
                out.paste(piece, (tx, ty))
        out.paste((0, 0, 0, 0), (0, top, wide, top + body))
        front = img.crop((x0, y0 + line, x1, y1))
        if cut:
            front = front.crop(cut(front.width, front.height))
        rgb, al = matte(np.asarray(front).astype(int), solid=48, clear=14, holes_min=0)
        front = Image.fromarray(np.dstack([rgb, al * 255]).astype(np.uint8), 'RGBA').resize((wide, body), Image.LANCZOS)
        out.alpha_composite(front, (0, top))
        d = ImageDraw.Draw(out)
        d.rectangle((0, 0, wide - 1, top), outline=INK, width=2)
        return out

    save('plain_counter', 'front', module('front', 2, 1))
    save('plain_counter', 'back', module('back', 2, 1))
    save('plain_counter', 'left', module('left', 1, 2))
    save('plain_counter', 'right', module('right', 1, 2))
    save('corner_counter', 'front', module('back', 1, 1, cut=lambda w, h: (0, 0, w, h)))


grids()
carpet()
counters()
path = os.path.join(OUT, 'manifest.json')
with open(path, encoding='utf-8') as f:
    manifest = json.load(f)
manifest['furniture'].update(entries)
with open(path, 'w', encoding='utf-8') as f:
    json.dump(manifest, f, indent=1)
for k, v in entries.items():
    print(k, {n: (e['width'], e['height']) for n, e in v.items()})
