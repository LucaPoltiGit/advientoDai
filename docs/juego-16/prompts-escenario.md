# Juego del 16 — Prompts del escenario

Prompts para todo lo que forma los niveles: fondos, bloques, decoraciones, objetos, la meta, el enemigo y los efectos. **Cada prompt se puede pegar solo**: ya trae el estilo, el fondo, el formato y la escala.

**Antes de empezar:**
- Si tu generador acepta imágenes de referencia, adjuntá también una hoja de Dai: ayuda a que todo salga en el mismo estilo que los personajes.
- Cuando salga una imagen que te guste (por ejemplo, los bloques del patio), usala de referencia para lo que sigue del mismo escenario.
- **Escala del juego:** el bloque es la unidad. Un personaje adulto mide 2 bloques de alto, un gato 1 bloque. Por eso los prompts hablan de "1 bloque" o "2 bloques".
- **Dónde dejarlas:** `cosas son terminar/juego del 16/escenario/`, con el nombre que figura en cada prompt (por ejemplo, `A_bloques.png`). Las recorto y las paso a la app yo.

## Índice

| # | Imagen | Archivo | Prioridad |
|---|---|---|---|
| 1 | Patio nevado: fondo lejano | `A_fondo_lejano.png` | 1 |
| 2 | Patio nevado: fondo medio | `A_fondo_medio.png` | 3 |
| 3 | Patio nevado: bloques | `A_bloques.png` | 1 |
| 4 | Patio nevado: decoraciones | `A_decoraciones.png` | 2 |
| 5 | Depósito: fondo lejano | `B_fondo_lejano.png` | 2 |
| 6 | Depósito: fondo medio | `B_fondo_medio.png` | 3 |
| 7 | Depósito: bloques | `B_bloques.png` | 2 |
| 8 | Depósito: decoraciones | `B_decoraciones.png` | 3 |
| 9 | Techos de noche: fondo lejano | `C_fondo_lejano.png` | 2 |
| 10 | Techos de noche: fondo medio | `C_fondo_medio.png` | 3 |
| 11 | Techos de noche: bloques | `C_bloques.png` | 2 |
| 12 | Techos de noche: decoraciones | `C_decoraciones.png` | 3 |
| 13 | Cajas para empujar | `cajas.png` | 1 |
| 14 | Caja frágil rompiéndose | `caja_fragil.png` | 1 |
| 15 | Botones de piso | `botones.png` | 1 |
| 16 | Puerta abriéndose | `puerta.png` | 1 |
| 17 | Meta: caja de muebles | `meta.png` | 1 |
| 18 | Punto de guardado | `guardado.png` | 2 |
| 19 | Corazones | `corazones.png` | 1 |
| 20 | Pelusa caminando | `pelusa_camina.png` | 1 |
| 21 | Pelusa aturdida | `pelusa_aturdida.png` | 1 |
| 22 | Pelusa desapareciendo | `pelusa_desaparece.png` | 2 |
| 23 | Efectos | `efectos.png` | 2 |
| 24 | Fondo del menú de niveles | `menu_niveles.png` | 3 |

Prioridad 1 es lo mínimo para el nivel 16. Con eso armo el juego y pruebo; lo demás se suma después.

**Por qué el patio va primero:** los niveles 16, 17 y 18 pasan ahí. El depósito (19 a 21) y los techos (22 a 24) se pueden hacer durante la semana.

**Lo que hago yo en código (no hace falta dibujarlo):** cables entre botones y puertas, botones de control en pantalla, carteles, números de nivel y la luz de color de cada puerta.

---

## Escenario A — Patio nevado (niveles 16, 17 y 18)

### 1. `A_fondo_lejano.png`
```
Fondo lejano para un juego de plataformas 2D visto de costado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. En el fondo los contornos van más finos y más claros que en primer plano.

Contenido: un barrio nevado de día visto de lejos. Cielo celeste claro con nubes redondas,
colinas suaves cubiertas de nieve, casitas lejanas con techos nevados y humo saliendo de las
chimeneas, pinos con nieve y algunas lucecitas navideñas en las casas.

Colores: celestes, blancos azulados, verdes pino apagados y algún rojo suave. Poco contraste y
colores lavados, porque va detrás de los personajes y no tiene que competir con ellos.

Formato: imagen horizontal 16:9, opaca (este sí lleva fondo, es el cielo). El borde izquierdo y
el derecho tienen que empalmar perfecto, porque la imagen se repite hacia los costados sin que se
note la unión. El tercio de abajo, más simple y más claro (ahí van los bloques del suelo).

Sin personajes, sin suelo en primer plano, sin texto, letras, números, marcas de agua ni firmas.
```

### 2. `A_fondo_medio.png`
```
Capa de fondo medio para un juego de plataformas 2D visto de costado, que va entre el cielo y
el suelo y se mueve un poco más rápido que el cielo para dar profundidad.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.

Contenido: una franja de siluetas a media distancia en la parte de abajo de la imagen: una cerca
de madera con nieve, arbustos redondos nevados, dos o tres pinos y un farol. La mitad de arriba
de la imagen, vacía.

Colores: verdes pino y marrones algo apagados, más saturados que el cielo y menos que el primer
plano.

Formato: imagen horizontal 16:9 con fondo transparente (PNG con canal alfa); solo se ven las
siluetas. Si no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras
ni degradé. El borde izquierdo y el derecho tienen que empalmar para repetirse hacia los costados.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 3. `A_bloques.png`
```
Hoja de bloques (tileset) para un juego de plataformas 2D visto de costado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple; formas apenas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva.

Formato: cuadrícula de 4 columnas × 3 filas, 12 celdas cuadradas exactamente iguales. Cada bloque
ocupa su celda entera, de borde a borde, sin margen, porque se van a pegar uno al lado del otro.
Fondo transparente (PNG con canal alfa) en las partes que no son bloque. Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF).

Contenido, en este orden (de izquierda a derecha, de arriba abajo):
Fila 1:
 1) suelo con superficie: tierra marrón con pasto verde y una capa gruesa de nieve arriba;
    se tiene que poder repetir hacia los costados sin que se note la unión;
 2) variación del 1 con una piedrita o una matita asomando, que empalme igual;
 3) borde izquierdo del suelo con nieve: la nieve redondeada cae por el costado izquierdo;
 4) borde derecho del suelo con nieve: lo mismo hacia la derecha.
Fila 2:
 5) relleno de tierra marrón con piedritas; tiene que empalmar con el 1 por arriba y consigo
    mismo hacia todos los lados;
 6) variación del 5 con una raíz o una piedra más grande, que empalme igual;
 7) costado izquierdo del relleno (el corte de tierra visto de lado);
 8) costado derecho del relleno.
Fila 3:
 9) punta izquierda de una plataforma flotante de tablones de madera con nieve arriba;
10) medio de esa plataforma, repetible hacia los costados;
11) punta derecha de esa plataforma;
12) bloque suelto de ladrillo rojo con nieve arriba, para hacer escalones o columnas.

Escala: cada celda es 1 bloque; un personaje adulto mide 2 bloques de alto. Colores: marrones
cálidos, verdes, blancos azulados y rojo ladrillo.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 4. `A_decoraciones.png`
```
Hoja de decoraciones para un juego de plataformas 2D visto de costado. Son adornos que van
apoyados en el suelo o colgados; no se pisan ni se tocan.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. Vista de costado, sin perspectiva.

Formato: hoja de sprites, cuadrícula de 4 columnas × 3 filas con 12 celdas iguales; cada objeto
centrado en su celda, entero, con un poco de margen, sin tocar a los demás. Los que van en el
piso, apoyados sobre la línea de abajo de su celda. Fondo transparente (PNG con canal alfa). Si
no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas
sobre el fondo.

Contenido (y tamaño según la escala del juego: un personaje adulto mide 2 bloques):
 1) muñeco de nieve con bufanda roja y nariz de zanahoria (1,5 bloques de alto);
 2) arbusto redondo con nieve (1 bloque);
 3) farol de calle negro con luz cálida (2,5 bloques);
 4) buzón rojo con nieve arriba (1 bloque);
 5) trineo de madera (1 bloque de largo);
 6) regalo chico con moño (media celda);
 7) tramo de cerca de madera con nieve (1 bloque de alto);
 8) pino chico con nieve (2 bloques);
 9) pila de leña (medio bloque);
10) huellas de pajarito en la nieve (finitas, para apoyar en el suelo);
11) guirnalda de luces colgando en curva (para poner entre dos faroles);
12) cartel de madera en blanco, sin nada escrito, con nieve arriba (1 bloque).

Colores: rojos, verdes pino, marrones cálidos y blancos azulados.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

---

## Escenario B — Depósito de mudanzas (niveles 19, 20 y 21)

### 5. `B_fondo_lejano.png`
```
Fondo lejano para un juego de plataformas 2D visto de costado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. En el fondo los contornos van más finos y más claros que en primer plano.

Contenido: el interior de un galpón grande de mudanzas, visto de lejos. Pared de chapa o ladrillo
gris con ventanales altos por donde entra luz cálida de la tarde, vigas de metal en el techo,
estanterías altas llenas de cajas de cartón y muebles tapados con sábanas al fondo.

Colores: grises cálidos, marrón cartón, amarillo suave de la luz y algún detalle amarillo de
seguridad. Poco contraste y colores lavados, porque va detrás de los personajes.

Formato: imagen horizontal 16:9, opaca (este sí lleva fondo). El borde izquierdo y el derecho
tienen que empalmar perfecto para repetirse hacia los costados. El tercio de abajo, más simple
(ahí van los bloques del suelo).

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 6. `B_fondo_medio.png`
```
Capa de fondo medio para un juego de plataformas 2D visto de costado, que va entre la pared del
fondo y el suelo y se mueve un poco más rápido que la pared para dar profundidad.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.

Contenido: una franja en la parte de abajo de la imagen con pilas de cajas de cartón de distintos
tamaños, una estantería de metal baja, un colchón apoyado contra la pared y un mueble tapado con
una sábana. La mitad de arriba, vacía salvo dos lámparas industriales colgando del techo.

Colores: marrón cartón, gris metal y blanco sábana, algo apagados.

Formato: imagen horizontal 16:9 con fondo transparente (PNG con canal alfa). Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras ni degradé. El borde izquierdo
y el derecho tienen que empalmar para repetirse hacia los costados.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 7. `B_bloques.png`
```
Hoja de bloques (tileset) para un juego de plataformas 2D visto de costado, ambientado dentro de
un depósito de mudanzas.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple; formas apenas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva.

Formato: cuadrícula de 4 columnas × 3 filas, 12 celdas cuadradas exactamente iguales. Cada bloque
ocupa su celda entera, de borde a borde, sin margen, porque se van a pegar uno al lado del otro.
Fondo transparente (PNG con canal alfa) en las partes que no son bloque. Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF).

Contenido, en este orden (de izquierda a derecha, de arriba abajo):
Fila 1:
 1) piso con superficie: piso de cemento gris alisado con una franja amarilla de seguridad
    arriba; se tiene que poder repetir hacia los costados sin que se note la unión;
 2) variación del 1 con una mancha de aceite o una fisura chiquita, que empalme igual;
 3) borde izquierdo del piso (canto de cemento redondeado);
 4) borde derecho del piso.
Fila 2:
 5) relleno de cemento gris con alguna marca, que empalme con el 1 por arriba y consigo mismo
    hacia todos los lados;
 6) variación del 5 con un tornillo o un parche, que empalme igual;
 7) costado izquierdo del relleno;
 8) costado derecho del relleno.
Fila 3:
 9) punta izquierda de una plataforma flotante de estantería metálica naranja con tablas de
    madera;
10) medio de esa plataforma, repetible hacia los costados;
11) punta derecha de esa plataforma;
12) pallet de madera apilado como bloque suelto, para hacer escalones o columnas.

Escala: cada celda es 1 bloque; un personaje adulto mide 2 bloques de alto. Colores: grises
cálidos, amarillo de seguridad, naranja estantería y madera clara.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 8. `B_decoraciones.png`
```
Hoja de decoraciones para un juego de plataformas 2D visto de costado, dentro de un depósito de
mudanzas. Son adornos que van apoyados en el piso o colgados; no se pisan ni se tocan.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. Vista de costado, sin perspectiva.

Formato: hoja de sprites, cuadrícula de 4 columnas × 3 filas con 12 celdas iguales; cada objeto
centrado en su celda, entero, con un poco de margen, sin tocar a los demás. Los que van en el
piso, apoyados sobre la línea de abajo de su celda. Fondo transparente (PNG con canal alfa). Si
no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas
sobre el fondo.

Contenido (y tamaño según la escala del juego: un personaje adulto mide 2 bloques):
 1) pila de tres cajas de cartón cerradas con cinta (1,5 bloques);
 2) rollo de cinta de embalar marrón (chiquito);
 3) carretilla de mano con una caja (1,5 bloques);
 4) colchón apoyado de costado (2 bloques);
 5) lámpara industrial colgando de un cable (para el techo);
 6) bolsa de consorcio negra cerrada (medio bloque);
 7) silla tapada con una sábana (1 bloque);
 8) cono naranja de seguridad (medio bloque);
 9) escoba y pala apoyadas (1,5 bloques);
10) caja abierta con papel de diario saliendo (1 bloque);
11) planta en maceta esperando la mudanza (1 bloque);
12) cartel de cartón en blanco colgado de un hilo, sin nada escrito.

Colores: marrón cartón, gris, naranja y negro suave.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

---

## Escenario C — Techos de noche (niveles 22, 23 y 24)

### 9. `C_fondo_lejano.png`
```
Fondo lejano para un juego de plataformas 2D visto de costado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. En el fondo los contornos van más finos y más claros que en primer plano.

Contenido: una ciudad de noche en Navidad vista desde los techos. Cielo azul profundo con
estrellas y una luna grande, siluetas de edificios y casas a lo lejos con ventanas encendidas de
luz cálida, guirnaldas de luces de colores en algunos balcones y unos fuegos artificiales suaves
a lo lejos.

Colores: azul noche, violeta, amarillo cálido de las ventanas y puntitos rojos, verdes y dorados
de las luces. Poco contraste en las siluetas para que los personajes resalten adelante.

Formato: imagen horizontal 16:9, opaca (este sí lleva fondo, es el cielo). El borde izquierdo y
el derecho tienen que empalmar perfecto para repetirse hacia los costados. El tercio de abajo,
más simple (ahí van los bloques).

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 10. `C_fondo_medio.png`
```
Capa de fondo medio para un juego de plataformas 2D visto de costado, que va entre el cielo y
los techos donde se juega y se mueve un poco más rápido que el cielo para dar profundidad.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.

Contenido: una franja en la parte de abajo de la imagen con techos de tejas a media distancia,
chimeneas con humito, antenas, un tanque de agua y guirnaldas de luces colgando entre los techos.
La mitad de arriba, vacía.

Colores: azul y violeta oscuros con luces cálidas amarillas, rojas y verdes.

Formato: imagen horizontal 16:9 con fondo transparente (PNG con canal alfa). Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras ni degradé. El borde izquierdo
y el derecho tienen que empalmar para repetirse hacia los costados.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 11. `C_bloques.png`
```
Hoja de bloques (tileset) para un juego de plataformas 2D visto de costado, ambientado sobre los
techos de una ciudad de noche en Navidad.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple; formas apenas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva. Iluminación de noche: colores en azules y violetas,
con un brillo cálido suave arriba de cada bloque como si les llegara luz de las ventanas.

Formato: cuadrícula de 4 columnas × 3 filas, 12 celdas cuadradas exactamente iguales. Cada bloque
ocupa su celda entera, de borde a borde, sin margen, porque se van a pegar uno al lado del otro.
Fondo transparente (PNG con canal alfa) en las partes que no son bloque. Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF).

Contenido, en este orden (de izquierda a derecha, de arriba abajo):
Fila 1:
 1) techo con superficie: tejas rojas oscuras con una capa finita de nieve arriba; se tiene que
    poder repetir hacia los costados sin que se note la unión;
 2) variación del 1 con una teja rota o un poco más de nieve, que empalme igual;
 3) borde izquierdo del techo (canaleta y nieve cayendo por el costado);
 4) borde derecho del techo.
Fila 2:
 5) relleno de pared de ladrillo de noche, que empalme con el 1 por arriba y consigo mismo hacia
    todos los lados;
 6) variación del 5 con una ventanita encendida chiquita, que empalme igual;
 7) costado izquierdo de la pared;
 8) costado derecho de la pared.
Fila 3:
 9) punta izquierda de una plataforma flotante: tablón de madera sobre dos ménsulas con una
    guirnalda de luces chiquita;
10) medio de esa plataforma, repetible hacia los costados;
11) punta derecha de esa plataforma;
12) bloque suelto de chimenea de ladrillo con nieve arriba, para hacer escalones o columnas.

Escala: cada celda es 1 bloque; un personaje adulto mide 2 bloques de alto.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

### 12. `C_decoraciones.png`
```
Hoja de decoraciones para un juego de plataformas 2D visto de costado, sobre los techos de una
ciudad de noche en Navidad. Son adornos que van apoyados o colgados; no se pisan ni se tocan.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. Vista de costado, sin perspectiva. Iluminación de noche, con brillos cálidos.

Formato: hoja de sprites, cuadrícula de 4 columnas × 3 filas con 12 celdas iguales; cada objeto
centrado en su celda, entero, con un poco de margen, sin tocar a los demás. Los que van apoyados,
sobre la línea de abajo de su celda. Fondo transparente (PNG con canal alfa). Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido (y tamaño según la escala del juego: un personaje adulto mide 2 bloques):
 1) chimenea chica con humo (1,5 bloques);
 2) antena de televisión (2 bloques);
 3) tanque de agua sobre patas (2 bloques);
 4) Papá Noel inflable de jardín, simpático y redondo (2 bloques);
 5) guirnalda de luces de colores colgando en curva;
 6) estrella grande de luces para poner arriba de un techo;
 7) tramo de baranda de balcón con luces (1 bloque de alto);
 8) maceta con un pino chico adornado (1 bloque);
 9) farol de techo con luz cálida (1,5 bloques);
10) paloma dormida, redondita (chiquita);
11) regalo grande con moño dorado (1 bloque);
12) cartel de madera en blanco, sin nada escrito, con una lucecita arriba.

Colores: azul noche, rojo, verde, dorado y amarillo cálido.

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```

---

## Objetos del juego (los mismos en los 3 escenarios)

### 13. `cajas.png` — cajas para empujar
```
Hoja de sprites de cajas para empujar en un juego de plataformas 2D visto de costado. El
personaje las empuja caminando contra ellas, sirven de escalón y de peso para apretar botones.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas apenas redondeadas en las esquinas. Nada de realismo, texturas
fotográficas, 3D ni pixel art. Vista totalmente de costado, sin perspectiva: se ve solo la cara
de adelante de cada caja.

Formato: hoja de sprites de 3 cuadros en una fila, celdas cuadradas iguales. Cada caja es un
cuadrado perfecto que ocupa casi toda su celda (con un margen mínimo parejo), apoyada en la línea
de abajo. Fondo transparente (PNG con canal alfa). Si no podés hacer transparencia, fondo blanco
liso y uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido, 3 variaciones de la misma caja (1 bloque, la mitad de alto que un personaje adulto),
que tienen que leerse como pesadas y sólidas:
 1) caja de madera con listones y refuerzos en cruz;
 2) la misma caja de madera con nieve arriba;
 3) caja de cartón de mudanza grande y reforzada, cerrada con cinta marrón, con una silueta de
    flecha hacia arriba dibujada (sin letras).

Colores: madera marrón cálida y cartón marrón claro.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 14. `caja_fragil.png` — caja frágil rompiéndose
```
Hoja de sprites de una caja frágil que se rompe de un golpe, para un juego de plataformas 2D
visto de costado. Tiene que verse claramente distinta de las cajas pesadas para empujar.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva.

Formato: hoja de sprites de 6 cuadros en una fila, celdas cuadradas iguales. La caja está en la
misma posición y al mismo tamaño en todos los cuadros, apoyada en la línea de abajo; los pedazos
que vuelan pueden salirse un poco hacia los costados pero sin salir de su celda. Fondo
transparente (PNG con canal alfa). Si no podés hacer transparencia, fondo blanco liso y uniforme
(#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido (1 bloque, la mitad de alto que un personaje adulto): una caja de cartón finito,
abollada, atada con cinta roja en cruz y con un dibujito de copa rota (el símbolo de frágil, sin
letras).
 1) la caja entera;
 2) la caja apretada hacia adentro por el golpe, con una línea de impacto;
 3) se raja con grietas;
 4) estalla en pedazos de cartón que vuelan hacia los costados y hacia arriba;
 5) los pedazos cayendo, más separados y más chicos;
 6) quedan solo unos papelitos en el piso.

Colores: cartón marrón claro y cinta roja.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 15. `botones.png` — botones de piso
```
Hoja de sprites de botones de piso para un juego de plataformas 2D visto de costado. El botón
está apretado mientras algo lo pisa (el personaje, una caja o un enemigo) y abre una puerta del
mismo color.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva.

Formato: hoja de sprites, cuadrícula de 2 columnas × 3 filas, celdas iguales. Columna izquierda:
botón levantado. Columna derecha: el mismo botón apretado. Cada fila es un color. El botón queda
apoyado en la línea de abajo de su celda, centrado y al mismo tamaño en todas. Fondo transparente
(PNG con canal alfa). Si no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF),
sin sombras proyectadas sobre el fondo.

Contenido: un botón redondo y chato sobre una base metálica gris, de 1 bloque de ancho y un
cuarto de bloque de alto (un personaje adulto mide 2 bloques).
 - Levantado: el botón sobresale de la base, color apagado.
 - Apretado: el botón hundido casi al ras de la base, color encendido y un brillo suave alrededor.
 Fila 1: rojo. Fila 2: azul. Fila 3: amarillo.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 16. `puerta.png` — puerta abriéndose
```
Hoja de sprites de una puerta tipo persiana que se abre y se cierra, para un juego de plataformas
2D visto de costado. Bloquea el paso hasta que se aprieta un botón.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas apenas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel
art. Vista totalmente de costado, sin perspectiva: se ve de frente, como una pared delgada.

Formato: hoja de sprites de 6 cuadros en una fila, celdas iguales, cada una 1 de ancho por 3 de
alto (la puerta mide 1 bloque de ancho y 3 bloques de alto; un personaje adulto mide 2 bloques).
El marco queda quieto en la misma posición en todos los cuadros; solo se mueve la persiana. Fondo
transparente (PNG con canal alfa), también el hueco que queda cuando la puerta está abierta. Si no
podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas.

Contenido: un marco de metal gris oscuro con una persiana de listones metálicos gris claro. Arriba
del marco, una lamparita redonda blanca apagada, de color neutro (yo la pinto del color del botón
en el juego).
 1) persiana cerrada del todo;
 2) sube un cuarto;
 3) sube la mitad;
 4) sube tres cuartos;
 5) casi abierta, se ve solo el borde de abajo de la persiana arriba;
 6) abierta del todo: queda solo el marco y el hueco transparente.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 17. `meta.png` — la meta: caja de muebles
```
Hoja de sprites de la meta de cada nivel de un juego de plataformas 2D visto de costado: una caja
grande de mudanza con los muebles que se ganan. El personaje llega, la toca y gana el nivel.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art. Vista totalmente de costado, sin perspectiva: se ve la cara de adelante de la caja.

Formato: hoja de sprites de 8 cuadros en 2 filas de 4, celdas cuadradas iguales. La caja queda en
la misma posición, al mismo tamaño y apoyada en la misma línea de abajo en todos los cuadros.
Fondo transparente (PNG con canal alfa). Si no podés hacer transparencia, fondo blanco liso y
uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido: una caja de cartón de mudanza grande, de 2 bloques de ancho y 2 de alto (tan alta como
un personaje adulto), cerrada con cinta marrón cruzada y un moño rojo grande arriba, con dibujitos
de siluetas de muebles en el costado (un sillón, una lámpara y una silla, sin letras), que se lea
como especial y deseable.
 Fila 1 (en loop mientras espera):
  1) la caja quieta;
  2) la caja se estira apenas hacia arriba y aparece un destello en una esquina;
  3) la caja vuelve a su forma y el destello se mueve al moño;
  4) la caja quieta con dos brillitos alrededor.
 Fila 2 (cuando el personaje la toca, no se repite):
  5) la caja salta un poquito y el moño se suelta;
  6) se abren las solapas de arriba;
  7) sale una luz cálida dorada desde adentro, con estrellitas;
  8) la caja abierta con la luz y las estrellitas más grandes.

Colores: cartón marrón claro, cinta marrón, moño rojo y luz dorada.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 18. `guardado.png` — punto de guardado
```
Hoja de sprites del punto de guardado de un juego de plataformas 2D visto de costado. Cuando el
personaje pasa al lado se prende, y si pierde vuelve a ese lugar.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.
Vista totalmente de costado, sin perspectiva.

Formato: hoja de sprites de 5 cuadros en una fila, celdas iguales de 1 de ancho por 2 de alto.
El farol queda en la misma posición, al mismo tamaño y apoyado en la misma línea de abajo en
todos los cuadros. Fondo transparente (PNG con canal alfa). Si no podés hacer transparencia,
fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido: un farolito de jardín con una velita adentro, sobre un poste corto con una guirnalda
verde enroscada, de 1,5 bloques de alto (un personaje adulto mide 2 bloques).
 1) apagado: vidrio oscuro, sin luz;
 2) prendido: llama cálida y brillo amarillo suave alrededor;
 3) igual que el 2 con la llama un poco más alta;
 4) igual que el 2 con la llama inclinada a la izquierda;
 5) igual que el 2 con la llama inclinada a la derecha.
 (Del 2 al 5 se repiten en loop para que titile.)

Colores: metal negro suave, verde guirnalda y luz amarilla cálida.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 19. `corazones.png` — vidas
```
Hoja de sprites de los corazones que muestran las vidas en un juego 2D; van arriba en la
pantalla, sobre el escenario.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro), un poco más grueso que en el resto para que
se lea chiquito; colores planos y suaves con una sombra simple y un brillo blanco. Nada de
realismo, 3D ni pixel art.

Formato: hoja de sprites de 5 cuadros en una fila, celdas cuadradas iguales, el corazón centrado
y al mismo tamaño en todos. Fondo transparente (PNG con canal alfa). Si no podés hacer
transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido: un corazón redondito y gordito.
 1) lleno: rojo con brillito blanco;
 2) vacío: solo el contorno, con el interior gris clarito;
 3) perdiendo la vida: el corazón rojo achicado y con una rajadura;
 4) partido en dos mitades que se separan;
 5) recuperado: rojo con destellos alrededor.

Sin texto, letras, números, marcas de agua ni firmas.
```

---

## Enemigo: la Pelusa

Personaje original: una bola de polvo gris con ojitos enojados. Hacé primero la hoja de caminar y usala de referencia para las otras dos, así sale siempre igual.

### 20. `pelusa_camina.png`
```
Hoja de sprites de un enemigo original para un juego de plataformas 2D visto de costado: la
Pelusa, una bola de polvo gris que camina de lado a lado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Más gracioso que malo: es enemigo pero simpático. Nada de
realismo, texturas fotográficas, 3D ni pixel art.

Personaje: una bola de polvo gris, esponjosa y despeinada, con pelitos y algún hilo y una pelusita
pegados; dos ojos grandes blancos con cejas enojadas, una boquita fruncida y dos patitas cortas
negras. Del tamaño de un gato (1 bloque de alto; un personaje adulto mide 2 bloques). De perfil,
mirando a la derecha.

Formato: hoja de sprites de 8 cuadros en 2 filas de 4, celdas cuadradas iguales. Mismo tamaño y
pies apoyados en la misma línea de abajo en todos los cuadros. Fondo transparente (PNG con canal
alfa). Si no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras
proyectadas sobre el fondo.

Animación: camina hacia la derecha a pasitos, rebotando apenas con cada paso; el cuerpo se aplasta
un poco cuando apoya y se estira cuando levanta la pata; los pelitos se mueven. El cuadro 8 tiene
que empalmar con el 1 para repetirse en loop.

Colores: grises cálidos, blanco de los ojos y negro de las patitas.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 21. `pelusa_aturdida.png`
```
Hoja de sprites de un enemigo original para un juego de plataformas 2D visto de costado: la
Pelusa, aturdida después de recibir un golpe.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Gracioso y simpático. Nada de realismo, texturas
fotográficas, 3D ni pixel art.

Personaje (igual que en la referencia adjunta, si la hay): una bola de polvo gris, esponjosa y
despeinada, con pelitos; dos ojos grandes, una boquita y dos patitas cortas negras. Del tamaño de
un gato (1 bloque; un personaje adulto mide 2 bloques). De perfil, mirando a la derecha.

Formato: hoja de sprites de 4 cuadros en una fila, celdas cuadradas iguales. Mismo tamaño y
apoyada en la misma línea de abajo en todos los cuadros; las estrellitas pueden ir arriba, dentro
de la celda. Fondo transparente (PNG con canal alfa). Si no podés hacer transparencia, fondo
blanco liso y uniforme (#FFFFFF), sin sombras proyectadas sobre el fondo.

Animación (en loop): está aplastada y sentada, con los ojos en espiral y la lengua afuera, y tres
estrellitas amarillas le dan vueltas sobre la cabeza; en cada cuadro las estrellitas avanzan un
cuarto de vuelta y el cuerpo se tambalea un poquito hacia un lado y hacia el otro.

Colores: grises cálidos, blanco de los ojos, negro de las patitas y amarillo de las estrellitas.

Sin texto, letras, números, marcas de agua ni firmas.
```

### 22. `pelusa_desaparece.png`
```
Hoja de sprites de un enemigo original para un juego de plataformas 2D visto de costado: la
Pelusa desapareciendo en una nube de polvo cuando la vencen.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas. Gracioso, nada violento. Nada de realismo, texturas
fotográficas, 3D ni pixel art.

Personaje (igual que en la referencia adjunta, si la hay): una bola de polvo gris, esponjosa y
despeinada, con pelitos; dos ojos grandes, una boquita y dos patitas cortas negras. Del tamaño de
un gato (1 bloque; un personaje adulto mide 2 bloques). De perfil, mirando a la derecha.

Formato: hoja de sprites de 6 cuadros en una fila, celdas cuadradas iguales, centrada y apoyada en
la misma línea de abajo; la nube puede ocupar toda la celda. Fondo transparente (PNG con canal
alfa). Si no podés hacer transparencia, fondo blanco liso y uniforme (#FFFFFF), sin sombras
proyectadas sobre el fondo.

Animación (no se repite):
 1) la Pelusa sorprendida, con los ojos muy abiertos y los pelitos parados;
 2) se infla como un globo;
 3) hace "puf": una nube de polvo redonda la tapa casi entera;
 4) la nube se abre en bolitas de polvo y ya no se ve la Pelusa;
 5) quedan unas bolitas de polvo chiquitas flotando y una pelusita cayendo;
 6) solo un par de motitas casi transparentes.

Colores: grises cálidos y blanco.

Sin texto, letras, números, marcas de agua ni firmas.
```

---

## Efectos

### 23. `efectos.png`
```
Hoja de sprites de efectos chiquitos para un juego de plataformas 2D visto de costado.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro) o sin contorno en las partes de luz; colores
planos y suaves; formas redondeadas. Nada de realismo, texturas fotográficas, 3D ni pixel art.

Formato: hoja de sprites de 4 filas × 4 columnas, celdas cuadradas iguales; cada fila es un efecto
y sus 4 cuadros van en orden, de izquierda a derecha, centrados en la misma posición. Fondo
transparente (PNG con canal alfa). Si no podés hacer transparencia, fondo blanco liso y uniforme
(#FFFFFF), sin sombras proyectadas sobre el fondo.

Contenido:
 Fila 1, polvito al caer de un salto: dos nubecitas grises chiquitas que salen de la línea de
   abajo hacia los costados, crecen, se separan y se desvanecen.
 Fila 2, golpe: una estrella de impacto blanca y amarilla que aparece chica, se agranda, se abre
   en rayitas y desaparece.
 Fila 3, polvito al empujar una caja: tres motitas de polvo que salen arrastrándose hacia atrás
   por el piso y se desvanecen.
 Fila 4, destello al prender algo: un brillo dorado de cuatro puntas que aparece, gira, se
   agranda y se apaga con puntitos.

Tamaño: cada efecto, de medio bloque (un personaje adulto mide 2 bloques).

Sin texto, letras, números, marcas de agua ni firmas.
```

---

## Menú

### 24. `menu_niveles.png` — fondo del menú de niveles (opcional)
```
Ilustración de fondo para el menú de niveles de un juego 2D, con un camino donde van los 9
niveles. Encima, el juego pone los números y los candados.

Estilo de arte: ilustración 2D cartoon dibujada a mano, como un libro infantil moderno; contorno
fino y parejo color marrón muy oscuro (casi negro); colores planos y suaves con una sola sombra
simple por zona; formas redondeadas y amables. Nada de realismo, texturas fotográficas, 3D ni
pixel art.

Contenido: un camino serpenteante que cruza la imagen de izquierda a derecha y pasa por tres
zonas: primero un patio nevado de día, después un galpón de mudanzas con cajas y al final techos
de una ciudad de noche con luces navideñas. A lo largo del camino, 9 lugares redondos vacíos
(como piedras planas o círculos de nieve), 3 en cada zona, bien separados, donde va cada nivel.
Al final del camino, una casita con la puerta abierta y luz cálida adentro.

Formato: imagen horizontal 16:9, opaca. Los 9 lugares, vacíos y lisos (sin números).

Sin personajes, sin texto, letras, números, marcas de agua ni firmas.
```
