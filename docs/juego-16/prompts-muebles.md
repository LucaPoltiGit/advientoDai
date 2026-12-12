# Juego del 16 — Prompts de los muebles

Hojas de **vistas** de los 27 muebles que se ganan con las monedas (3 por nivel). Las animaciones de cada mueble van después, en otro archivo.

## Cómo usarlos

- **Adjuntar siempre `Cama.jpg`** (`cosas son terminar/juego del 16/Decoracion de habitacion/`): es la referencia de estilo y de vista que ya salió bien. No hace falta adjuntar a Dai.
- Cada prompt se pega solo, entero.
- Guardar cada hoja con el nombre de la columna "Archivo", en la misma carpeta que `Cama.jpg`.
- Si una de las vistas de costado sale mal, sirve igual: se puede espejar la otra. Si salen mal el frente o la espalda, hay que generarla de nuevo.
- **El tamaño no importa en la hoja:** cada mueble llena su celda y el tamaño real en la casa lo pongo yo en el código (columna "Lugar").

## Lista

Orden de la persona a cargo: los 3 primeros los da el nivel 16, los 3 siguientes el 17, y así.

| # | Día | Mueble | Archivo | Ambiente | Lugar (propuesta) |
|---|---|---|---|---|---|
| 1 | 16 | Cama de 2 plazas | `Cama.jpg` ✅ | Dormitorio | 2×3 |
| 2 | 16 | Mesa de noche con velador | `MesaDeNoche.jpg` | Dormitorio | 1×1 |
| 3 | 16 | Cama de gato | `CamaGato.jpg` | Dormitorio | 1×1 |
| 4 | 17 | Heladera | `Heladera.jpg` | Cocina | 1×1 |
| 5 | 17 | Cocina con horno | `Horno.jpg` | Cocina | 1×1 |
| 6 | 17 | Mueble de los platitos de gato | `PlatosGato.jpg` | Cocina | 2×1 |
| 7 | 18 | Lavasecarropas | `Lavarropas.jpg` | Cocina | 1×1 |
| 8 | 18 | Inodoro | `Inodoro.jpg` | Baño | 1×1 |
| 9 | 18 | Lavamanos | `Lavamanos.jpg` | Baño | 1×1 |
| 10 | 19 | Ducha | `Ducha.jpg` | Baño | 2×2 |
| 11 | 19 | Mesa con 4 sillas | `Mesa.jpg` | Living | 3×2 |
| 12 | 19 | Sillón de 2 cuerpos | `Sillon2.jpg` | Living | 2×1 |
| 13 | 20 | Sillón rosa de 1 cuerpo | `Sillon1.jpg` | Living | 1×1 |
| 14 | 20 | Tele | `Tele.jpg` | Living (pared) | 2×1 |
| 15 | 20 | Biblioteca | `Biblioteca.jpg` | Living | 2×1 |
| 16 | 21 | Escritorio con compu | `Escritorio.jpg` | Estudio | 2×2 |
| 17 | 21 | Mesa de encuadernación | `Encuadernacion.jpg` | Estudio | 2×1 |
| 18 | 21 | Placar | `Placar.jpg` | Dormitorio | 2×1 |
| 19 | 22 | Espejo de pie | `Espejo.jpg` | Dormitorio | 1×1 |
| 20 | 22 | Mesa de maquillaje | `Maquillaje.jpg` | Dormitorio | 2×1 |
| 21 | 22 | Silla huevito con velador | `SillaHuevito.jpg` | Living | 2×2 |
| 22 | 23 | Estación de juegos de gato | `EstacionGatos.jpg` | Living | 1×1 |
| 23 | 23 | Árbol de paltas | `ArbolPaltas.jpg` | **Patio** | 2×2 |
| 24 | 23 | Pileta | `Pileta.jpg` | **Patio** | 3×2 |
| 25 | 24 | Reposera rosa | `Reposera.jpg` | **Patio** | 1×2 |
| 26 | 24 | Mesada con licuadora y minipimer | `Mesada.jpg` | Cocina | 1×1 |
| 27 | 24 | Arbolito de Navidad | **no se dibuja** | Living | 2×2 |

**Notas:**
- **27, arbolito:** es el mismo pino que ella decora en la pestaña Arbolito, con sus bolitas, guirnalda y luces. Lo dibuja la app, así que no hace falta imagen.
- **Patio:** el árbol de paltas, la pileta y la reposera necesitan un ambiente más, el patio. Lo sumo a la casa.
- **26, mesada:** esta es la pieza con la licuadora y la minipimer. Más adelante, si se quiere armar una mesada larga o en L, van dos piezas más sin artefactos (recta y esquina), entre las cosas sin animación.
- **Cosas sin animación (después):** reloj de pared, maceta chica, maceta alta, perchero, alfombra rosa, platos y vasos. Algunas se van a poder poner **encima de otros muebles** (pedido de la persona a cargo).

---

## Prompts

### 2. Mesa de noche con velador — `MesaDeNoche.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una mesa de noche bajita de madera clara, con un cajón blanco arriba con manijita, y
encima un velador simple blanco con pantalla blanca.

Dibujá el mismo mueble 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve el cajón blanco;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa, sin cajón;
3) abajo a la izquierda: DE COSTADO, con el cajón mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el cajón mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. El mueble llena bien su celda, con margen blanco alrededor y mucho espacio entre
celdas; ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila.
Fondo blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris
suave debajo.
```

### 3. Cama de gato — `CamaGato.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una cama de gato simple, ovalada y con borde alto acolchado. La base de abajo es negra, el
borde y el interior son de tela gris, y adentro tiene un almohadón gris oscuro. Vacía, sin gato.

Dibujá la misma cama de gato 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera
sobre una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, por el lado del borde más bajo, el de entrada, se ve el
   almohadón adentro;
2) arriba a la derecha: DE ESPALDA, por el lado del borde más alto;
3) abajo a la izquierda: DE COSTADO, con la entrada mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con la entrada mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
objeto girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin animales, sin personas, sin texto ni números; solo una
sombrita gris suave debajo.
```

### 4. Heladera — `Heladera.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una heladera moderna, alta, color plateado oscuro (acero grafito), con dos puertas: la de
arriba, más grande, es la heladera, y la de abajo es el freezer. Manijas largas verticales y un
panelcito de control discreto. Cerrada.

Dibujá la misma heladera 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven las dos puertas y las manijas;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa con la rejilla del motor;
3) abajo a la izquierda: DE COSTADO, con las puertas mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con las puertas mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 5. Cocina con horno — `Horno.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una cocina de pie gris oscuro con 4 hornallas negras arriba (se ven desde arriba, con sus
rejillas) y abajo un horno con puerta de vidrio oscuro, manija horizontal y una fila de perillas
al frente. Apagada.

Dibujá la misma cocina 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven la puerta del horno, las perillas y las 4 hornallas;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa y, arriba, las hornallas;
3) abajo a la izquierda: DE COSTADO, con la puerta del horno mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con la puerta del horno mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 6. Mueble de los platitos de gato — `PlatosGato.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un mueble bajito y alargado de madera clara para comida de gatos. Arriba tiene encastrados
dos platos de comida con alimento seco: uno naranja y uno negro, y al lado una fuente de agua para
gatos, blanca, con un chorrito de agua que cae. Sin gatos.

Dibujá el mismo mueble 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, a lo largo: de izquierda a derecha, plato naranja, plato
   negro y fuente;
2) arriba a la derecha: DE ESPALDA, a lo largo, desde atrás: el orden queda al revés (fuente,
   plato negro, plato naranja);
3) abajo a la izquierda: DE COSTADO, se ve el lado corto, con el frente mirando hacia la
   izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, se ve el otro lado corto, con el frente mirando hacia la
   derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin animales, sin personas, sin texto ni números; solo una
sombrita gris suave debajo.
```

### 7. Lavasecarropas — `Lavarropas.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un lavarropas y un secarropas modernos apilados, de dos pisos, los dos blancos y de carga
frontal: abajo el lavarropas con su ventana redonda de vidrio y un panel con perilla y botones;
arriba el secarropas, igual de ancho, con otra ventana redonda. Puertas cerradas.

Dibujá el mismo mueble 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven las dos ventanas redondas y los paneles;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa con la manguera;
3) abajo a la izquierda: DE COSTADO, con las ventanas mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con las ventanas mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo. Que el blanco del aparato tenga un leve tono gris claro o crema para que no se confunda
con el fondo.
```

### 8. Inodoro — `Inodoro.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un inodoro blanco simple con su mochila (el tanque de agua atrás) y la tapa bajada.

Dibujá el mismo inodoro 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, con la tapa hacia la cámara y la mochila atrás;
2) arriba a la derecha: DE ESPALDA, se ve la mochila adelante y la tapa detrás;
3) abajo a la izquierda: DE COSTADO, con la tapa mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con la tapa mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
objeto girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo. Que la porcelana tenga sombras gris celeste y un contorno bien marcado para que no se
confunda con el fondo blanco.
```

### 9. Lavamanos — `Lavamanos.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un lavamanos de pie blanco y simple: una pileta de porcelana sobre una columna, con una
canilla plateada y un jaboncito rosa al costado. Sin espejo.

Dibujá el mismo lavamanos 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, con la canilla al fondo de la pileta;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás de la pileta y la columna;
3) abajo a la izquierda: DE COSTADO, con el frente mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el frente mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
objeto girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo. Que la porcelana tenga sombras gris celeste y un contorno bien marcado para que no se
confunda con el fondo blanco.
```

### 10. Ducha — `Ducha.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una ducha grande, tipo box cuadrado, con un plato de ducha blanco en el piso, dos paredes
de azulejos blancos y celestes atrás y a un costado, una flor de ducha grande tipo lluvia que sale
del techo en el centro, y al frente una puerta corrediza de vidrio con marco plateado. El vidrio
es celeste muy claro, con reflejos diagonales blancos, y a través se ve el interior. Apagada, sin
agua y sin personas.

Dibujá la misma ducha 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve la puerta de vidrio y, a través, la flor de ducha y
   los azulejos del fondo;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás de las paredes de azulejos;
3) abajo a la izquierda: DE COSTADO, con la puerta de vidrio mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con la puerta de vidrio mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared alrededor, sin personas, sin texto ni números; solo una sombrita
gris suave debajo.
```

### 11. Mesa con 4 sillas — `Mesa.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una mesa rectangular de madera clarita con un juego de 4 sillas de la misma madera, dos de
cada lado largo, metidas bajo la mesa. La mesa está vacía.

Dibujá el mismo juego de mesa y sillas 4 veces, en una grilla de 2 filas por 2 columnas, como si
estuviera sobre una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve el lado largo de la mesa, con dos sillas adelante
   (de espaldas a la cámara) y dos atrás (de frente);
2) arriba a la derecha: DE ESPALDA, igual que la anterior pero desde el otro lado largo;
3) abajo a la izquierda: DE COSTADO, se ve el lado corto de la mesa, con las sillas a los costados;
4) abajo a la derecha: DE COSTADO, desde el otro lado corto.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
juego girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin alfombra, sin personas, sin texto ni números; solo una
sombrita gris suave debajo.
```

### 12. Sillón de 2 cuerpos — `Sillon2.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un sillón moderno de dos cuerpos, tapizado en tela color claro (beige o gris perla), con
dos almohadones de asiento, dos de respaldo, apoyabrazos rectos y patitas finas de madera.

Dibujá el mismo sillón 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven el asiento y el respaldo;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás del respaldo;
3) abajo a la izquierda: DE COSTADO, con el asiento mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el asiento mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 13. Sillón rosa de 1 cuerpo — `Sillon1.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un sillón individual rosa, mullido y muy cómodo, de respaldo alto y redondeado, apoyabrazos
gorditos y un almohadón suelto en el asiento.

Dibujá el mismo sillón 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven el asiento y el respaldo;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás del respaldo;
3) abajo a la izquierda: DE COSTADO, con el asiento mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el asiento mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 14. Tele — `Tele.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una tele grande, moderna y muy finita, de marco negro delgado, para colgar amurada en la
pared (sin patas ni mueble). La pantalla está apagada: negra con un reflejo diagonal suave.

Dibujá la misma tele 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve la pantalla;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás gris oscura con el soporte de pared;
3) abajo a la izquierda: DE COSTADO, con la pantalla mirando hacia la izquierda del dibujo; se ve
   lo finita que es y un poquito de la pantalla en ángulo;
4) abajo a la derecha: DE COSTADO, con la pantalla mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
objeto girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 a la misma altura dentro de su fila. Fondo blanco
liso, sin piso, sin pared, sin personas, sin texto ni números, sin sombra en el piso.
```

### 15. Biblioteca — `Biblioteca.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una biblioteca alta de madera clarita, con varios estantes. En los estantes hay libros
encuadernados a mano (lomos de tela y papel con colores pastel, algunos cosidos a la vista), libros
de literatura de terror y misterio con tapas oscuras y elegantes (bordó, negro, verde petróleo),
y decoraciones: mariposas de papel, un florerito con flores secas, una plantita y alguna pila de
libros acostados. Lomos sin texto legible.

Dibujá la misma biblioteca 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera
sobre una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven los estantes con los libros y las decoraciones;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa de madera;
3) abajo a la izquierda: DE COSTADO, con los estantes mirando hacia la izquierda del dibujo; se ve
   el lateral y un poco de los libros;
4) abajo a la derecha: DE COSTADO, con los estantes mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 16. Escritorio con compu — `Escritorio.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un escritorio blanco o de madera clara con una compu: monitor de pantalla negra, teclado
rosa y mouse rosa. Encima, un organizador de escritorio de varios pisos lleno de marcadores de
muchos colores y lápices. Delante del escritorio, una silla ergonómica gris con ruedas, respaldo
de malla y apoyabrazos.

Dibujá el mismo escritorio con su silla 4 veces, en una grilla de 2 filas por 2 columnas, como si
estuviera sobre una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, como si el escritorio estuviera contra la pared del fondo: el
   monitor mira hacia la cámara y la silla está adelante, de espaldas a la cámara;
2) arriba a la derecha: DE ESPALDA, desde el otro lado: se ve la parte de atrás del monitor y la
   silla detrás del escritorio, de frente;
3) abajo a la izquierda: DE COSTADO, con el monitor mirando hacia la izquierda del dibujo y la
   silla del lado izquierdo;
4) abajo a la derecha: DE COSTADO, con el monitor mirando hacia la derecha del dibujo y la silla
   del lado derecho.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 17. Mesa de encuadernación — `Encuadernacion.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: una mesa de trabajo de madera clara para encuadernar libros a mano, con un taburete. Sobre
la mesa: una tabla de corte verde cuadriculada, pilas de hojas dobladas listas para coser, una
plegadera de hueso, un frasco de pegamento con pincel, una aguja con hilo, carreteles de hilo de
colores y un librito a medio coser. Abajo, un estante con cartulinas y papeles de colores.

Dibujá la misma mesa 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre una
base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, el lado donde se sienta la persona, con el taburete adelante;
2) arriba a la derecha: DE ESPALDA, desde el otro lado, con el taburete detrás;
3) abajo a la izquierda: DE COSTADO, con el lado del taburete mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el lado del taburete mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado y que los objetos de arriba quedan en el mismo lugar. Llena bien su celda, con margen
blanco alrededor y mucho espacio entre celdas; ninguna posición toca ni pisa a otra. Las 4 apoyadas
a la misma altura dentro de su fila. Fondo blanco liso, sin piso, sin pared, sin personas, sin
texto ni números; solo una sombrita gris suave debajo.
```

### 18. Placar — `Placar.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un placar alto, blanco, de dos cuerpos, con dos puertas corredizas lisas y manijas
verticales empotradas. Puertas cerradas.

Dibujá el mismo placar 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven las dos puertas corredizas;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa;
3) abajo a la izquierda: DE COSTADO, con las puertas mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con las puertas mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo. Que el blanco del placar tenga un leve tono crema y sombras gris claro para que no se
confunda con el fondo.
```

### 19. Espejo de pie — `Espejo.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un espejo grande y alto, rectangular, con un marco simple y finito de madera clara, apoyado
en el piso. El vidrio no refleja nada concreto: es celeste grisáceo claro con dos reflejos
diagonales blancos.

Dibujá el mismo espejo 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve el vidrio;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás de madera con su soporte;
3) abajo a la izquierda: DE COSTADO, con el vidrio mirando hacia la izquierda del dibujo; se ve el
   marco finito y un poquito del vidrio en ángulo;
4) abajo a la derecha: DE COSTADO, con el vidrio mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
objeto girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 20. Mesa de maquillaje — `Maquillaje.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un tocador de maquillaje blanco con cajoncitos y un banquito tapizado rosa. Arriba, un
espejo rectangular rodeado de lamparitas redondas encendidas, como los de camarín. Sobre la mesa,
mucho maquillaje: paletas de sombras de colores, labiales, frasquitos de perfume, un vaso con
brochas y pinceles, una caja de algodones.

Dibujá el mismo tocador 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven el espejo con luces y todo el maquillaje, con el
   banquito adelante;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás del espejo y del tocador, con el
   banquito detrás;
3) abajo a la izquierda: DE COSTADO, con el espejo mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el espejo mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 21. Silla huevito con velador — `SillaHuevito.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un rincón de lectura. Una silla huevito colgante de ratán tejido claro, con almohadón
blanco mullido, que cuelga de una estructura metálica negra con forma de arco y base redonda. Al
lado, pegada, una lámpara de pie alta y finita que se curva sobre la silla y la ilumina con luz
cálida. Silla y lámpara son un solo mueble y siempre van juntas, la lámpara a la derecha de la
silla mirada de frente.

Dibujá el mismo rincón 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve la abertura de la silla con el almohadón, y la lámpara
   a la derecha;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás tejida de la silla, y la lámpara a
   la izquierda;
3) abajo a la izquierda: DE COSTADO, con la abertura de la silla mirando hacia la izquierda del
   dibujo;
4) abajo a la derecha: DE COSTADO, con la abertura de la silla mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 22. Estación de juegos de gato — `EstacionGatos.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un rascador para gatos de 3 pisos: postes forrados de soga de sisal, plataformas tapizadas
de alfombra gris clara, una casita cerrada con agujero redondo en el piso del medio, una cama
redonda arriba de todo y una pelotita colgando de un hilo. Sin gatos.

Dibujá el mismo rascador 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve el agujero de la casita;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás de la casita, sin agujero;
3) abajo a la izquierda: DE COSTADO, con el agujero mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con el agujero mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin piso, sin pared, sin animales, sin personas, sin texto ni números; solo una
sombrita gris suave debajo.
```

### 23. Árbol de paltas — `ArbolPaltas.jpg`
Un árbol se ve igual desde todos lados: va **una sola vista**, más grande.
```
Imagen de un objeto para un juego 2D de decorar una casita con patio. Usá la imagen adjunta (una
cama dibujada 4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino
oscuro, colores suaves, sombreado simple, cámara un poco desde arriba.

Objeto: un árbol de paltas (palto) joven pero frondoso, de tronco marrón y copa redondeada de hojas
verde oscuro brillantes, con varias paltas verdes colgando entre las hojas. Al pie, un poco de
tierra en un círculo, sin pasto alrededor.

Dibujá el árbol UNA SOLA VEZ, centrado y grande, ocupando casi toda la imagen pero con margen
blanco alrededor. Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas
paralelas y sin punto de fuga, igual que la cama de referencia. Luz desde arriba a la izquierda.
Fondo blanco liso, sin piso, sin cielo, sin personas, sin texto ni números; solo una sombrita
gris suave debajo.
```

### 24. Pileta — `Pileta.jpg`
```
Hoja de un objeto para un juego 2D de decorar una casita con patio. Usá la imagen adjunta (una
cama dibujada 4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino
oscuro, colores suaves, sombreado simple, cámara un poco desde arriba.

Objeto: una pileta de patio armable, rectangular, de lona azul con caños de estructura blancos en
los bordes, llena de agua celeste transparente con brillitos y ondas suaves. Una escalerita
blanca apoyada en uno de los lados largos y un flotador de dona rosa flotando en el agua.

Dibujá la misma pileta 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ve el lado largo con la escalerita adelante;
2) arriba a la derecha: DE ESPALDA, se ve el otro lado largo, con la escalerita del lado de atrás;
3) abajo a la izquierda: DE COSTADO, se ve el lado corto, con la escalerita a la izquierda;
4) abajo a la derecha: DE COSTADO, se ve el otro lado corto, con la escalerita a la derecha.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia: se ve el agua desde arriba. Misma cámara, misma
escala, mismos colores y misma luz (desde arriba a la izquierda) en las 4 posiciones: tiene que
verse claramente que es la misma pileta girada. Llena bien su celda, con margen blanco alrededor y
mucho espacio entre celdas; ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura
dentro de su fila. Fondo blanco liso, sin pasto, sin piso, sin personas, sin texto ni números;
solo una sombrita gris suave debajo.
```

### 25. Reposera rosa — `Reposera.jpg`
```
Hoja de un objeto para un juego 2D de decorar una casita con patio. Usá la imagen adjunta (una
cama dibujada 4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino
oscuro, colores suaves, sombreado simple, cámara un poco desde arriba.

Objeto: una reposera rosa de patio, larga, para estar acostada al sol, con el respaldo levantado,
estructura blanca y una almohadita en la cabecera.

Dibujá la misma reposera 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y la giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, vista desde los pies, con el respaldo levantado al fondo;
2) arriba a la derecha: DE ESPALDA, vista desde atrás del respaldo;
3) abajo a la izquierda: DE COSTADO, con el respaldo hacia la izquierda del dibujo y los pies
   hacia la derecha; se ve el largo;
4) abajo a la derecha: DE COSTADO, con el respaldo hacia la derecha del dibujo y los pies hacia
   la izquierda.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es la misma
reposera girada. Llena bien su celda, con margen blanco alrededor y mucho espacio entre celdas;
ninguna posición toca ni pisa a otra. Las 4 apoyadas a la misma altura dentro de su fila. Fondo
blanco liso, sin pasto, sin piso, sin personas, sin texto ni números; solo una sombrita gris suave
debajo.
```

### 26. Mesada con licuadora y minipimer — `Mesada.jpg`
```
Hoja de un mueble para un juego 2D de decorar una casita. Usá la imagen adjunta (una cama dibujada
4 veces) como referencia exacta del estilo de dibujo y de la vista: contorno fino oscuro, colores
suaves, sombreado simple, cámara un poco desde arriba.

Mueble: un módulo de mesada de cocina de un cuerpo: abajo un bajo mesada blanco con dos puertitas
y manijas, arriba una mesada de granito gris claro. De la mesada sale un enchufe de torre (una
columnita de enchufes que emerge de la superficie). Enchufadas a ella, con sus cables a la vista:
una licuadora con jarra transparente y una minipimer parada en su base.

Dibujá el mismo módulo 4 veces, en una grilla de 2 filas por 2 columnas, como si estuviera sobre
una base giratoria y lo giraras de a 90°:
1) arriba a la izquierda: DE FRENTE, se ven las puertitas; arriba, la licuadora a la izquierda,
   el enchufe en el medio y la minipimer a la derecha;
2) arriba a la derecha: DE ESPALDA, se ve la parte de atrás lisa; arriba los mismos objetos, con
   el orden al revés;
3) abajo a la izquierda: DE COSTADO, con las puertitas mirando hacia la izquierda del dibujo;
4) abajo a la derecha: DE COSTADO, con las puertitas mirando hacia la derecha del dibujo.

Vista: cámara un poco desde arriba (unos 30°), como casa de muñecas, con líneas paralelas y sin
punto de fuga, igual que la cama de referencia. Misma cámara, misma escala, mismos colores y misma
luz (desde arriba a la izquierda) en las 4 posiciones: tiene que verse claramente que es el mismo
mueble girado y que los objetos de arriba quedan en el mismo lugar. Llena bien su celda, con margen
blanco alrededor y mucho espacio entre celdas; ninguna posición toca ni pisa a otra. Las 4 apoyadas
a la misma altura dentro de su fila. Fondo blanco liso, sin piso, sin pared, sin personas, sin
texto ni números; solo una sombrita gris suave debajo.
```
