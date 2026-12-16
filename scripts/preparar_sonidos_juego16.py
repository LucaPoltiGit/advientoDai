"""Prepara los sonidos de AlmePist (niveles, casa, máquina y menú).

Uso: py -3.12 scripts/preparar_sonidos_juego16.py "cosas son terminar/audios/juego y casa" app/src/main/assets/audios/juego16

Saca el silencio del principio y del final, empareja el volumen y corta los largos (la app los carga enteros en
memoria). Los que se repiten (pasos, ducha, tele...) empalman el final con el principio. Salen en .ogg, que se
repite sin corte; el nombre es el de `GameSound`.
"""
import math
import os
import sys

import numpy as np
import soundfile as sf
from scipy.signal import resample_poly

SRC, OUT = sys.argv[1], sys.argv[2]
RATE = 44100

# nombre en la app: (archivo, segundos como mucho, volumen de 0 a 1, se repite)
SOUNDS = {
    'salto': ('juego/salto', 1, .5, False),
    'caida': ('juego/caida', .5, .45, False),
    'golpe_aire': ('juego/golpe_aire', 1, .5, False),
    'golpe': ('juego/golpe', .6, .7, False),
    'caja_rota': ('juego/caja_rota', 1.6, .8, False),
    'empujar': ('juego/empujar', 1, .5, False),
    'boton': ('juego/boton', 1, .6, False),
    'puerta_abre': ('juego/abrir_puerta', 1.2, .6, False),
    'puerta_cierra': ('juego/cerrar_puerta', 1, .6, False),
    'pelusa_aturdida': ('juego/Pelusa_aturdido', 1, .6, False),
    'pelusa_chau': ('juego/Pelusa_desaparece', 1, .6, False),
    'pelusa_camina': ('juego/Pelusa_camina', .4, .25, False),
    'auch': ('juego/auch_1', 1, .7, False),
    'auch_2': ('juego/auch_2', 1, .7, False),
    'sin_corazones': ('juego/Golpe_sin_vidas', 1, .7, False),
    'moneda': ('juego/meneda', 1.3, .6, False),
    'farol': ('juego/farol', 1, .6, False),
    'nivel_ganado': ('juego/nivel_ganado', 4, .8, False),
    'pasos_patio': ('juego/pasos_nieve', 7, .3, True),
    'pasos_deposito': ('juego/pasos_fabrica', 7, .3, True),
    'pasos_techos': ('juego/pasos_techo', 7, .3, True),
    'mueble_poner': ('casa/poner', .7, .6, False),
    'mueble_girar': ('casa/girar', 1, .5, False),
    'mueble_guardar': ('casa/guardar', .6, .6, False),
    'elegir': ('casa/elegir', 1, .5, False),
    'miau': ('casa/gato', 1, .6, False),
    'ronroneo': ('casa/ronroneo', 5, .6, True),
    'no_llego': ('casa/no_llego', 1, .5, False),
    'usar': ('casa/usar', .6, .5, False),
    'heladera': ('casa/heladera', 1.3, .6, False),
    'inodoro': ('casa/inodoro', 5, .6, False),
    'ducha': ('casa/ducha', 8, .5, True),
    'lavarropas': ('casa/lavaropas', 8, .5, True),
    'agua': ('casa/agua', 8, .5, True),
    'tele': ('casa/tele', 8, .4, True),
    'dormir': ('casa/dormir', 8, .4, True),
    'pileta': ('casa/pileta', 5.3, .5, True),
    'mate': ('casa/mate', 4, .6, False),
    'maquina_moneda': ('maquina moneda/insertar_moneda', 1.2, .6, False),
    'maquina_clavito': ('maquina moneda/maquina_clavito', .35, .35, False),
    'maquina_premio': ('maquina moneda/maquina_premio', 1.6, .7, False),
    'mueble_nuevo': ('maquina moneda/mueble_nuevo', 3, .8, False),
    'menu_tocar': ('menu/click1', .5, .5, False),
    'menu_tocar_2': ('menu/click2', .5, .5, False),
    'menu_tocar_3': ('menu/click3', .5, .5, False),
    'nivel_nuevo': ('menu/nivel_nuevo', 1.8, .7, False),
}
BLEND = .25  # segundos de empalme de los que se repiten


def prepare(name, source, seconds, peak, loops):
    x, rate = sf.read(os.path.join(SRC, source + '.mp3'), always_2d=True)
    x = x.mean(axis=1)
    if rate != RATE:
        g = math.gcd(rate, RATE)
        x = resample_poly(x, RATE // g, rate // g)
    heard = np.flatnonzero(np.abs(x) > max(np.abs(x).max() * .04, .002))
    x = x[max(0, heard[0] - int(.01 * RATE)):heard[-1] + int(.05 * RATE)]
    n = int(seconds * RATE)
    if loops:
        blend = min(int(BLEND * RATE), len(x) // 4)
        x = x[:n + blend]
        tail, x = x[-blend:].copy(), x[:-blend].copy()
        up = np.sqrt(np.linspace(0, 1, blend))
        x[:blend] = x[:blend] * up + tail * up[::-1]
    else:
        x = x[:n]
        fade = min(int(.08 * RATE), len(x) // 3)
        x[-fade:] *= np.linspace(1, 0, fade)
        x[:int(.003 * RATE)] *= np.linspace(0, 1, int(.003 * RATE))
    # Un pico suelto no puede dejar bajo todo lo demás: se mide sin el 0,1 % más fuerte.
    x = np.clip(x * peak / np.quantile(np.abs(x), .999), -.97, .97)
    sf.write(os.path.join(OUT, name + '.ogg'), x, RATE, format='OGG', subtype='VORBIS')
    print(f'{name}: {len(x) / RATE:.2f} s')


for key, spec in SOUNDS.items():
    prepare(key, *spec)
