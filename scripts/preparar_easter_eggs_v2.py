"""Prepara las imágenes de los easter eggs de la v2 (parte 3) para `app/src/main/assets/eggs/`.

Uso: python scripts/preparar_easter_eggs_v2.py "<carpeta easterg eggs>" app/src/main/assets/eggs
Separa los cuadros de cada hoja, les saca el fondo y arma tiras horizontales (WebP con transparencia).
"""
import os
import sys

import numpy as np
from PIL import Image
from scipy import ndimage

SRC, OUT = sys.argv[1], sys.argv[2]
ANIM = os.path.join(OUT, 'anim')
os.makedirs(ANIM, exist_ok=True)


def load(rel):
    return np.asarray(Image.open(os.path.join(SRC, rel)).convert('RGB')).astype(int)


def background(a, light=228, chroma=18):
    """Fondo = claro y sin color, conectado al borde (así no se come el blanco de adentro)."""
    mask = (a.min(axis=2) > light) & (a.max(axis=2) - a.min(axis=2) < chroma)
    lab, _ = ndimage.label(mask)
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    return np.isin(lab, list(border))


def with_holes(a, bg, light, chroma, min_area=300):
    """Suma al fondo los huecos claros grandes encerrados (asa de la regadera, entre las patas)."""
    mask = (a.min(axis=2) > light) & (a.max(axis=2) - a.min(axis=2) < chroma)
    lab, n = ndimage.label(mask)
    if n == 0:
        return bg
    areas = ndimage.sum(mask, lab, range(1, n + 1))
    return bg | np.isin(lab, [i + 1 for i, s in enumerate(areas) if s >= min_area])


def soft_alpha(fg, erode=1):
    fg = ndimage.binary_opening(fg, iterations=1)
    if erode:
        fg = ndimage.binary_erosion(fg, iterations=erode)
    alpha = ndimage.gaussian_filter(fg.astype(float), 0.7)
    return np.clip(alpha * 1.2, 0, 1)


def drop_specks(fg, min_area):
    lab, n = ndimage.label(fg)
    if n == 0:
        return fg
    areas = ndimage.sum(fg, lab, range(1, n + 1))
    keep = np.isin(lab, [i + 1 for i, s in enumerate(areas) if s >= min_area])
    return keep


def rgba(a, alpha):
    return Image.fromarray(np.dstack([a, alpha * 255]).astype(np.uint8), 'RGBA')


def strip(frames, name, height, smooth_pad=4):
    """Pone los cuadros (mismo tamaño) uno al lado del otro, escalados a [height] px de alto."""
    w, h = frames[0].size
    width = round(w * height / h)
    sheet = Image.new('RGBA', (width * len(frames), height), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        sheet.paste(f.resize((width, height), Image.LANCZOS), (i * width, 0))
    path = os.path.join(ANIM, f'{name}.webp')
    sheet.save(path, 'WEBP', quality=88, method=6)
    print(name, len(frames), 'cuadros de', width, 'x', height)


def cells(a, alpha, boxes):
    """Recorta cada caja (x0, y0, x1, y1) de la hoja: mismas medidas, así no se corre el dibujo."""
    return [rgba(a[y0:y1, x0:x1], alpha[y0:y1, x0:x1]) for x0, y0, x1, y1 in boxes]


def trim_common(frames, pad=6):
    """Recorta el mismo margen vacío de todos los cuadros."""
    boxes = [f.getbbox() for f in frames]
    x0 = max(0, min(b[0] for b in boxes) - pad)
    y0 = max(0, min(b[1] for b in boxes) - pad)
    x1 = min(frames[0].size[0], max(b[2] for b in boxes) + pad)
    y1 = min(frames[0].size[1], max(b[3] for b in boxes) + pad)
    return [f.crop((x0, y0, x1, y1)) for f in frames]


def column_groups(fg, min_gap=3, min_width=60):
    """Separa los dibujos de una hoja por las columnas vacías entre ellos."""
    cols = fg.any(axis=0)
    groups, start, gap = [], None, 0
    for x, filled in enumerate(cols):
        if filled:
            if start is None:
                start = x
            gap = 0
        elif start is not None:
            gap += 1
            if gap >= min_gap:
                end = x - gap + 1
                if end - start >= min_width:
                    groups.append((start, end))
                start, gap = None, 0
    if start is not None and len(cols) - start >= min_width:
        groups.append((start, len(cols)))
    return groups


def sprites_by_column(a, fg, alpha):
    """Cada dibujo de la hoja con su caja exacta: [(imagen, x0, y0, x1, y1)]."""
    out = []
    for x0, x1 in column_groups(fg):
        rows = np.where(fg[:, x0:x1].any(axis=1))[0]
        y0, y1 = rows[0], rows[-1] + 1
        out.append((rgba(a[y0:y1, x0:x1], alpha[y0:y1, x0:x1]), x0, y0, x1, y1))
    return out


def place(items, anchor, scale=None):
    """Pone dibujos sueltos en lienzos iguales alineados por [anchor] ('bottom-left' o 'bottom-right')."""
    scale = scale or [1.0] * len(items)
    imgs = [im.resize((max(1, round(im.size[0] * s)), max(1, round(im.size[1] * s))), Image.LANCZOS) for im, s in zip(items, scale)]
    w = max(i.size[0] for i in imgs) + 8
    h = max(i.size[1] for i in imgs) + 8
    out = []
    for im in imgs:
        canvas = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        x = 4 if anchor == 'bottom-left' else w - 4 - im.size[0]
        canvas.paste(im, (x, h - 4 - im.size[1]), im)
        out.append(canvas)
    return out


def single(rel, name, size, light=240, chroma=14, enclosed=False):
    a = load(rel)
    bg = background(a, light, chroma)
    if enclosed:
        bg = with_holes(a, bg, light, chroma)
    fg = drop_specks(~bg, 400)
    alpha = soft_alpha(fg)
    im = rgba(a, alpha)
    im = im.crop(im.getbbox())
    im.thumbnail((size, size), Image.LANCZOS)
    im.save(os.path.join(OUT, f'{name}.webp'), 'WEBP', quality=88, method=6)
    print(name, im.size)


# --- Auriculares (ASMR): quieto, vibrando y saltando con notas. Solo lo rosa (sin el estante). ---
def headphones():
    a = load('asmr/auris.png')
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    pink = (r - g > 18) & (b >= g - 6) & (r > 120)
    fg = ndimage.binary_closing(pink, iterations=2)
    fg = ndimage.binary_fill_holes(fg) & ~background(a, 236, 14) | pink
    fg = drop_specks(fg, 25)
    alpha = soft_alpha(fg, erode=0)
    boxes = [(0, 300, 355, 660), (358, 300, 712, 660), (716, 300, 1060, 660)]
    strip(trim_common(cells(a, alpha, boxes)), 'auris', 220)


# --- Girasol: 3 cuadros bailando y 3 marchitándose (grilla 3x2). ---
def sunflower():
    a = load('planta/flor_animacion.png')
    fg = drop_specks(~background(a, 222, 22), 40)
    alpha = soft_alpha(fg)
    cols = [(0, 355), (358, 712), (716, 1060)]
    rows = [(0, 493), (497, 992)]
    boxes = [(x0 + 4, y0 + 4, x1 - 4, y1 - 4) for y0, y1 in rows for x0, x1 in cols]
    strip(trim_common(cells(a, alpha, boxes)), 'girasol', 260)


# --- Regadera: quieta, goteando y regando (fila del medio). ---
def watering_can():
    a = load('planta/regadera.png')
    boxes = [(4, 318, 353, 680), (360, 318, 710, 680), (718, 318, 1056, 680)]
    frames = []
    for x0, y0, x1, y1 in boxes:
        # Las líneas de la grilla encierran cada cuadro: el fondo se busca cuadro por cuadro.
        part = a[y0:y1, x0:x1]
        fg = drop_specks(~with_holes(part, background(part, 226, 20), 226, 20), 12)
        frames.append(rgba(part, soft_alpha(fg, erode=0)))
    strip(trim_common(frames), 'regadera', 200)


# --- Mapache (Pedro): 3 caminando y 2 sentado (grilla con líneas). ---
def raccoon():
    a = load('pedrope/pedro.png')
    fg = drop_specks(~background(a, 196, 22), 300)
    alpha = soft_alpha(fg)
    xs = [(57, 307), (311, 561), (565, 815), (819, 1069), (1073, 1323)]
    boxes = [(x0 + 2, 184, x1 - 2, 503) for x0, x1 in xs]
    strip(trim_common(cells(a, alpha, boxes)), 'pedro', 220)


# --- Carpincho: 2 descansando (pestañea) y 3 tomando mate, a la misma escala. ---
def capybara():
    rest_a = load('le chupa/descansando.png')
    rest_fg = drop_specks(~background(rest_a, 236, 14), 2000)
    rest = sprites_by_column(rest_a, rest_fg, soft_alpha(rest_fg))
    drink_a = load('le chupa/tomando.png')
    drink_fg = drop_specks(~background(drink_a, 236, 14), 2000)
    drink = sprites_by_column(drink_a, drink_fg, soft_alpha(drink_fg))
    # Escala por la altura de la parte de atrás (sin el mate, que está adelante).
    def back_height(fg, item):
        _, x0, y0, x1, y1 = item
        part = fg[y0:y1, x0:x0 + (x1 - x0) // 2]
        rows = np.where(part.any(axis=1))[0]
        return rows[-1] - rows[0]
    k = back_height(rest_fg, rest[0]) / back_height(drink_fg, drink[0])
    print('carpincho escala', round(k, 3), [i[0].size for i in rest], [i[0].size for i in drink])
    frames = place([i[0] for i in rest] + [i[0] for i in drink], 'bottom-left', [1, 1] + [k] * len(drink))
    strip(frames, 'carpincho', 200)


# --- Oveja (Oscar): camina (3), se agacha (2) y come pasto (3), alineada por la cola. ---
def sheep():
    items = []
    for rel in ['oscar/caminado.png', 'oscar/agachandose.png', 'oscar/masticando.png']:
        a = load(rel)
        fg = drop_specks(~background(a, 238, 12), 30)
        items += [i[0] for i in sprites_by_column(a, fg, soft_alpha(fg))]
    print('oveja', [i.size for i in items])
    strip(place(items, 'bottom-right'), 'oscar', 200)


# --- El GIF de Pedro: solo el círculo (afuera transparente) y más liviano. ---
def raccoon_gif(size=220):
    gif = Image.open(os.path.join(SRC, 'pedrope/pedro_baile.gif'))
    brightest = None
    for i in range(0, gif.n_frames, 3):
        gif.seek(i)
        lum = np.asarray(gif.convert('L')).astype(int)
        brightest = lum if brightest is None else np.maximum(brightest, lum)
    ys, xs = np.where(brightest > 70)
    cx, cy = (xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2
    radius = min(xs.max() - xs.min(), ys.max() - ys.min()) / 2 - 3
    h, w = brightest.shape
    yy, xx = np.mgrid[0:h, 0:w]
    dist = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
    alpha = (np.clip(radius - dist + 0.5, 0, 1) * 255).astype(np.uint8)
    box = (int(cx - radius - 1), int(cy - radius - 1), int(cx + radius + 2), int(cy + radius + 2))
    frames, durations = [], []
    for i in range(gif.n_frames):
        gif.seek(i)
        f = gif.convert('RGB')
        f = Image.merge('RGBA', (*f.split(), Image.fromarray(alpha))).crop(box).resize((size, size), Image.LANCZOS)
        frames.append(f)
        durations.append(gif.info.get('duration', 40))
    path = os.path.join(ANIM, 'pedro_baile.webp')
    frames[0].save(path, 'WEBP', save_all=True, append_images=frames[1:], duration=durations, loop=0, quality=70, method=4)
    print('pedro_baile', len(frames), 'cuadros', os.path.getsize(path) // 1024, 'KB')


headphones()
sunflower()
watering_can()
raccoon()
capybara()
sheep()
raccoon_gif()
single('le chupa/mate.png', 'mate', 220)
single('pedrope/equipo_music.jpg', 'equipo_musica', 260, enclosed=True)
single('gatosbaile/gato.jpg', 'gato_blanco', 260, light=246, chroma=8)
