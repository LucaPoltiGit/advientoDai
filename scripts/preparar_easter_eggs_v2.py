"""Prepara las imágenes de los easter eggs de la v2 (parte 3) para `app/src/main/assets/eggs/`.

Uso: python scripts/preparar_easter_eggs_v2.py "<carpeta easter eggs>" app/src/main/assets/eggs [nombres...]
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


def matte(a, bg_color, solid=34, clear=10, holes_min=0, band=3, seed_bottom=True, ramp=None, extra_bg=None):
    """Recorte contra un fondo liso conocido, sin halo claro en el borde.

    Fondo = parecido a [bg_color] y conectado al borde (más los huecos encerrados de al menos
    [holes_min] px; con seed_bottom=False el borde de abajo no cuenta, para dibujos cortados ahí).
    [extra_bg] suma zonas que se saben fondo; [ramp] (si se da) estira la transición del borde
    para que los grises claros del antialias queden semitransparentes. En una franja de [band] px alrededor del fondo el alfa sale de cuánto se
    aleja cada píxel del fondo, y su color se reemplaza por el del píxel sólido más cercano:
    así el contorno no arrastra el blanco del papel.
    Devuelve (rgb, alpha) con alpha de 0 a 1.
    """
    d = np.abs(a - np.asarray(bg_color)).max(axis=2)
    near = d < solid
    lab, _ = ndimage.label(near)
    edges = [lab[0], lab[:, 0], lab[:, -1]] + ([lab[-1]] if seed_bottom else [])
    border = set(np.unique(np.concatenate(edges))) - {0}
    bg = np.isin(lab, list(border))
    if holes_min:
        quiet = d < clear * 2
        hl, n = ndimage.label(quiet & ~bg)
        if n:
            areas = ndimage.sum(quiet, hl, range(1, n + 1))
            big = [i + 1 for i, s in enumerate(areas) if s >= holes_min]
            hole = ndimage.binary_dilation(np.isin(hl, big), iterations=2) & near
            bg |= hole
    if extra_bg is not None:
        bg |= extra_bg
    soft = np.clip((d - clear) / ((ramp or solid) - clear), 0, 1)
    edge = ndimage.binary_dilation(bg, iterations=band) & ~bg
    alpha = np.where(bg, 0.0, np.where(edge, soft, 1.0))
    alpha[bg] = 0.0
    # Píxeles de borde: color del sólido más cercano (sin mezcla con el fondo).
    solid_px = alpha >= 0.999
    _, (iy, ix) = ndimage.distance_transform_edt(~solid_px, return_indices=True)
    rgb = np.where((alpha < 0.999)[..., None], a[iy, ix], a)
    # Un pelo de suavizado en el alfa para que el borde no quede serruchado.
    alpha = np.minimum(alpha, ndimage.gaussian_filter(alpha, 0.5) * 1.15)
    return rgb, np.clip(alpha, 0, 1)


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


# --- Girasol: 3 cuadros bailando y 3 marchitándose (grilla 3x2). Fondo crema, sin la sombra de la maceta. ---
def sunflower():
    a = load('planta/flor_animacion.png')
    cols = [(0, 355), (358, 712), (716, 1060)]
    rows = [(0, 493), (497, 992)]
    frames = []
    for y0, y1 in rows:
        for x0, x1 in cols:
            part = a[y0 + 4:y1 - 4, x0 + 4:x1 - 4]
            bg = np.median(np.concatenate([part[:6].reshape(-1, 3), part[-6:].reshape(-1, 3)]), axis=0)
            rgb, alpha = matte(part, bg, solid=40, clear=12)
            alpha = alpha * drop_specks(alpha > 0.5, 60)
            frames.append(rgba(rgb, alpha))
    strip(trim_common(frames), 'girasol', 260)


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
    def load_cut(rel):
        a = load(rel)
        # Huecos blancos encerrados (entre la bombilla y el pecho) también son fondo.
        rgb, alpha = matte(a, (255, 255, 255), solid=30, clear=8, holes_min=60)
        fg = drop_specks(alpha > 0.5, 2000)
        alpha = alpha * ndimage.binary_dilation(fg, iterations=3)
        return rgb, fg, alpha
    rest_a, rest_fg, rest_alpha = load_cut('le chupa/descansando.png')
    rest = sprites_by_column(rest_a, rest_fg, rest_alpha)
    drink_a, drink_fg, drink_alpha = load_cut('le chupa/tomando.png')
    drink = sprites_by_column(drink_a, drink_fg, drink_alpha)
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


def gap_under_cup(part):
    """Hueco blanco encerrado entre la mano, la taza y el cuello cuando toma (siempre en el mismo lugar).

    La camisa (más abajo, entre las solapas) y el interior de la taza (más arriba) también son blancos
    encerrados: por eso se elige por posición y tamaño, no solo por tamaño.
    """
    d = np.abs(part - 255).max(axis=2)
    lab, n = ndimage.label(d < 30)
    out = np.zeros(d.shape, bool)
    for i in range(1, n + 1):
        m = lab == i
        area = m.sum()
        if area < 300:
            continue
        yy, xx = np.nonzero(m)
        if 140 <= xx.mean() <= 190 and 108 <= yy.mean() <= 140 and yy.min() > 0 and xx.min() > 0:
            out |= m
    return ndimage.binary_dilation(out, iterations=1) & (d < 30)


# --- El señor del té (un mono): 6 cuadros tomando té, cortado abajo (no tiene piernas). ---
def gentleman():
    a = load('unmono/senor.jpg')
    xs = [(79, 465), (501, 875), (912, 1292)]
    ys = [(69, 363), (414, 709)]
    frames = []
    for y0, y1 in ys:
        for x0, x1 in xs:
            part = a[y0 + 2:y1, x0 + 3:x1 - 3]
            rgb, alpha = matte(
                part, (255, 255, 255), solid=30, clear=8, seed_bottom=False,
                ramp=110, band=2, extra_bg=gap_under_cup(part),
            )
            fg = drop_specks(alpha > 0.5, 300)
            alpha = alpha * ndimage.binary_dilation(fg, iterations=3)
            frames.append((rgba(rgb, alpha), fg))
    # Alineados por el corte de abajo: el centro del cuerpo en la última fila queda en el mismo lugar.
    centers = []
    for _, fg in frames:
        cols = np.where(fg[-1])[0]
        centers.append((cols[0] + cols[-1]) / 2)
    left = max(centers)
    width = max(im.size[0] - c for (im, _), c in zip(frames, centers)) + left
    height = max(im.size[1] for im, _ in frames)
    out = []
    for (im, _), c in zip(frames, centers):
        canvas = Image.new('RGBA', (int(width) + 2, height), (0, 0, 0, 0))
        canvas.paste(im, (int(round(left - c)), height - im.size[1]), im)
        out.append(canvas)
    strip(trim_common(out), 'senor', 240)


# --- El mono: 8 cuadros saltando loco (grilla 4x2 con líneas negras). ---
def monkey():
    a = load('unmono/mono.jpg')
    xs = [(4, 350), (355, 701), (707, 1053), (1058, 1404)]
    ys = [(3, 381), (387, 765)]
    frames = []
    for y0, y1 in ys:
        for x0, x1 in xs:
            part = a[y0 + 5:y0 + 373, x0 + 5:x0 + 341]
            rgb, alpha = matte(part, (255, 255, 255), solid=30, clear=8, holes_min=400)
            fg = drop_specks(alpha > 0.5, 60)
            alpha = alpha * ndimage.binary_dilation(fg, iterations=3)
            frames.append(rgba(rgb, alpha))
    strip(trim_common(frames), 'mono', 220)


# --- Onini, el pato: 9 cuadros comiendo (pantalla verde, grilla 3x3), alineados por las patas. ---
def duck_idle():
    a = load('onini/pato_quieto.jpg')
    h, w = a.shape[:2]
    green = np.median(np.concatenate([a[:8, :8].reshape(-1, 3), a[-8:, -8:].reshape(-1, 3)]), axis=0)
    items = []
    for row in range(3):
        for col in range(3):
            x0, x1 = col * w // 3, (col + 1) * w // 3
            y0, y1 = row * h // 3, (row + 1) * h // 3
            part = a[y0:y1, x0:x1]
            rgb, alpha = matte(part, green, solid=90, clear=40, holes_min=10)
            # Sin las semillas (se dibujan en la app): queda solo el pato.
            fg = drop_specks(alpha > 0.5, 2000)
            alpha = alpha * ndimage.binary_dilation(fg, iterations=3)
            r, g, b = part[..., 0], part[..., 1], part[..., 2]
            feet = fg & (r > 200) & (g > 80) & (g < 190) & (b < 90)
            fy, fx = np.nonzero(feet)
            items.append((rgba(rgb, alpha), fx.mean(), fy.max()))
    left = max(fx for _, fx, _ in items)
    right = max(im.size[0] - fx for im, fx, _ in items)
    top = max(fy for _, _, fy in items)
    bottom = max(im.size[1] - fy for im, _, fy in items)
    out = []
    for im, fx, fy in items:
        canvas = Image.new('RGBA', (int(left + right) + 2, int(top + bottom) + 2), (0, 0, 0, 0))
        canvas.paste(im, (int(round(left - fx)), int(round(top - fy))), im)
        out.append(canvas)
    strip(trim_common(out), 'pato', 200)


# --- Onini bailando: el GIF sin el fondo blanco y con la sombra semitransparente. ---
def duck_gif(size=200):
    gif = Image.open(os.path.join(SRC, 'onini/pato.gif'))
    frames, durations = [], []
    for i in range(gif.n_frames):
        gif.seek(i)
        a = np.asarray(gif.convert('RGB')).astype(int)
        rgb, alpha = matte(a, (252, 254, 252), solid=40, clear=10)
        lum = a.mean(axis=2)
        chroma = a.max(axis=2) - a.min(axis=2)
        # Sombra: gris medio (el contorno es casi negro), en la parte de abajo.
        gray = (lum > 30) & (lum < 85) & (chroma < 25)
        lab, n = ndimage.label(gray)
        shadow = np.zeros(gray.shape, bool)
        for k in range(1, n + 1):
            m = lab == k
            if m.sum() > 400 and np.nonzero(m)[0].mean() > a.shape[0] * 0.75:
                shadow |= m
        shadow = ndimage.binary_closing(shadow, iterations=1)
        rgb = np.where(shadow[..., None], 0, rgb)
        alpha = np.where(shadow, np.minimum(alpha, 0.35), alpha)
        frames.append(rgba(rgb, alpha))
        durations.append(gif.info.get('duration', 50))
    boxes = [f.getbbox() for f in frames]
    box = (min(b[0] for b in boxes), min(b[1] for b in boxes), max(b[2] for b in boxes), max(b[3] for b in boxes))
    frames = [f.crop(box) for f in frames]
    w, h = frames[0].size
    frames = [f.resize((round(w * size / h), size), Image.LANCZOS) for f in frames]
    path = os.path.join(ANIM, 'pato_baile.webp')
    frames[0].save(path, 'WEBP', save_all=True, append_images=frames[1:], duration=durations, loop=0, quality=80, method=4)
    print('pato_baile', len(frames), 'cuadros', frames[0].size, os.path.getsize(path) // 1024, 'KB')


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


# --- Oscar, la oveja: tres hojas de 4 x 2 (camina, come, contento) con la misma caja en todos los cuadros. ---
OSCAR_CELL = 352
OSCAR_BOX = (22, 28, 340, 320)


def oscar(sheet, name):
    a = load(os.path.join('..', '..', 'oscar', sheet))
    rgb, alpha = matte(a, (255, 255, 255), solid=30, clear=8, holes_min=120)
    fg = drop_specks(alpha > 0.4, 60)
    alpha = np.where(ndimage.binary_dilation(fg, iterations=2), alpha, 0)
    x0, y0, x1, y1 = OSCAR_BOX
    boxes = [(c * OSCAR_CELL + x0, r * OSCAR_CELL + y0, c * OSCAR_CELL + x1, r * OSCAR_CELL + y1) for r in range(2) for c in range(4)]
    strip(cells(rgb, alpha, boxes), name, 220)


JOBS = {
    'oscar_camina': lambda: oscar('osacar_camina.jpg', 'oscar_camina'),
    'oscar_come': lambda: oscar('oscar_come.jpg', 'oscar_come'),
    'oscar_contento': lambda: oscar('oscar_contento.jpg', 'oscar_contento'),
    'auris': headphones,
    'girasol': sunflower,
    'regadera': watering_can,
    'pedro': raccoon,
    'carpincho': capybara,
    'pedro_baile': raccoon_gif,
    'senor': gentleman,
    'mono': monkey,
    'pato': duck_idle,
    'pato_baile': duck_gif,
    'mate': lambda: single('le chupa/mate.png', 'mate', 220),
    'equipo_musica': lambda: single('pedrope/equipo_music.jpg', 'equipo_musica', 260, enclosed=True),
    'gato_blanco': lambda: single('gatosbaile/gato.jpg', 'gato_blanco', 260, light=246, chroma=8),
}
# Sin más argumentos arma todo; si no, solo los nombrados (p. ej. `girasol carpincho`).
if __name__ == '__main__':
    for name in sys.argv[3:] or JOBS:
        JOBS[name]()
