"""Prepara las imágenes del juego del 16 para la app.

Uso: python scripts/preparar_juego16.py "<carpeta juego del 16>" app/src/main/assets/game16

- Personajes: cada hoja de 2 filas x 4 cuadros se recorta (sin el fondo blanco ni la sombrita),
  se alinea por los pies y se guarda como tira horizontal WebP. Arma `characters.json` con las
  medidas de cada tira y dónde está el centro del cuerpo.
- Escenarios A (patio), B (depósito) y C (techos): separa bloques y decoraciones en archivos sueltos
  y guarda los fondos. Cada escenario lleva sus medidas (cuántos px es un bloque, dónde se camina).
- Objetos: cajas, frágil, botones, persiana, meta, farol, corazones, Pelusa y efectos, como tiras.

Con --sin-personajes reusa los personajes del manifest anterior (tarda unos segundos en vez de ~100).
"""
import json
import os
import sys

import numpy as np
from PIL import Image
from scipy import ndimage

SRC, OUT = sys.argv[1], sys.argv[2]
SKIP_CHARACTERS = '--sin-personajes' in sys.argv[3:]
SHEETS = os.path.join(SRC, 'sprote sheets')
SCENE = os.path.join(SRC, 'escenario')

CHARACTERS = {'dai': 'Dai', 'luca': 'Luca', 'pistacho': 'Pistacho', 'almendra': 'Almendrita'}
ANIMS = {
    'idle': 'Quieto', 'walk': 'Mov', 'jump': 'Jump', 'attack': 'ATK',
    'hurt': 'Golpe', 'win': 'Festejo', 'push': 'Caja', 'wait': 'Wait',
}
SCALE = 0.55  # tamaño final respecto de la hoja original


def load(path):
    return np.asarray(Image.open(path).convert('RGB')).astype(int)


def matte(a, solid=40, clear=12, band=3, seeds=('top', 'left', 'right', 'bottom'), holes_min=0, hole_clear=None):
    """Saca el fondo blanco conectado a los bordes indicados, con un borde suave sin halo.

    [hole_clear] es qué tan blanco tiene que ser un hueco encerrado para sacarlo (por defecto [clear])."""
    d = np.abs(a - 255).max(axis=2)
    near = d < solid
    lab, _ = ndimage.label(near)
    edges = {'top': lab[0], 'bottom': lab[-1], 'left': lab[:, 0], 'right': lab[:, -1]}
    border = set(np.unique(np.concatenate([edges[s] for s in seeds]))) - {0}
    bg = np.isin(lab, list(border))
    if holes_min:
        quiet = d < (clear if hole_clear is None else hole_clear)
        hl, n = ndimage.label(quiet & ~bg)
        if n:
            areas = ndimage.sum(quiet, hl, range(1, n + 1))
            big = [i + 1 for i, s in enumerate(areas) if s >= holes_min]
            bg |= ndimage.binary_dilation(np.isin(hl, big), iterations=1) & near
    soft = np.clip((d - clear) / (solid - clear), 0, 1)
    edge = ndimage.binary_dilation(bg, iterations=band) & ~bg
    alpha = np.where(bg, 0.0, np.where(edge, soft, 1.0))
    solid_px = alpha >= 0.999
    if solid_px.any():
        _, (iy, ix) = ndimage.distance_transform_edt(~solid_px, return_indices=True)
        rgb = np.where((alpha < 0.999)[..., None], a[iy, ix], a)
    else:
        rgb = a
    alpha = np.minimum(alpha, ndimage.gaussian_filter(alpha, 0.5) * 1.15)
    return rgb, np.clip(alpha, 0, 1)


def drop_specks(alpha, min_area):
    fg = alpha > 0.5
    lab, n = ndimage.label(fg)
    if n == 0:
        return alpha
    areas = ndimage.sum(fg, lab, range(1, n + 1))
    keep = np.isin(lab, [i + 1 for i, s in enumerate(areas) if s >= min_area])
    keep = ndimage.binary_dilation(keep, iterations=3)
    return np.where(keep, alpha, 0.0)


def rgba(rgb, alpha):
    return Image.fromarray(np.dstack([rgb, alpha * 255]).astype(np.uint8), 'RGBA')


def save_webp(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, 'WEBP', quality=90, method=6)


# ---------- Personajes ----------

# Huecos blancos encerrados que se sacan (entre el brazo y el cuerpo, entre las patas de la silla).
# Almendra no: su pelaje blanco también es un blanco encerrado.
HOLES_MIN = {'dai': 250, 'luca': 250, 'pistacho': 30, 'almendra': 1500}


# Hojas dibujadas más grandes que el resto del personaje: se achican para que no parezca que creció.
EXTRA_SCALE = {('almendra', 'wait'): 0.8}


def character_frames(path, holes_min):
    """Los 8 cuadros de la hoja: [(rgb, alpha)] del tamaño de la hoja, cada alpha solo con su dibujo.

    Cada dibujo se separa por su silueta (no por celdas parejas): un puño o un arco que se pasa del
    borde de su celda no aparece en el cuadro de al lado. Las piezas sueltas (notitas, pelos) van con
    el dibujo más cercano.
    """
    a = load(path)
    # La sombrita del piso no tiene contorno: con un umbral alto de "casi blanco" se va con el fondo,
    # y el contorno oscuro del dibujo impide que el relleno entre al personaje.
    rgb, alpha = matte(a, solid=62, clear=14, holes_min=holes_min)
    alpha = drop_specks(alpha, 400)
    h, w = alpha.shape
    ch = h // 2
    out = []
    for r in range(2):
        band = np.zeros_like(alpha)
        band[r * ch:(r + 1) * ch] = alpha[r * ch:(r + 1) * ch]
        fg = band > 0.1
        lab, n = ndimage.label(ndimage.binary_dilation(fg, iterations=4))
        idx = list(range(1, n + 1))
        areas = ndimage.sum(fg, lab, idx)
        centers = ndimage.center_of_mass(fg, lab, idx)
        order = sorted(range(n), key=lambda i: -areas[i])
        if n < 4 or areas[order[3]] < 0.2 * areas[order[0]]:
            raise SystemExit(f'{path}: no se encontraron 4 dibujos en la fila {r + 1}')
        figures = sorted(order[:4], key=lambda i: centers[i][1])
        owner = {}
        for i in range(n):
            nearest = min(range(4), key=lambda k: abs(centers[i][1] - centers[figures[k]][1]))
            owner.setdefault(nearest, []).append(i + 1)
        for k in range(4):
            mask = np.isin(lab, owner[k]) & fg
            out.append((rgb, np.where(mask, band, 0.0)))
    return out


def build_character(key, prefix):
    meta = {}
    for anim, suffix in ANIMS.items():
        path = os.path.join(SHEETS, f'{prefix}{suffix}.jpg')
        if not os.path.exists(path):
            print('falta', path)
            continue
        cells = character_frames(path, HOLES_MIN[key])
        cells = [(rgb, drop_specks(al, 300)) for rgb, al in cells]
        boxes, cols, centroids = [], [], []
        for i, (_, al) in enumerate(cells):
            ys, xs = np.where(al > 0.5)
            boxes.append((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1))
            cols.append(i % 4)
            centroids.append(xs.mean())
        # Los dibujos no están a la misma distancia que las celdas (p. ej. cada 283 px y no 288):
        # se ajusta una recta posición = a + b * columna y cada cuadro se alinea por su lugar en esa
        # grilla. Así se va el corrimiento y queda el movimiento propio del dibujo (el brazo del golpe).
        b_fit, a_fit = np.polyfit(cols, centroids, 1)
        grid = [a_fit + b_fit * c for c in cols]
        left = max(g - bx[0] for g, bx in zip(grid, boxes))
        right = max(bx[2] - g for g, bx in zip(grid, boxes))
        height = max(bx[3] - bx[1] for bx in boxes)
        pad = 4
        fw = int(np.ceil(left + right)) + 2 * pad
        fh = height + 2 * pad
        anchor = pad + left
        frames = []
        for (rgb, al), bx, g in zip(cells, boxes, grid):
            canvas = Image.new('RGBA', (fw, fh), (0, 0, 0, 0))
            piece = rgba(rgb[bx[1]:bx[3], bx[0]:bx[2]], al[bx[1]:bx[3], bx[0]:bx[2]])
            x = int(round(anchor - (g - bx[0])))
            canvas.paste(piece, (x, fh - pad - (bx[3] - bx[1])), piece)
            frames.append(canvas)
        scale = SCALE * EXTRA_SCALE.get((key, anim), 1.0)
        sw, sh = round(fw * scale), round(fh * scale)
        sheet = Image.new('RGBA', (sw * len(frames), sh), (0, 0, 0, 0))
        for i, f in enumerate(frames):
            sheet.paste(f.resize((sw, sh), Image.LANCZOS), (i * sw, 0))
        save_webp(sheet, os.path.join(OUT, 'characters', f'{key}_{anim}.webp'))
        meta[anim] = {
            'asset': f'game16/characters/{key}_{anim}.webp',
            'frames': len(frames), 'frameWidth': sw, 'frameHeight': sh,
            'centerX': round(float(anchor * scale), 1), 'bottomPad': round(pad * scale, 1),
        }
        print(key, anim, sw, 'x', sh, 'separación', round(b_fit, 1))
    return meta


# ---------- Escenarios ----------

# Lados cortados derechos de cada bloque (ahí el dibujo llega al borde sin contorno).
TILE_CUTS = {
    'surface_1': 'lr', 'surface_2': 'lr', 'surface_left': 'r', 'surface_right': 'l',
    'fill_1': 'lrtb', 'fill_2': 'lrtb', 'fill_left': 'rtb', 'fill_right': 'ltb',
    'platform_left': 'r', 'platform_mid': 'lr', 'platform_right': 'l', 'brick': '',
}


def tile_boxes(a):
    """Cajas de los 12 bloques: todo lo que no es blanco puro, agrupado (incluye la nieve)."""
    d = np.abs(a - 255).max(axis=2)
    fg = ndimage.binary_dilation(d >= 18, iterations=2)
    lab, _ = ndimage.label(fg)
    boxes = []
    for i, sl in enumerate(ndimage.find_objects(lab)):
        if sl is None or (lab[sl] == i + 1).sum() < 3000:
            continue
        boxes.append((sl[1].start + 2, sl[0].start + 2, sl[1].stop - 2, sl[0].stop - 2))
    rows = sorted(boxes, key=lambda b: b[3])
    if len(boxes) != 12:
        raise SystemExit(f'Se esperaban 12 bloques y hay {len(boxes)}: {boxes}')
    top = sorted(rows[:4], key=lambda b: b[0])
    mid = sorted(rows[4:8], key=lambda b: b[0])
    low = sorted(rows[8:], key=lambda b: b[0])
    return top + mid + low


def white_lines(a, xs=(), ys=(), pad=4):
    """Pinta de blanco las líneas de la cuadrícula de una hoja."""
    a = a.copy()
    for x in xs:
        a[:, max(0, x - pad):x + pad + 1] = 255
    for y in ys:
        a[max(0, y - pad):y + pad + 1, :] = 255
    return a


def cut_white_tiles(a, folder, solid=30, clear=10, holes=None):
    """Bloques sobre fondo blanco, en la disposición de la hoja del patio (4 + 4 + 4).

    [holes]: huecos blancos encerrados que se sacan, por pieza (área mínima en px)."""
    meta = {}
    m = 6
    for name, (x0, y0, x1, y1) in zip(TILE_CUTS, tile_boxes(a)):
        crop = a[y0 - m:y1 + m, x0 - m:x1 + m].copy()
        h, w, _ = crop.shape
        # Barrera en los lados cortados: el blanco de afuera no puede entrar a la nieve.
        cuts = TILE_CUTS[name]
        barrier = np.zeros((h, w), bool)
        if 'l' in cuts: barrier[:, m] = True
        if 'r' in cuts: barrier[:, w - m - 1] = True
        if 't' in cuts: barrier[m, :] = True
        if 'b' in cuts: barrier[h - m - 1, :] = True
        blocked = crop.copy()
        blocked[barrier] = 0
        rgb, alpha = matte(blocked, solid=solid, clear=clear, holes_min=(holes or {}).get(name, 0), hole_clear=10)
        rgb = np.where(barrier[..., None], crop, rgb)
        rgb, alpha = rgb[m:h - m, m:w - m], alpha[m:h - m, m:w - m]
        if 'l' in cuts: alpha[:, :2] = np.maximum(alpha[:, :2], alpha[:, 2:3])
        if 'r' in cuts: alpha[:, -2:] = np.maximum(alpha[:, -2:], alpha[:, -3:-2])
        save_webp(rgba(rgb, alpha), os.path.join(OUT, folder, f'{name}.webp'))
        meta[name] = {'asset': f'game16/{folder}/{name}.webp', 'x0': int(x0), 'y0': int(y0), 'x1': int(x1), 'y1': int(y1)}
    return meta


# Depósito: hoja con fondo transparente y piezas que se continúan entre celdas de 288 px. Las líneas
# de la cuadrícula (en 287, 575 y 863) cruzan el dibujo: cada pieza se corta 2 px adentro de ellas.
_B = [(2, 285), (290, 573), (578, 861), (866, 1150)]
B_GAP = 5  # px entre una fila de piezas y la siguiente (lo que ocupaba la línea)
B_REGIONS = {
    'surface_1': (0, 0), 'surface_2': (1, 0), 'surface_left': (2, 0), 'surface_right': (3, 0),
    'fill_1': (0, 1), 'fill_2': (1, 1), 'fill_left': (2, 1), 'fill_right': (3, 1),
    'platform_left': (0, 2), 'platform_mid': (1, 2), 'platform_right': (2, 2), 'brick': (3, 2),
}
B_REGIONS = {k: (_B[c][0], _B[r][0], _B[c][1], _B[r][1]) for k, (c, r) in B_REGIONS.items()}


def cut_alpha_tiles(path, folder):
    im = np.asarray(Image.open(path).convert('RGBA')).astype(float)
    meta = {}
    for name, (rx0, ry0, rx1, ry1) in B_REGIONS.items():
        al = im[ry0:ry1, rx0:rx1, 3] / 255
        al = np.where(al < 0.5, 0.0, al)
        al = drop_specks(al, 400)
        ys, xs = np.where(al > 0.5)
        x0, x1, y0, y1 = xs.min(), xs.max() + 1, ys.min(), ys.max() + 1
        piece = rgba(im[ry0 + y0:ry0 + y1, rx0 + x0:rx0 + x1, :3], al[y0:y1, x0:x1])
        save_webp(piece, os.path.join(OUT, folder, f'{name}.webp'))
        meta[name] = {'asset': f'game16/{folder}/{name}.webp',
                      'x0': int(rx0 + x0), 'y0': int(ry0 + y0), 'x1': int(rx0 + x1), 'y1': int(ry0 + y1)}
    return meta


def cut_grid(path, xs, ys, white, inset=8, line_crop=False, holes_min=0, specks=150, solid=30, clear=10):
    """Celdas de una hoja: [(rgb, alpha)] del tamaño de la celda, sin las líneas de la cuadrícula.

    Con [line_crop] corta debajo de la línea de piso que algunas hojas dibujan bajo los pies.
    """
    img = Image.open(path)
    out = []
    for r in range(len(ys) - 1):
        for c in range(len(xs) - 1):
            x0, x1, y0, y1 = xs[c] + inset, xs[c + 1] - inset, ys[r] + inset, ys[r + 1] - inset
            if white:
                a = np.asarray(img.convert('RGB')).astype(int)[y0:y1, x0:x1]
                rgb, al = matte(a, solid=solid, clear=clear, holes_min=holes_min, hole_clear=10)
            else:
                a = np.asarray(img.convert('RGBA')).astype(float)[y0:y1, x0:x1]
                rgb, al = a[..., :3], a[..., 3] / 255
                al = np.where(al < 0.2, 0.0, al)
            if line_crop:
                # La línea es una franja finita y ancha, sin nada abajo y con mucho menos arriba.
                h = al.shape[0]
                cover = (al > 0.5).mean(axis=1)
                for y in range(int(h * 0.5), h - 1):
                    below = cover[y + 6:].max() if y + 6 < h else 0
                    thin = cover[max(0, y - 8)] < 0.6 * cover[y] or cover[y] > 0.8
                    if cover[y] > 0.3 and below < (0.25 if cover[y] > 0.7 else 0.03) and thin:
                        al = al.copy()
                        al[y:] = 0
                        break
            al = drop_specks(al, specks)
            out.append((rgb, al))
    return out


def strip(cells, name, scale=0.5):
    """Une celdas en una tira, todas recortadas con la misma caja (así no se corren al animar)."""
    boxes = [np.where(al > 0.1) for _, al in cells]
    boxes = [b for b in boxes if len(b[0])]
    y0 = min(b[0].min() for b in boxes); y1 = max(b[0].max() for b in boxes) + 1
    x0 = min(b[1].min() for b in boxes); x1 = max(b[1].max() for b in boxes) + 1
    fw, fh = round((x1 - x0) * scale), round((y1 - y0) * scale)
    sheet = Image.new('RGBA', (fw * len(cells), fh), (0, 0, 0, 0))
    for i, (rgb, al) in enumerate(cells):
        frame = rgba(rgb[y0:y1, x0:x1], al[y0:y1, x0:x1]).resize((fw, fh), Image.LANCZOS)
        sheet.paste(frame, (i * fw, 0))
    save_webp(sheet, os.path.join(OUT, 'objects', f'{name}.webp'))
    # Caja del dibujo del primer cuadro (en px del cuadro): con ella se ajusta el objeto a su celda.
    first = np.asarray(sheet.crop((0, 0, fw, fh)))[..., 3] > 128
    ys, xs = np.where(first)
    box = [int(xs.min()), int(ys.min()), int(xs.max()) + 1, int(ys.max()) + 1]
    return {'asset': f'game16/objects/{name}.webp', 'frames': len(cells), 'frameWidth': fw, 'frameHeight': fh, 'box': box}


def cut_decor(cells, names, folder, holes=None):
    meta = {}
    for (rgb, alpha), name in zip(cells, names):
        ys, xs = np.where(alpha > 0.5)
        y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
        save_webp(rgba(rgb[y0:y1, x0:x1], alpha[y0:y1, x0:x1]), os.path.join(OUT, folder, 'decor', f'{name}.webp'))
        meta[name] = {'asset': f'game16/{folder}/decor/{name}.webp', 'width': int(x1 - x0), 'height': int(y1 - y0)}
    return meta


A_DECOR = [
    'snowman', 'bush', 'lamp', 'mailbox', 'sled', 'gift',
    'fence', 'pine', 'logs', 'footprints', 'lights', 'sign',
]
B_DECOR = [
    'boxes', 'tape', 'dolly', 'mattress', 'hanging_lamp', 'trash_bag',
    'covered_chair', 'cone', 'broom', 'open_box', 'plant', 'sign',
]
C_DECOR = [
    'chimney', 'antenna', 'water_tank', 'santa', 'lights', 'star',
    'balcony', 'xmas_tree', 'street_lamp', 'dove', 'gift', 'sign',
]


DECOR_HOLES = {'fence': 60, 'sled': 60, 'sign': 60, 'mailbox': 60, 'logs': 60}


def build_a_decorations():
    a = load(os.path.join(SCENE, 'A_decoraciones.jpg'))
    h, w, _ = a.shape
    cw, ch = w // 4, h // 3
    inset = 8  # las líneas grises de la cuadrícula quedan afuera
    meta = {}
    for i, name in enumerate(A_DECOR):
        r, c = divmod(i, 4)
        cell = a[r * ch + inset:(r + 1) * ch - inset, c * cw + inset:(c + 1) * cw - inset]
        # La cerca tiene blanco encerrado entre las tablas; el muñeco de nieve, no (es blanco él).
        rgb, alpha = matte(cell, solid=30, clear=10, holes_min=DECOR_HOLES.get(name, 0))
        alpha = drop_specks(alpha, 150)
        ys, xs = np.where(alpha > 0.5)
        y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
        save_webp(rgba(rgb[y0:y1, x0:x1], alpha[y0:y1, x0:x1]), os.path.join(OUT, 'scene_a', 'decor', f'{name}.webp'))
        meta[name] = {'asset': f'game16/scene_a/decor/{name}.webp', 'width': int(x1 - x0), 'height': int(y1 - y0)}
    return meta


def erase_yard_lamp(a):
    """Borra el farol pintado en el fondo medio del patio: se confundía con el de guardado.

    El cielo se limpia, la loma se completa con la de al lado (baja 5 px cada 22) y la cerca se copia
    del tramo siguiente, que es igual. Las medidas son de A_fondo_medio.jpg (1344 x 756).
    """
    out = a.copy()
    ys = np.arange(a.shape[0])
    for x in range(792, 908):
        hill = 526 - (x - 800) * 0.2375
        out[(ys > 360) & (ys < hill - 5), x] = a[300, x]
    out[490:540, 834:861] = out[485:535, 856:883].copy()
    out[540:636, 822:875] = a[540:636, 920:973]
    for x0, x1, top, bottom in [(800, 892, 645, 669), (822, 875, 634, 669)]:
        t = np.linspace(0, 1, bottom - top)[:, None, None]
        out[top:bottom, x0:x1] = out[top - 1, x0:x1] * (1 - t) + a[bottom, x0:x1] * t
    return out


def build_backgrounds(letter, folder, mid_alpha, use_mid=True):
    far = Image.open(os.path.join(SCENE, f'{letter}_fondo_lejano.jpg')).convert('RGB')
    os.makedirs(os.path.join(OUT, folder), exist_ok=True)
    far.save(os.path.join(OUT, folder, 'far.webp'), 'WEBP', quality=85, method=6)
    if not use_mid:
        # Sin fondo medio: el lejano ya trae lo mismo (y el medio quedaba flotando).
        stale = os.path.join(OUT, folder, 'mid.webp')
        if os.path.exists(stale):
            os.remove(stale)
        return {'far': f'game16/{folder}/far.webp', 'farAnchor': 'bottom'}
    if mid_alpha:
        mid = Image.open(os.path.join(SCENE, f'{letter}_fondo_medio.jpg')).convert('RGBA')
        save_webp(mid, os.path.join(OUT, folder, 'mid.webp'))
    else:
        a = erase_yard_lamp(load(os.path.join(SCENE, f'{letter}_fondo_medio.jpg')))
        # Solo el cielo de arriba es fondo: la nieve casi blanca de abajo se queda.
        rgb, alpha = matte(a, solid=8, clear=3, band=2, seeds=('top',))
        save_webp(rgba(rgb, alpha), os.path.join(OUT, folder, 'mid.webp'))
    return {'far': f'game16/{folder}/far.webp', 'mid': f'game16/{folder}/mid.webp'}


def build_scenes():
    """Los tres escenarios con sus medidas: un bloque son [tilePx] px de la hoja; [walkY] es la altura
    de la hoja que queda en la línea donde se camina; [fillTopY], la del borde de arriba del relleno;
    [platY], la de la línea de las plataformas; [edgeOut], cuánto sale el borde redondeado del suelo."""
    scenes = {}
    tiles = cut_white_tiles(load(os.path.join(SCENE, 'A_bloques.jpg')), 'scene_a')
    scenes['yard'] = {
        'tilePx': 247, 'walkY': 144, 'fillTopY': tiles['fill_1']['y0'], 'platY': 662, 'edgeOut': 25,
        'tiles': tiles, 'decor': build_a_decorations(), **build_backgrounds('A', 'scene_a', False),
    }

    tiles = cut_alpha_tiles(os.path.join(SCENE, 'B_bloques.jpg'), 'scene_b')
    walk = tiles['surface_1']['y0'] + 55
    fill_px = tiles['fill_1']['x1'] - tiles['fill_1']['x0']
    cells = cut_grid(os.path.join(SCENE, 'B_decoraciones.jpg'), [0, 287, 576, 864, 1152], [0, 288, 576, 864],
                     white=False, line_crop=False)
    scenes['warehouse'] = {
        'tilePx': fill_px, 'walkY': walk, 'fillTopY': walk + B_GAP, 'platY': tiles['platform_mid']['y0'] + 12,
        'edgeOut': 8,
        'tiles': tiles, 'decor': cut_decor(cells, B_DECOR, 'scene_b'),
        **build_backgrounds('B', 'scene_b', True, use_mid=False),
    }

    c = load(os.path.join(SCENE, 'C_bloques.jpg'))
    c = white_lines(c, xs=(27, 292, 575, 858, 1123), ys=(27, 291, 572, 836))
    # De noche se nota cualquier gris claro del borde: se toma como fondo hasta un gris medio.
    # Las plataformas tienen blanco encerrado entre los soportes.
    tiles = cut_white_tiles(c, 'scene_c', solid=95, clear=25,
                            holes={'platform_left': 300, 'platform_mid': 300, 'platform_right': 300})
    cells = cut_grid(os.path.join(SCENE, 'C_decoraciones.jpg'), [27, 292, 575, 858, 1123], [27, 291, 572, 836],
                     white=True, line_crop=False, holes_min=60, solid=95, clear=25)
    # Entre las patas y la escalera del tanque de agua hay triangulitos blancos muy chicos.
    tank = C_DECOR.index('water_tank')
    cells[tank] = cut_grid(os.path.join(SCENE, 'C_decoraciones.jpg'), [27, 292, 575, 858, 1123], [27, 291, 572, 836],
                           white=True, line_crop=False, holes_min=6, solid=95, clear=25)[tank]
    scenes['rooftops'] = {
        'tilePx': tiles['fill_1']['x1'] - tiles['fill_1']['x0'], 'walkY': tiles['surface_1']['y0'] + 22,
        'fillTopY': tiles['fill_1']['y0'], 'platY': tiles['platform_mid']['y0'] + 6, 'edgeOut': 20,
        'tiles': tiles, 'decor': cut_decor(cells, C_DECOR, 'scene_c'), **build_backgrounds('C', 'scene_c', True),
        # La chimenea (ladrillo) se apila: tapa arriba y cuerpo repetido. En px de brick.webp: dónde se
        # para el personaje (la nieve de la tapa), el cuerpo de ladrillos que se repite y sus costados.
        'brickStack': {'ledge': 45, 'bodyTop': 84, 'bodyBottom': 156, 'left': 10, 'right': 134},
    }
    return scenes


# ---------- Menú de niveles ----------

# Columnas donde la hoja dibuja la línea cortada que separa los tres escenarios.
MENU_SEAMS = [(443, 452), (892, 901)]


def build_menu():
    """El fondo del menú, sin las líneas cortadas: cada mitad se tapa con la columna de su lado."""
    a = np.asarray(Image.open(os.path.join(SCENE, 'menu_niveles.png')).convert('RGB')).copy()
    for x0, x1 in MENU_SEAMS:
        mid = (x0 + x1) // 2
        a[:, x0:mid] = a[:, x0 - 1:x0]
        a[:, mid:x1] = a[:, x1:x1 + 1]
    Image.fromarray(a).save(os.path.join(OUT, 'menu.webp'), 'WEBP', quality=88, method=6)


# ---------- Objetos ----------

def even(n, size):
    return [round(i * size / n) for i in range(n + 1)]


def build_objects():
    o = {}
    sc = lambda name: os.path.join(SCENE, name)
    crates = cut_grid(sc('cajas.png'), [0, 682, 1365, 2048], [0, 512], white=True, line_crop=False)
    for cell, name in zip(crates, ['crate_wood', 'crate_snow', 'crate_box']):
        o[name] = strip([cell], name, 0.4)
    o['fragile'] = strip(cut_grid(sc('caja_fragil.png'), even(6, 2496), [0, 416], white=False), 'fragile', 0.5)
    buttons = cut_grid(sc('botones.png'), [0, 416, 832], even(3, 1248), white=False, specks=600)
    for i, color in enumerate(['red', 'blue', 'yellow']):
        o[f'button_{color}'] = strip(buttons[i * 2:i * 2 + 2], f'button_{color}', 0.4)
    o['door'] = strip(cut_grid(sc('puerta.png'), even(6, 1408), [0, 704], white=False), 'door', 0.6)
    o['goal'] = strip(cut_grid(sc('meta.png'), even(4, 1408), [0, 352, 704], white=False), 'goal', 0.6)
    o['checkpoint'] = strip(cut_grid(sc('guardado.png'), even(5, 1600), [0, 640], white=False, specks=60), 'checkpoint', 0.5)
    o['heart'] = strip(cut_grid(sc('corazones.png'), even(5, 2240), [0, 448], white=False), 'heart', 0.25)
    o['pelusa_walk'] = strip(cut_grid(sc('pelusa_camina.png'), even(4, 1408), [0, 352, 704], white=False, line_crop=True), 'pelusa_walk', 0.5)
    o['pelusa_stunned'] = strip(cut_grid(sc('pelusa_aturdida.png'), even(4, 2048), [0, 512], white=False, line_crop=True), 'pelusa_stunned', 0.4)
    o['pelusa_vanish'] = strip(cut_grid(sc('pelusa_desaparece.png'), even(6, 2496), [0, 416], white=False, specks=30, line_crop=True), 'pelusa_vanish', 0.5)
    o['coin'] = strip(cut_grid(sc('Moneda.jpg'), even(6, 2496), [0, 416], white=True), 'coin', 0.4)
    fx = cut_grid(sc('efectos.png'), [26, 254, 274, 502, 521, 749, 769, 997], [26, 254, 274, 502, 521, 749, 769, 997],
                  white=True, inset=6, specks=20, line_crop=True)
    # La hoja tiene 4×4 cajas separadas por un espacio: se usan las celdas pares.
    fx = [fx[r * 7 + c] for r in (0, 2, 4, 6) for c in (0, 2, 4, 6)]
    for r, name in enumerate(['fx_jump', 'fx_hit', 'fx_land', 'fx_sparkle']):
        o[name] = strip(fx[r * 4:r * 4 + 4], name, 0.4)
    for name, m in o.items():
        print(name, m['frames'], m['frameWidth'], 'x', m['frameHeight'])
    return o


def main():
    build_menu()
    manifest = {'characters': {}, 'scenes': build_scenes(), 'objects': build_objects()}
    old = os.path.join(OUT, 'manifest.json')
    if SKIP_CHARACTERS and os.path.exists(old):
        with open(old, encoding='utf-8') as f:
            manifest['characters'] = json.load(f)['characters']
    else:
        for key, prefix in CHARACTERS.items():
            manifest['characters'][key] = build_character(key, prefix)
    with open(old, 'w', encoding='utf-8') as f:
        json.dump(manifest, f, indent=1, ensure_ascii=False)
    print('listo')


if __name__ == '__main__':
    main()
