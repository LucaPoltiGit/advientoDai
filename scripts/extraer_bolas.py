"""Saca cada bolita de las hojas de 5 (fondo blanco) y la guarda como WebP cuadrado con fondo transparente.

Uso: python scripts/extraer_bolas.py <carpeta con las hojas .png> app/src/main/assets/tree/ornaments
Los archivos quedan como <hoja>_<1..5>.webp, numerados de izquierda a derecha.
"""
SIZE = 192
import sys, glob, os
import numpy as np
from PIL import Image
from scipy import ndimage
src, out = sys.argv[1], sys.argv[2]
for f in sorted(glob.glob(os.path.join(src, '*.png'))):
    name = os.path.splitext(os.path.basename(f))[0].lower()
    a = np.asarray(Image.open(f).convert('RGB')).astype(int)
    # "fondo" = casi blanco y sin saturación; solo lo conectado al borde
    light = (a.min(axis=2) > 236) & (a.max(axis=2) - a.min(axis=2) < 12)
    lab, n = ndimage.label(light)
    border = set(np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))) - {0}
    bg = np.isin(lab, list(border))
    fg = ~bg
    flab, fn = ndimage.label(fg)
    objs = ndimage.find_objects(flab)
    comps = []
    for i, sl in enumerate(objs, 1):
        h = sl[0].stop - sl[0].start; w = sl[1].stop - sl[1].start
        area = (flab[sl] == i).sum()
        comps.append((i, sl, w, h, area))
    balls = [c for c in comps if c[3] > 120 and c[2] > 120 and c[3] > 0.6 * c[2]]
    balls.sort(key=lambda c: c[1][1].start)
    print(name, len(balls), [(c[2], c[3]) for c in balls])
    for k, (i, sl, w, h, area) in enumerate(balls, 1):
        mask = ndimage.binary_erosion(ndimage.binary_fill_holes(flab == i), iterations=2)
        # borde suave: difumina 1px la máscara
        alpha = ndimage.gaussian_filter(mask.astype(float), 0.7)
        alpha = np.clip(alpha * 1.15, 0, 1)
        y0, y1, x0, x1 = sl[0].start, sl[0].stop, sl[1].start, sl[1].stop
        pad = 2
        y0, x0 = max(0, y0 - pad), max(0, x0 - pad); y1, x1 = y1 + pad, x1 + pad
        rgba = np.dstack([a[y0:y1, x0:x1], (alpha[y0:y1, x0:x1] * 255)]).astype(np.uint8)
        im = Image.fromarray(rgba, 'RGBA')
        side = max(im.size); canvas = Image.new('RGBA', (side, side), (0, 0, 0, 0))
        canvas.paste(im, ((side - im.size[0]) // 2, (side - im.size[1]) // 2))
        canvas.resize((SIZE, SIZE), Image.LANCZOS).save(os.path.join(out, f'{name}_{k}.webp'), 'WEBP', quality=88)
