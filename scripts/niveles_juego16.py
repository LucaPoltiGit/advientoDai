"""Arma los 9 niveles del juego del 16: dibuja cada uno en PNG y escribe los archivos Kotlin.

Uso: python scripts/niveles_juego16.py docs/juego-16/niveles

Los niveles se editan acá (no en los .kt, que se pisan): ground = suelo con su altura, pit = pozo,
plat = plataforma, fill = rellenar con un carácter (leyenda en PlatformerLevel.parse), put = una celda.
Reglas del motor: el salto sube 2 bloques (no 3) y cruza hasta 4; las personas necesitan 2 de alto
para pasar y los gatos 1; las frágiles no se caen al romper la de abajo; la Pelusa también aprieta botones.
"""
import os
import sys
from PIL import Image, ImageDraw

OUT = sys.argv[1]


class G:
    def __init__(self, w, h=12):
        self.w, self.h = w, h
        self.c = [['.'] * w for _ in range(h)]

    def put(self, x, y, ch):
        assert 0 <= x < self.w and 0 <= y < self.h, (x, y)
        self.c[y][x] = ch

    def fill(self, x0, x1, y0, y1, ch):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, ch)

    def ground(self, x0, x1, top):
        self.fill(x0, x1, 0, self.h - 1, '.')
        self.fill(x0, x1, top, self.h - 1, '#')

    def pit(self, x0, x1):
        self.fill(x0, x1, 0, self.h - 1, '.')

    def plat(self, x0, x1, y):
        self.fill(x0, x1, y, y, '=')

    def rows(self):
        return [''.join(r) for r in self.c]


COL = {
    '#': (120, 90, 60), 'B': (170, 70, 60), '=': (200, 160, 90), 'P': (60, 160, 60),
    'C': (150, 100, 40), 'F': (230, 120, 120), 'E': (110, 110, 110), 'S': (250, 220, 80),
    'G': (240, 80, 200), 'o': (255, 200, 0), 'r': (230, 40, 40), 'a': (40, 90, 230), 'y': (230, 200, 30),
    'R': (150, 20, 20), 'A': (20, 50, 150), 'Y': (150, 130, 10),
}


def render(name, rows):
    s = 14
    h, w = len(rows), len(rows[0])
    im = Image.new('RGB', (w * s, h * s), (225, 235, 245))
    d = ImageDraw.Draw(im)
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch == '.':
                continue
            box = [x * s, y * s, x * s + s - 1, y * s + s - 1]
            if ch in 'RAY':
                box[1] -= 2 * s
            if ch == 'G':
                box = [x * s, (y - 1) * s, x * s + 2 * s - 1, y * s + s - 1]
            if ch == 'o':
                d.ellipse(box, fill=COL[ch], outline=(0, 0, 0))
            else:
                d.rectangle(box, fill=COL[ch], outline=(40, 40, 40))
            if ch not in '#B=':
                d.text((x * s + 3, y * s + 1), ch, fill=(0, 0, 0))
    for x in range(0, w, 5):
        d.text((x * s + 1, 0), str(x), fill=(90, 90, 90))
    im.save(f'{OUT}/{name}.png')


def tower(g, x, floor, n):
    """Torre de n cajas frágiles apoyada en la fila floor (la de arriba del suelo)."""
    g.fill(x, x, floor - n, floor - 1, 'F')


def door(g, x, y, ch):
    """Puerta (3 de alto, marcada abajo) con un ladrillo encima: no se salta desde una caja."""
    g.put(x, y, ch)
    g.put(x, y - 3, 'B')


def pen(g, x, floor, button, w=2):
    """Corral de 1 de hondo con botones en todo el piso: una Pelusa adentro los aprieta siempre."""
    g.fill(x, x + w - 1, floor, floor, '.')
    for i in range(w):
        g.put(x + i, floor, button)


LEVELS = {}

# ---------- 16 · Patio: saltar, plataformas, romper cajas, una Pelusa ----------
g = G(78)
g.ground(0, 77, 10)
g.put(2, 9, 'P')
g.put(7, 8, 'o')                      # 1: en el camino
g.pit(11, 12)
g.ground(17, 21, 9)
g.ground(22, 25, 8)
g.pit(30, 40)
g.plat(32, 34, 8)
g.plat(37, 39, 7)
g.plat(34, 36, 5)
g.put(35, 4, 'o')                     # 2: plataforma de arriba
g.fill(46, 46, 7, 9, 'F')             # pared de cajas frágiles
g.put(52, 9, 'S')
g.fill(60, 61, 8, 9, 'B')             # escalón de ladrillo
g.plat(63, 65, 6)
g.put(64, 5, 'o')                     # 3: arriba de la Pelusa
g.put(69, 9, 'E')
g.put(75, 9, 'G')
LEVELS[16] = g

# ---------- 17 · Patio: cajas ----------
g = G(86)
g.ground(0, 85, 10)
g.put(2, 9, 'P')
g.put(6, 9, 'C')
g.ground(10, 14, 7)                   # pared de 3: empujar la caja y subirse
g.put(12, 5, 'o')                     # 1: arriba de la pared
g.ground(15, 18, 10)
tower(g, 21, 10, 2)                   # caja arriba de dos frágiles: romperlas para bajarla
g.put(21, 7, 'C')
g.ground(24, 28, 7)                   # pared de 3: hace falta la caja que bajó
g.pit(29, 31)
g.put(34, 9, 'S')
tower(g, 40, 10, 3)                   # torre de 3 frágiles que corta el paso
g.put(40, 4, 'o')                     # 2: romper solo la de arriba, subirse a las otras dos y saltar
                                      #    (en la fila 5 se agarraba desde el piso rompiendo las 3)
g.put(46, 9, 'E')
g.pit(53, 55)
g.ground(57, 58, 8)                   # escalón para subir al techo de la casita
g.fill(59, 63, 7, 7, 'B')             # techo de la casita
g.fill(63, 63, 8, 9, 'F')             # entrada por la derecha
g.put(60, 9, 'o')                     # 3: adentro de la casita (dar la vuelta por el techo)
g.put(69, 9, 'C')
g.ground(73, 77, 7)                   # última pared de 3
g.put(80, 9, 'E')
g.put(83, 9, 'G')
LEVELS[17] = g

# ---------- 18 · Patio: botones, puertas y Pelusas ----------
g = G(92)
g.ground(0, 91, 10)
g.put(2, 9, 'P')
g.put(5, 9, 'C')
g.put(8, 9, 'r')                      # rojo: empujar la caja arriba del botón
door(g, 12, 9, 'R')
g.put(15, 8, 'o')                     # 1: pasando la primera puerta
g.fill(19, 19, 8, 9, 'B')             # la Pelusa camina entre este muro y el corral
g.put(23, 9, 'E')
pen(g, 28, 10, 'a')                   # azul: aturdirla y empujarla al corral; la puerta queda abierta
door(g, 35, 9, 'A')
tower(g, 38, 10, 2)                   # caja sobre frágiles: romperlas y usar la caja
g.put(38, 7, 'C')
g.fill(40, 42, 7, 7, 'B')             # alero de ladrillo: solo se sube desde la caja
g.put(41, 6, 'o')                     # 2: arriba del alero
g.put(44, 9, 'S')
g.put(46, 9, 'B')
g.put(49, 9, 'E')                     # amarillo: la Pelusa pisa el botón al pasar; aturdida arriba, 5 s
g.put(51, 9, 'y')
door(g, 55, 9, 'Y')
g.put(62, 9, 'E')
g.fill(65, 67, 7, 7, 'B')             # alero alto
g.put(66, 6, 'o')                     # 3: subirse a la Pelusa aturdida y saltar al alero
g.put(78, 9, 'E')
g.put(88, 9, 'G')
LEVELS[18] = g

# ---------- 19 · Depósito: trepar las estanterías ----------
F = 16
g = G(96, 18)
g.ground(0, 95, F)
g.put(2, F - 1, 'P')
g.put(5, F - 2, 'o')                  # 1: en el camino
g.plat(6, 8, F - 2)                   # estanterías en zigzag hasta el entrepiso
g.plat(10, 12, F - 4)
g.plat(14, 16, F - 6)
g.plat(18, 44, F - 8)                 # entrepiso
g.fill(22, 22, F - 7, F - 1, 'B')     # pared de cajas: por abajo no se pasa
g.put(30, F - 9, 'E')
tower(g, 36, F - 8, 3)                # torre de frágiles arriba del entrepiso
g.put(36, F - 14, 'o')                # 2: romper solo la de arriba
g.put(32, F - 1, 'E')                 # abajo del entrepiso, una Pelusa cuida la moneda
g.put(24, F - 1, 'o')                 # 3: bajar del entrepiso y volver por abajo
g.put(48, F - 1, 'S')
g.ground(52, 54, F - 2)               # repisa con caja: cae arriba de la otra
g.put(53, F - 3, 'C')
g.put(55, F - 1, 'C')
g.ground(56, 60, F - 4)               # pared de 4
g.put(66, F - 1, 'E')
g.put(72, F - 1, 'E')
g.fill(76, 76, F - 3, F - 1, 'F')
g.pit(80, 82)
g.put(85, F - 1, 'S')
g.put(89, F - 1, 'E')
g.put(93, F - 1, 'G')
LEVELS[19] = g

# ---------- 20 · Depósito: corrales ----------
g = G(104)
g.ground(0, 103, 10)
g.put(2, 9, 'P')
g.put(6, 8, 'o')                      # 1: en el camino
g.fill(10, 12, 10, 10, '.')           # corral: la Pelusa pisa el botón amarillo cada tanto
g.put(11, 10, 'E')
g.put(12, 10, 'y')
g.put(10, 10, 'o')                    # 2: adentro del corral, al lado de la Pelusa
door(g, 17, 9, 'Y')
g.put(21, 9, 'S')
g.ground(24, 30, 8)                   # repisa con una Pelusa que da vuelta en el borde
g.put(27, 7, 'E')
pen(g, 31, 10, 'a')                   # azul: aturdirla y tirarla de la repisa al corral
door(g, 37, 9, 'A')
g.put(42, 7, 'C')                     # rojo: romper la frágil y la caja cae sobre el botón
g.put(42, 8, 'F')
g.put(42, 9, 'r')
door(g, 47, 9, 'R')                   # un botón, dos puertas rojas
g.put(51, 9, 'E')
door(g, 55, 9, 'R')
g.put(60, 9, 'C')
g.ground(64, 66, 7)
g.plat(68, 70, 5)
g.put(69, 4, 'o')                     # 3: caja + pared + plataforma
g.put(75, 9, 'E')
g.put(80, 9, 'E')
g.fill(84, 85, 7, 9, 'F')
g.put(88, 9, 'S')
g.pit(91, 93)
g.put(100, 9, 'G')
LEVELS[20] = g

# ---------- 21 · Depósito: todo junto ----------
g = G(110)
g.ground(0, 109, 10)
g.put(2, 9, 'P')
g.put(7, 8, 'o')                      # 1: en el camino
g.ground(10, 14, 8)
g.put(13, 7, 'C')                     # amarillo: tirar la caja de la repisa sobre el botón
g.put(15, 9, 'y')
door(g, 20, 9, 'Y')
g.put(25, 9, 'E')                     # sin cajas: la Pelusa aturdida es el escalón para la pared
g.ground(29, 31, 7)                   # pared de 3
g.put(33, 9, 'S')
tower(g, 39, 10, 4)                   # torre de 4 frágiles
g.put(39, 3, 'o')                     # 2: romper exactamente las 2 de arriba
g.put(43, 9, 'B')
g.put(46, 9, 'E')
pen(g, 50, 10, 'r')                   # rojo: empujarla al corral
door(g, 56, 9, 'R')
g.put(59, 9, 'C')
g.plat(60, 62, 7)                     # estanterías (desde la caja)
g.plat(64, 66, 5)
g.plat(68, 70, 3)
g.put(69, 2, 'o')                     # 3: arriba de las estanterías
g.put(65, 9, 'E')
g.pit(74, 76)
g.put(77, 9, 'S')                     # farol después del último pozo (al lado de la meta no servía)
g.ground(79, 81, 8)
g.put(81, 7, 'C')
g.put(82, 9, 'C')
g.ground(83, 87, 6)                   # pared de 4: hace falta la pila de dos cajas
g.put(92, 9, 'E')
g.put(96, 9, 'E')
g.fill(99, 99, 7, 9, 'F')
g.put(106, 9, 'G')
LEVELS[21] = g

# ---------- 22 · Techos: saltar entre techos ----------
g = G(100, 13)
g.ground(0, 14, 11)
g.put(2, 10, 'P')
g.put(7, 9, 'o')                      # 1: en el camino
g.fill(11, 11, 9, 10, 'B')            # chimenea
g.pit(15, 16)
g.ground(17, 28, 9)
g.fill(23, 23, 7, 8, 'B')
g.put(26, 8, 'E')
g.pit(29, 30)
g.ground(31, 38, 10)
g.plat(33, 35, 8)
g.plat(36, 38, 6)
g.put(37, 5, 'o')                     # 2: guirnaldas de arriba
g.pit(39, 42)
g.plat(40, 41, 9)
g.ground(43, 55, 9)
g.put(45, 8, 'S')
g.fill(49, 49, 6, 8, 'F')
g.put(52, 8, 'E')
g.pit(56, 58)
g.ground(59, 70, 11)
g.fill(63, 64, 9, 10, 'B')
g.put(67, 10, 'E')
g.pit(71, 75)
g.plat(72, 74, 9)
g.put(73, 5, 'o')                     # 3: salto alto en la guirnalda del medio
g.ground(76, 99, 10)
g.put(79, 9, 'S')
g.put(84, 9, 'E')
g.put(88, 9, 'E')
g.fill(91, 91, 8, 9, 'B')
g.put(96, 9, 'G')
LEVELS[22] = g

# ---------- 23 · Techos: subir al edificio ----------
g = G(80, 18)
g.ground(0, 79, 16)
g.put(2, 15, 'P')
g.put(6, 15, 'C')
g.ground(10, 23, 13)                  # casa baja: caja + salto
g.ground(24, 40, 6)                   # edificio alto
g.plat(18, 20, 11)                    # guirnaldas en zigzag
g.plat(13, 15, 9)
g.plat(18, 21, 7)
g.put(14, 8, 'o')                     # 1: en el camino
g.put(21, 12, 'E')
g.put(27, 5, 'C')                     # rojo: caja arriba del botón
g.put(30, 5, 'r')
door(g, 34, 5, 'R')
g.put(36, 5, 'S')
g.plat(37, 39, 4)
g.put(38, 3, 'o')                     # 2: arriba del edificio
g.pit(41, 43)
g.plat(42, 42, 11)
g.put(42, 10, 'o')                    # 3: abajo, entre los edificios
g.ground(44, 58, 9)
g.fill(50, 50, 6, 8, 'F')
g.put(55, 8, 'E')
g.pit(59, 61)
g.ground(62, 79, 7)
g.put(70, 6, 'E')
g.put(76, 6, 'G')
LEVELS[23] = g

# ---------- 24 · Nochebuena: todo junto ----------
g = G(120, 14)
g.ground(0, 20, 12)
g.put(2, 11, 'P')
g.pit(21, 22)
g.ground(23, 51, 10)
g.fill(29, 29, 8, 9, 'B')
g.put(33, 9, 'E')
g.fill(38, 40, 10, 10, '.')           # corral con la Pelusa y el botón amarillo
g.put(39, 10, 'E')
g.put(40, 10, 'y')
door(g, 45, 9, 'Y')
g.put(48, 9, 'S')
g.ground(52, 55, 8)
g.put(55, 7, 'C')                     # azul: tirar la caja de la repisa
g.ground(56, 63, 10)
g.put(57, 9, 'a')
door(g, 60, 9, 'A')
g.put(62, 9, 'C')
g.ground(64, 71, 7)                   # pared de 3
g.plat(67, 69, 5)
g.put(68, 4, 'o')                     # 2: plataforma arriba de la pared
g.pit(72, 74)
g.put(73, 5, 'o')                     # 3: en el aire, saltando el pozo
g.ground(75, 99, 10)
g.put(77, 9, 'S')
tower(g, 82, 10, 4)                   # torre de 4 frágiles
g.put(82, 3, 'o')                     # 1: romper exactamente las 2 de arriba
g.put(87, 9, 'E')
g.put(91, 9, 'E')                     # sin caja: la Pelusa aturdida es el escalón al techo final
g.ground(96, 119, 7)                  # techo final
g.put(103, 6, 'E')
g.put(108, 4, 'C')                    # rojo: romper la frágil y la caja cae sobre el botón
g.put(108, 5, 'F')
g.put(108, 6, 'r')
door(g, 112, 6, 'R')
g.put(116, 6, 'G')
LEVELS[24] = g

os.makedirs(OUT, exist_ok=True)
for day, lv in LEVELS.items():
    rows = lv.rows()
    render(f'nivel_{day}', rows)
    coins = sum(r.count('o') for r in rows)
    assert coins == 3, (day, coins)
    print(day, len(rows[0]), 'x', len(rows))

# ---------- Kotlin ----------
SCENE = {16: 'Yard', 17: 'Yard', 18: 'Yard', 19: 'Warehouse', 20: 'Warehouse', 21: 'Warehouse',
         22: 'Rooftops', 23: 'Rooftops', 24: 'Rooftops'}
DOC = {
    16: 'Patio nevado. Saltar pozos y escalones, plataformas, una pared de cajas frágiles y la primera Pelusa.',
    17: 'Patio nevado. Cajas: empujarlas para subir paredes de 3, romper las frágiles para bajar la caja que está\n * arriba, la torre de 3 frágiles (romper solo la de arriba para llegar a la moneda) y la casita escondida.',
    18: 'Patio nevado. Botones y Pelusas: la caja arriba del botón rojo, la Pelusa aturdida empujada al corral\n * azul (la puerta queda abierta), la caja bajada de las frágiles para el alero, la Pelusa que pisa el\n * amarillo al pasar y la Pelusa aturdida como escalón para la moneda del alero alto.',
    19: 'Depósito. Trepar estanterías en zigzag hasta el entrepiso (abajo lo corta una pared), la torre de frágiles\n * arriba, la moneda de abajo del entrepiso (bajar y volver) y la caja que cae arriba de otra.',
    20: 'Depósito. Corrales: la Pelusa del corral abre la puerta amarilla cada tanto, la de la repisa se tira al\n * corral azul, la caja que cae sobre el botón rojo abre dos puertas.',
    21: 'Depósito. Todo junto: caja desde la repisa al botón, la Pelusa aturdida como escalón (no hay cajas), la\n * torre de 4 frágiles (romper exactamente 2), el corral rojo, estanterías y la pila de dos cajas.',
    22: 'Techos de noche. Saltar entre techos a distintas alturas, chimeneas, guirnaldas para cruzar y Pelusas.',
    23: 'Techos de noche. Subir de la vereda al edificio alto por guirnaldas en zigzag, la puerta roja arriba y\n * cruzar a los otros techos. Más alto que los demás: la cámara sube.',
    24: 'Nochebuena. El último: corral con la Pelusa, caja desde la repisa, la torre de 4 frágiles, el pozo con la\n * moneda en el aire, la Pelusa como escalón al techo final y la caja que cae sobre el botón rojo.',
}
DECOR = {
    16: [('snowman', 1, 1.5, False), ('sign', 5, 1.1, False), ('pine', 15, 2.3, False), ('bush', 20, 0.9, False),
         ('lamp', 28, 2.6, False), ('fence', 43, 1.0, False), ('mailbox', 50, 1.1, False), ('logs', 56, 0.55, False),
         ('pine', 67, 1.8, False), ('sled', 71, 0.55, True), ('lamp', 77, 2.6, False)],
    17: [('sign', 4, 1.1, False), ('pine', 12, 2.0, False), ('bush', 17, 0.9, False), ('logs', 21, 0.55, False),
         ('lamp', 34, 2.6, False), ('snowman', 50, 1.5, False), ('fence', 67, 1.0, False), ('gift', 75, 0.5, True),
         ('mailbox', 82, 1.1, False)],
    18: [('snowman', 1, 1.5, False), ('fence', 16, 1.0, False), ('lamp', 30, 2.6, False), ('bush', 46, 0.9, False),
         ('sign', 51, 1.1, False), ('pine', 62, 2.3, False), ('logs', 65, 0.55, False), ('sled', 79, 0.55, True),
         ('lamp', 85, 2.6, False), ('gift', 90, 0.5, True)],
    19: [('sign', 4, 1.0, False), ('boxes', 10, 1.6, False), ('broom', 20, 1.4, False), ('dolly', 33, 1.3, False),
         ('mattress', 40, 1.8, False), ('plant', 50, 1.1, False), ('trash_bag', 58, 0.8, False),
         ('covered_chair', 64, 1.3, False), ('cone', 74, 0.7, True), ('boxes', 86, 1.6, False), ('open_box', 92, 0.8, False)],
    20: [('boxes', 4, 1.6, False), ('cone', 14, 0.7, True), ('sign', 19, 1.0, False), ('broom', 33, 1.4, False),
         ('dolly', 40, 1.3, False), ('trash_bag', 50, 0.8, False), ('mattress', 57, 1.8, False),
         ('covered_chair', 73, 1.3, False), ('tape', 78, 0.3, True), ('plant', 87, 1.1, False), ('boxes', 97, 1.6, False)],
    21: [('plant', 4, 1.1, False), ('tape', 9, 0.3, True), ('dolly', 23, 1.3, False), ('sign', 40, 1.0, False),
         ('boxes', 56, 1.6, False), ('open_box', 62, 0.8, False), ('broom', 78, 1.4, False),
         ('covered_chair', 81, 1.3, False), ('mattress', 92, 1.8, False), ('cone', 98, 0.7, True), ('boxes', 103, 1.6, False)],
    22: [('antenna', 4, 2.2, False), ('dove', 13, 0.7, False), ('water_tank', 20, 2.8, False), ('santa', 33, 1.4, False),
         ('street_lamp', 47, 2.4, False), ('balcony', 54, 1.2, False), ('chimney', 61, 1.6, False),
         ('xmas_tree', 69, 1.8, False), ('sign', 81, 1.2, False), ('antenna', 90, 2.2, False), ('gift', 99, 0.6, True)],
    23: [('street_lamp', 4, 2.4, False), ('dove', 12, 0.7, False), ('balcony', 16, 1.2, False), ('antenna', 26, 2.2, False),
         ('water_tank', 39, 2.8, False), ('chimney', 46, 1.6, False), ('santa', 52, 1.4, False),
         ('xmas_tree', 65, 1.8, False), ('star', 74, 1.2, False), ('gift', 79, 0.6, True)],
    24: [('xmas_tree', 4, 1.8, False), ('gift', 8, 0.6, True), ('santa', 26, 1.4, False), ('street_lamp', 35, 2.4, False),
         ('chimney', 49, 1.6, False), ('antenna', 66, 2.2, False), ('balcony', 79, 1.2, False), ('water_tank', 84, 2.8, False),
         ('dove', 99, 0.7, False), ('star', 114, 1.2, False), ('xmas_tree', 118, 1.8, False), ('gift', 119, 0.6, True)],
}

KT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'app/src/main/java/com/adviento/calendario/domain/platformer/levels')
for day, lv in LEVELS.items():
    rows = lv.rows()
    decs = []
    for name, x, h, front in DECOR[day]:
        col = [rows[y][x] for y in range(len(rows))]
        top = None
        for y in range(len(rows) - 1, -1, -1):  # lo sólido que sube desde abajo (no aleros ni dinteles)
            if col[y] not in '#B':
                break
            top = y
        assert top is not None and top < len(rows) - 1, (day, name, x)
        f = ', front = true' if front else ''
        decs.append(f'        Decoration("{name}", x = {x}.5f, y = {top}f, height = {h}f{f}),')
    body = '\n'.join(f'        "{r}",' for r in rows)
    kt = f'''package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del {day}. {DOC[day]}
 */
object Level{day} {{
    private val rows = listOf(
{body}
    )

    private val decorations = listOf(
{chr(10).join(decs)}
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.{SCENE[day]})
}}
'''
    open(f'{KT}/Level{day}.kt', 'w', encoding='utf-8', newline='\n').write(kt)
print('kotlin ok')
