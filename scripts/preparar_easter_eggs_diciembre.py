"""Prepara los easter eggs del 16/12: 123 pato, Cuando alguien me amaba, Juan Carlos, La calabaza, Perry,
Nonono el coco no y ¿Sabés cómo salir de aquí?

Uso: PYTHONUTF8=1 py -3.12 scripts/preparar_easter_eggs_diciembre.py "cosas son terminar/eastereggs/listo" app/src/main/assets <cuadros> [nombres...]

<cuadros>: carpeta con los cuadros de los videos y el audio de los de gatitos, que saca `scripts/cuadros_video.ps1`
(usa lo que trae Windows, sin instalar nada):
  -n pato -from 0 -to 25 -fps 12.5 -h 540       -> <cuadros>/pato/NNNN.img
  -n calabaza -from 0 -to 14.15 -fps 15 -h 1280 -audio -> <cuadros>/calabaza/NNNN.img y calabaza.wav
  -n coco -from 0 -to 13.75 -fps 15 -h 1280 -audio -> <cuadros>/coco/NNNN.img y coco.wav
"""
import glob
import os
import shutil
import sys

import numpy as np
import soundfile as sf
from PIL import Image
from scipy import ndimage

SRC, OUT, VIDEO = sys.argv[1:4]
ONLY = sys.argv[4:]
ANIM = os.path.join(OUT, 'eggs', 'anim')
AUDIO = os.path.join(OUT, 'audios')
sys.argv = [sys.argv[0], SRC, os.path.join(OUT, 'eggs')]
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from preparar_easter_eggs_v2 import matte, rgba  # noqa: E402


def sheet(rel, cols, rows, holes=0, anchor='feet', shift=0, gaps=()):
    """Los dibujos de una hoja en grilla: cada pieza va a la celda donde está su centro.

    Los dibujos no están a la distancia exacta de las celdas: se ajusta una recta a sus posiciones y cada
    uno se corre según su lugar en esa recta, así no tiemblan. Todos quedan apoyados abajo.
    [shift]: píxeles que se corre el límite entre celdas a la izquierda (las semillas del pato se pasan).
    [gaps]: centros (x, y de 0 a 1 en la celda) de huecos de fondo encerrados, como el que queda entre dos gatitos.
    """
    a = np.asarray(Image.open(os.path.join(SRC, rel)).convert('RGB')).astype(int)
    h, w = a.shape[:2]
    extra = np.zeros((h, w), bool)
    if gaps:
        white = np.abs(a - 255).max(axis=2) < 30
        lab, n = ndimage.label(white)
        found = []
        for i, (cy, cx) in enumerate(ndimage.center_of_mass(white, lab, range(1, n + 1))):
            fx, fy = cx * cols / w % 1, cy * rows / h % 1
            if any(abs(fx - x) < 0.04 and abs(fy - y) < 0.05 for x, y in gaps):
                if (lab == i + 1).sum() > 14:
                    found.append(i + 1)
        extra = ndimage.binary_dilation(np.isin(lab, found), iterations=1)
        print(rel, 'huecos', [int((lab == i).sum()) for i in found])
    rgb, alpha = matte(a, (255, 255, 255), solid=34, clear=10, holes_min=holes, ramp=120, extra_bg=extra)
    lab, n = ndimage.label(ndimage.binary_dilation(alpha > 0.4, iterations=2))
    owner = np.full(n + 1, -1)
    big = [None] * (cols * rows)
    areas = ndimage.sum(alpha > 0.4, lab, range(1, n + 1))
    for i, (cy, cx) in enumerate(ndimage.center_of_mass(lab > 0, lab, range(1, n + 1))):
        if areas[i] < 12:
            continue
        cell = min(int(cy * rows / h), rows - 1) * cols + min(int((cx + shift) * cols / w), cols - 1)
        owner[i + 1] = cell
        if big[cell] is None or areas[i] > areas[big[cell] - 1]:
            big[cell] = i + 1
    px = []
    for cell in range(cols * rows):
        ys, xs = np.where((lab == big[cell]) & (alpha > 0.4))
        foot = ys.max()
        near = xs[ys > foot - (foot - ys.min()) * 0.1] if anchor == 'feet' else xs
        px.append((near.min() if anchor == 'left' else (near.min() + near.max()) / 2, foot))
    c = np.tile(np.arange(cols), rows)
    slope, start = np.polyfit(c, [p[0] for p in px], 1)
    frames, pad = [], w // cols
    for cell in range(cols * rows):
        mine = owner[lab] == cell
        al = alpha * mine
        x = int(round(start + slope * (cell % cols)))
        y = px[cell][1]
        big_canvas = Image.new('RGBA', (pad * 2, h // rows + 40), (0, 0, 0, 0))
        big_canvas.paste(rgba(rgb, al), (pad - x, h // rows + 20 - y))
        frames.append(big_canvas)
    print(rel, 'separacion', round(slope, 1), 'desvios', [round(p[0] - start - slope * k) for p, k in zip(px, c)])
    return frames


def save_strip(frames, name, height):
    boxes = [f.getbbox() for f in frames]
    box = (min(b[0] for b in boxes) - 2, min(b[1] for b in boxes) - 2, max(b[2] for b in boxes) + 2, max(b[3] for b in boxes) + 1)
    frames = [f.crop(box) for f in frames]
    w, h = frames[0].size
    width = round(w * height / h)
    out = Image.new('RGBA', (width * len(frames), height), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        out.paste(f.resize((width, height), Image.LANCZOS), (i * width, 0))
    path = os.path.join(ANIM, name + '.webp')
    out.save(path, 'WEBP', quality=88, method=6)
    print('  ', name, len(frames), 'cuadros de', width, 'x', height, os.path.getsize(path) // 1024, 'KB')


def unscreen(im):
    """Saca la pantalla verde: alfa según cuánto le gana el verde a los otros dos, y sin reflejo verde."""
    a = np.asarray(im).astype(float)
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    other = np.maximum(r, b)
    alpha = 1 - np.clip((g - other - 14) / 110, 0, 1)
    out = np.dstack([r, np.minimum(g, other), b])
    # En el borde, el color del píxel lleno más cercano: no arrastra el verde.
    solid = alpha > 0.97
    _, (iy, ix) = ndimage.distance_transform_edt(~solid, return_indices=True)
    out = np.where(solid[..., None], out, out[iy, ix])
    alpha = np.where(alpha < 0.06, 0, alpha)
    return out, alpha


def frames_of(name):
    for path in sorted(glob.glob(os.path.join(VIDEO, name, '*.img'))):
        yield Image.open(path).convert('RGB')


def save_animation(frames, name, millis, quality):
    path = os.path.join(ANIM, name + '.webp')
    frames[0].save(path, 'WEBP', save_all=True, append_images=frames[1:], duration=millis, loop=0,
                   quality=quality, alpha_quality=80, method=4)
    print('  ', name, len(frames), 'cuadros de', frames[0].size, os.path.getsize(path) // 1024, 'KB')


def audio(rel, name):
    data, rate = sf.read(os.path.join(SRC, rel))
    peak = np.abs(data).max()
    print('  ', name, 'pico', round(float(peak), 2))
    if peak > 0.6:
        shutil.copyfile(os.path.join(SRC, rel), os.path.join(AUDIO, name))
    else:
        # Muy bajito al lado de los demás: se sube.
        sf.write(os.path.join(AUDIO, name), data * 0.85 / peak, rate, format='MP3')


def pato():
    save_strip(sheet('123Pato/pato.jpg', 3, 3, shift=30), '123pato', 220)
    frames = []
    for im in frames_of('pato'):
        rgb, alpha = unscreen(im)
        # La sombra del piso: marrón parejo, se pasa a negro semitransparente.
        y0 = int(im.height * 0.88)
        brown = (np.abs(rgb - np.array([112, 100, 92])).max(axis=2) < 45) & (rgb.max(axis=2) - rgb.min(axis=2) < 40)
        brown[:y0] = False
        rgb[brown] = 0
        alpha[brown] = np.minimum(alpha[brown], 0.3)
        frames.append(rgba(rgb, alpha))
    boxes = [f.getbbox() for f in frames]
    box = (min(b[0] for b in boxes), min(b[1] for b in boxes), max(b[2] for b in boxes), max(b[3] for b in boxes))
    frames = [f.crop(box) for f in frames]
    k = 240 / frames[0].height
    frames = [f.resize((round(f.width * k), 240), Image.LANCZOS) for f in frames]
    save_animation(frames, '123pato_baile', 80, 70)
    audio('123Pato/123pato.mp3', '123pato.mp3')


def amaba():
    parts = {n: sheet(f'cuando alguien me amaba/{f}.jpg', 4, 2) for n, f in
             (('pestanea', 'pestañando'), ('golpe', 'golpe'), ('llora', 'llorar'), ('canta', 'cantando'))}
    # Llorando con la mano en la cara queda papel blanco encerrado contra el pelo. Solo en ese cuadro: en otros
    # lo blanco encerrado es el pañuelo o los ojos.
    parts['llora'][3] = sheet('cuando alguien me amaba/llorar.jpg', 4, 2, holes=15)[3]
    # Todas las hojas a la misma altura (parado, cuadro 0) y en una sola tira con la misma caja.
    tall = {n: f[0].getbbox()[3] - f[0].getbbox()[1] for n, f in parts.items()}
    top = max(tall.values())
    frames = []
    for n, fs in parts.items():
        k = top / tall[n]
        for f in fs:
            g = f.resize((round(f.width * k), round(f.height * k)), Image.LANCZOS)
            canvas = Image.new('RGBA', (700, 560), (0, 0, 0, 0))
            canvas.paste(g, (350 - g.width // 2, 540 - round((f.height - 20) * k)))
            frames.append(canvas)
    save_strip(frames, 'amaba', 230)
    audio('cuando alguien me amaba/cuandoAlguin.mp3', 'cuando_alguien.mp3')


def juan_carlos():
    frames = sheet('juan carlos/fantasma.jpg', 3, 3, anchor='left')
    save_strip(frames, 'juan_carlos', 220)
    audio('juan carlos/HOLA JUAN CARLOS COMO ESTAS CHUPAPIJA.mp3', 'juan_carlos.mp3')


def calabaza():
    save_strip(sheet('la calabaza/gatitos.jpg', 3, 3, gaps=((0.36, 0.57), (0.64, 0.57))), 'calabaza_gatitos', 200)
    dancing_cats('calabaza')


def coco():
    save_strip(sheet('nonono el coco no/nonono.png', 3, 3, gaps=((0.35, 0.60),)), 'coco_gatitos', 200)
    dancing_cats('coco')


def sabes():
    # El caballo tiene el mismo tamaño en todas las hojas: cada personaje va en una sola tira.
    folder = 'Sabes como salir de aqui/'
    still = ((0.77, 0.655), (0.80, 0.68), (0.56, 0.575), (0.28, 0.95), (0.44, 0.96), (0.61, 0.97))
    gaps = {'tCamina': ((0.78, 0.49), (0.58, 0.43), (0.28, 0.81), (0.65, 0.79))}
    for names, out in ((('iespera', 'ihablando', 'iEnojada'), 'sabes_i'), (('tCamina', 'tManzana'), 'sabes_t')):
        save_strip([f for n in names for f in sheet(folder + n + '.webp', 3, 3, gaps=gaps.get(n, still))], out, 230)
    for rel, name in (('tuSabes', 'tu_sabes'), ('aLosCaballos', 'a_los_caballos'), ('tuSabessss', 'tu_sabesss')):
        audio(folder + rel + '.mp3', name + '.mp3')


def dancing_cats(name):
    """El video de los tres gatitos sin la pantalla verde, y su audio."""
    cut = [unscreen(im) for im in frames_of(name)]
    boxes = []
    for _, alpha in cut:
        ys, xs = np.where(ndimage.binary_opening(alpha > 0.5, iterations=3))
        boxes.append((xs.min(), ys.min(), xs.max() + 1, ys.max() + 1))
    b = np.array(boxes, float)
    # El video se aleja y se acerca: la "cámara" los sigue suave para que siempre se vean grandes.
    soft = lambda v: ndimage.gaussian_filter1d(v, 7, mode='nearest')
    wide, tall = 360, 300
    k = soft(np.minimum((wide - 6) / (b[:, 2] - b[:, 0]), (tall - 4) / (b[:, 3] - b[:, 1])))
    cx, foot = soft((b[:, 0] + b[:, 2]) / 2), soft(b[:, 3])
    frames = []
    for i, (rgb, alpha) in enumerate(cut):
        scale = min(k[i], (wide - 2) / (b[i, 2] - b[i, 0]), (tall - 2) / (b[i, 3] - b[i, 1]))
        im = rgba(rgb, alpha)
        im = im.resize((round(im.width * scale), round(im.height * scale)), Image.LANCZOS)
        left = int(np.clip(round(cx[i] * scale - wide / 2), round(b[i, 2] * scale) - wide, round(b[i, 0] * scale)))
        low = max(round(foot[i] * scale), round(b[i, 3] * scale))
        frames.append(im.crop((left, low - tall, left + wide, low)))
    millis = [67 if i % 3 else 66 for i in range(len(frames))]
    save_animation(frames, name, millis, 72)
    data, rate = sf.read(os.path.join(VIDEO, name + '.wav'))
    path = os.path.join(AUDIO, name + '.ogg')
    with sf.SoundFile(path, 'w', rate, data.shape[1], format='OGG', subtype='VORBIS') as f:
        for i in range(0, len(data), rate):
            f.write(data[i:i + rate])
    print('   audio', round(len(data) / rate, 2), 's')


def perry():
    save_strip(sheet('perry/Wait.jpg', 4, 2), 'perry_espera', 150)
    save_strip(sheet('perry/pose.jpg', 4, 2, holes=120), 'perry_pose', 260)
    a = np.asarray(Image.open(os.path.join(SRC, 'perry/gorro.jpg')).convert('RGB')).astype(int)
    rgb, alpha = matte(a, (255, 255, 255), ramp=120)
    im = rgba(rgb, alpha)
    im = im.crop(im.getbbox())
    im.thumbnail((240, 240), Image.LANCZOS)
    im.save(os.path.join(OUT, 'eggs', 'perry_gorro.webp'), 'WEBP', quality=90, method=6)
    print('   gorro', im.size)
    for rel, name in (('un ornitorrinco', 'perry_un_ornitorrinco'), ('sombrero', 'perry_sombrero'),
                      ('perrryyyy', 'perry_perry'), ('perry el ornitorrinco', 'perry_el_ornitorrinco')):
        audio(f'perry/{rel}.mp3', name + '.mp3')


for job in (pato, amaba, juan_carlos, calabaza, perry, coco, sabes):
    if not ONLY or job.__name__ in ONLY:
        job()
