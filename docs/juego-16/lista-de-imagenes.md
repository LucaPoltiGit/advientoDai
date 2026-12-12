# Juego del 16 — Lista de imágenes y prompts

Todo lo que hace falta dibujar para el plataformero y la casita, en orden de prioridad, con un prompt de ejemplo para cada tipo de imagen.

**Lo marcado como propuesta de Claude se puede cambiar.** Lo que más cambia el dibujo es la vista de la casa (sección 0): conviene confirmarla antes de generar los muebles.

---

## 0. Decisiones que afectan a todas las imágenes

| Tema | Propuesta | Por qué |
|---|---|---|
| Orientación | **Horizontal** (celular acostado), juego y casa | Un plataformero necesita ver hacia los costados; la casa entra como una fila de cuartos. |
| Vista del juego | De costado, como las hojas que ya están | Es lo que ya tenés dibujado. |
| Vista de la casa | **3/4 frontal**: se ve el piso un poco desde arriba y la pared del fondo; la pared de adelante no está (casa de muñecas). Los muebles se ven de frente, de espalda o de costado. | Es la más fácil de pedir y de acomodar, y permite girar la mesada para hacer esquina. La isométrica (en diagonal) queda más linda, pero la IA la mantiene peor y cada mueble necesita más vistas. |
| Casa | Fila de 5 cuartos unidos por puertas: **baño · dormitorio · living-comedor · cocina · estudio**. La cámara sigue a Dai. | Usa todos los muebles de la lista. Si "3 ambientes" es otra cosa, cambian solo los fondos de los cuartos. |
| Quién vive en la casa | Dai camina adonde se toca. **Pistacho y Almendra pasean solos** y usan sus cosas (platito, cama, estación) | Los muebles de gato quedan con animación de gato, no de Dai. |
| Fondo de las imágenes | Transparente si tu generador lo permite; si no, **blanco liso, sin degradé ni piso dibujado** | Recorto como hicimos con los easter eggs. Una sombrita suave abajo está bien. |
| Hojas de animación | **8 cuadros en 2 filas de 4**, igual que las que ya tenés: mismo tamaño de personaje en todos los cuadros, los pies a la misma altura, mirando a la derecha | Así las recorto con el mismo script para todas. |

---

## 1. Personajes (los 4: Dai, Luca, Pistacho, Almendra)

Ya están: **Mov** (caminar), **Jump** (saltar), **ATK** (golpe) y **Wait** (hacen algo si se quedan quietos un rato).

| Hoja | Prioridad | Qué tiene que mostrar |
|---|---|---|
| **Quieto** | 1 | Parado, respirando y pestañeando, en loop. |
| **Daño** | 1 | Lo golpean: retrocede, gesto de "¡ay!" y vuelve. 4 a 8 cuadros, no hace falta loop. |
| **Victoria** | 1 | Festejo al llegar a la meta: salto, puño arriba o vuelta. En los gatos: saltito y cola arriba. |
| **Empujar** | 2 | Empuja una caja que estaría a la derecha, fuera del dibujo. Si no está, uso la de caminar, pero queda menos claro. En los gatos: empujan con la cabeza o las patas. |

> Luca: su hoja Wait es vertical (864×1152) y las otras horizontales. Está bien así, pero si la rehacés, mejor horizontal como el resto.

**Prompt de ejemplo (Quieto):**
```
Usando como referencia exacta a este personaje [adjuntar imagen de Dai], hacé una hoja de sprites
de 8 cuadros en 2 filas de 4, fondo blanco liso. Mismo estilo de ilustración: cartoon con contorno
fino oscuro, colores suaves y sombreado simple. Animación "quieto": Dai está parada de perfil
mirando a la derecha, respira suavemente (sube y baja un poquito el pecho), en el cuadro 5
pestañea y el pelo se mueve apenas. Todos los cuadros del mismo tamaño, el personaje al mismo
tamaño y con los pies a la misma altura. Que el último cuadro empalme con el primero para que
se repita en loop. Sin texto, sin números, sin piso dibujado, solo una sombrita gris debajo
de los pies.
```
Para **Daño**, **Victoria** y **Empujar** cambiá solo la parte que describe la animación:
- Daño: *"recibe un golpe desde adelante: se echa para atrás, cierra los ojos con cara de ¡ay!, se agarra la panza y vuelve a la posición normal"*.
- Victoria: *"festeja: se agacha, salta con el puño en alto, cae contenta y saluda sonriendo"*.
- Empujar: *"empuja con las dos manos una caja pesada que está a su derecha, fuera del dibujo, inclinada hacia adelante y haciendo fuerza, caminando lento"*.

Para los gatos: *"gato de perfil mirando a la derecha"* + la animación adaptada.

---

## 2. Plataformero — escenarios

Propuesta: **3 escenarios, 3 niveles cada uno**, con una historia mínima: Dai recupera sus muebles de la mudanza.

| Escenario | Niveles | Idea |
|---|---|---|
| A. Patio nevado | 16, 17, 18 | Jardín con cerca, nieve y arbustos. De día. |
| B. Depósito de mudanzas | 19, 20, 21 | Galpón con estanterías, cajas y cintas. Encaja con empujar cajas. |
| C. Techos de noche | 22, 23, 24 | Techos y chimeneas con luces navideñas. El 24, más festivo. |

> Si querés dibujar menos: con **un solo escenario alcanza**. En ese caso yo elegiría el **depósito**: tiene las cajas y "recuperar los muebles" se entiende solo.

### 2.1 Por cada escenario

| Imagen | Prioridad | Detalle |
|---|---|---|
| **Fondo lejano** | 1 | Cielo y paisaje lejano, horizontal (16:9) y que se pueda **repetir hacia los costados** sin que se note la unión. Colores apagados para que no compita con el juego. |
| **Fondo medio** (opcional) | 3 | Siluetas más cercanas (árboles, estanterías, chimeneas) sobre fondo transparente. Se mueve más rápido que el lejano y da profundidad. |
| **Hoja de bloques** | 1 | Piezas cuadradas, todas del mismo tamaño (abajo). |
| **Decoraciones chiquitas** | 2 | 8 a 12 cosas sueltas que no se pisan (abajo). |

**Hoja de bloques** (cuadrados del mismo tamaño, separados entre sí):
1. Suelo con superficie (pasto con nieve / piso de cemento / teja): se repite hacia los costados.
2. Relleno de suelo (tierra / cemento / ladrillo de la casa): se repite en todas las direcciones.
3. Borde izquierdo del suelo.
4. Borde derecho del suelo.
5. Plataforma flotante, punta izquierda.
6. Plataforma flotante, medio (se repite).
7. Plataforma flotante, punta derecha.
8. Ladrillo o bloque suelto (pared o columna).

**Prompt de ejemplo (bloques del patio nevado):**
```
Hoja de piezas para un juego de plataformas 2D de costado, estilo cartoon con contorno fino oscuro,
colores suaves y sombreado simple (mismo estilo que esta referencia [adjuntar una hoja de Dai]).
8 cuadrados del mismo tamaño, en 2 filas de 4, separados por espacio blanco, fondo blanco liso:
1) bloque de suelo con pasto y una capa de nieve arriba, que se pueda repetir hacia los costados;
2) bloque de tierra marrón de relleno, que se pueda repetir en todas las direcciones;
3) borde izquierdo del bloque de suelo con nieve; 4) borde derecho del mismo bloque;
5) punta izquierda de una plataforma flotante de madera con nieve arriba; 6) medio de esa
plataforma, repetible; 7) punta derecha de esa plataforma; 8) bloque de ladrillo rojo con
un poco de nieve. Vista de costado, sin perspectiva, sin texto ni números.
```

**Prompt de ejemplo (fondo lejano):**
```
Fondo para un juego de plataformas 2D de costado, formato horizontal 16:9, estilo cartoon suave
con contorno fino, colores apagados y poco contraste para que los personajes resalten adelante.
Un barrio nevado de día: cielo celeste claro con nubes, casitas lejanas con techos nevados y
humo saliendo de las chimeneas, árboles pelados. Que el borde izquierdo y el derecho empalmen
para poder repetirlo hacia los costados. Sin personajes, sin texto, sin suelo en primer plano.
```

**Decoraciones chiquitas** (una hoja por escenario, fondo blanco, separadas):
- Patio: muñeco de nieve, arbusto con nieve, farol, buzón, trineo, regalo chico, cerca de madera, pino chico.
- Depósito: pila de cajas cerradas, rollo de cinta, carretilla, estantería, colchón apoyado, lámpara colgante, cartel "FRÁGIL", bolsa de consorcio.
- Techos: chimenea con humo, antena, guirnalda de luces, Papá Noel inflable, luna, tanque de agua, gato en el techo (silueta), estrellas.

### 2.2 Objetos del juego (sirven para los 3 escenarios)

| Objeto | Prioridad | Estados o cuadros |
|---|---|---|
| **Caja para empujar** | 1 | 1 imagen. De madera o de cartón de mudanza, que se lea como "pesada". |
| **Caja frágil** | 1 | Entera + **romperse** (4 a 6 cuadros: se agrieta, salta en pedazos). Distinta de la que se empuja: cartón con cinta roja y "FRÁGIL". |
| **Botón de piso** | 1 | Suelto (levantado) y apretado (hundido, con luz). |
| **Puerta o barrera** | 1 | Cerrada, abierta y, si podés, 4 cuadros abriéndose (sube como persiana o se corre). |
| **Meta** | 1 | Un paquete grande con moño: cerrado + 4 a 6 cuadros abriéndose con brillo. |
| **Punto de guardado** | 2 | Farolito apagado y prendido (o banderita baja y alta). |
| **Corazón** | 1 | Lleno y vacío (vidas, arriba en la pantalla). |
| Cables | — | **Los dibujo yo en código** (se prenden cuando el botón está apretado). |
| Botones de control | — | **Los hago yo** (flechas, saltar, golpear). |

**Prompt de ejemplo (objetos):**
```
Hoja de objetos para un juego de plataformas 2D de costado, estilo cartoon con contorno fino
oscuro, colores suaves (mismo estilo que esta referencia [adjuntar]). Fondo blanco liso, cada
objeto separado y sin texto aparte: una caja de madera pesada; una caja de cartón con cinta roja
y la palabra FRÁGIL; un botón de piso redondo, una versión levantada y otra hundida con luz
verde; una puerta metálica de persiana cerrada y la misma abierta; un corazón rojo lleno y uno
vacío (solo el contorno); un farolito apagado y el mismo prendido con luz cálida. Todos vistos
de costado, sin perspectiva.
```

### 2.3 Enemigo

Propuesta: **un enemigo** para todo el juego, original: **la Pelusa**, una bola de polvo gris con ojitos enojados y patitas. Encaja con la mudanza ("hay que limpiar antes de traer los muebles").

| Hoja | Prioridad | Cuadros |
|---|---|---|
| Caminar | 1 | 6 a 8 cuadros, loop, mirando a la derecha. |
| Aturdida | 1 | 4 cuadros: estrellitas o pajaritos dando vueltas, ojos en espiral. |
| Desaparecer | 2 | 4 a 6 cuadros: se deshace en una nube de polvo. |

**Prompt de ejemplo:**
```
Hoja de sprites de 8 cuadros en 2 filas de 4, fondo blanco liso, estilo cartoon con contorno fino
oscuro y colores suaves (mismo estilo que esta referencia [adjuntar]). Personaje enemigo original:
una bola de polvo gris y despeinada, con dos ojitos enojados y patitas cortas, del tamaño de un
gato. Animación caminando de perfil hacia la derecha, rebotando un poco con cada paso. Mismo
tamaño y misma altura de los pies en todos los cuadros, en loop. Sin texto ni números.
```

---

## 3. La casita

### 3.1 Cuartos vacíos (prioridad 1: se desbloquean el 16)

Un fondo por cuarto, **todos a la misma escala y con el piso a la misma altura**, vista 3/4 frontal: piso visto un poco desde arriba, pared del fondo, paredes de los costados en perspectiva y la pared de adelante sacada. Puertas en las paredes de los costados para pasar al cuarto siguiente.

1. Baño (azulejos).
2. Dormitorio.
3. Living-comedor (el más grande, el doble de ancho).
4. Cocina (azulejos o cerámicos).
5. Estudio.

**Prompt de ejemplo:**
```
Cuarto vacío para un juego 2D, visto como casa de muñecas: vista frontal en 3/4, piso de madera
visto un poco desde arriba, pared del fondo color crema con zócalo, paredes de los costados en
perspectiva y sin pared delantera. Una puerta abierta en la pared izquierda y otra en la derecha.
Ventana en la pared del fondo con luz de día. Totalmente vacío, sin muebles. Estilo cartoon con
contorno fino oscuro, colores cálidos y suaves, mismo estilo que esta referencia [adjuntar hoja
de Dai]. Formato horizontal, sin texto.
```

### 3.2 Muebles

Por cada mueble hacen falta **dos hojas**:

1. **Vistas** (para acomodarlo): de frente, de espalda, de costado izquierdo y de costado derecho, a la misma escala y en la misma vista 3/4 que los cuartos. Si es simétrico, alcanza con frente, espalda y un costado (el otro lo espejo).
2. **Acción** (para el cartelito que se abre al tocarlo): 8 cuadros en 2 filas de 4 con Dai (o un gato) usándolo. Va de frente o de perfil, como quede mejor: no tiene que coincidir con cómo está girado en la casa.

| Mueble | Cuarto | Acción del cartelito | Vistas |
|---|---|---|---|
| Cama | Dormitorio | Dai se acuesta, se tapa y duerme (zzz) | 4 |
| Placar | Dormitorio | Abre las puertas, saca un buzo y se lo prueba | 4 |
| Cama de gato | Dormitorio | **Pistacho** da vueltas y se enrosca a dormir | 3 |
| Heladera | Cocina | Abre la puerta (sale luz) y saca algo para comer | 4 |
| Cocina | Cocina | Revuelve una olla que larga vapor | 4 |
| Mesada | Cocina | Corta verduras o prepara un mate | **ver abajo** |
| Lavarropas | Cocina | Mete ropa, aprieta el botón y gira el tambor | 4 |
| Platitos de gato | Cocina | **Almendra** come y se relame | 3 |
| Mesa con sillas | Living-comedor | Dai sentada tomando algo calentito | 4 |
| Sillón | Living-comedor | Se tira, se estira y se acomoda con una manta | 4 |
| Tele | Living-comedor | Dai mirando de espaldas, pantalla con luces de colores | 4 |
| Silla huevito | Living-comedor | Se sienta y se hamaca leyendo | 3 |
| Biblioteca | Living-comedor | Saca un libro, lo hojea y lo devuelve | 4 |
| Estación de juegos de gato | Living-comedor | **Pistacho y Almendra** trepan y juegan | 3 |
| Escritorio con compu | Estudio | Teclea, se estira, toma de la taza | 4 |
| Escritorio de encuadernación | Estudio | **Ya existe: es la hoja `DaiWait`** | 4 |
| Lavamanos | Baño | Se lava la cara y se mira al espejo | 3 |
| Inodoro | Baño | Gracioso y pudoroso: puerta entornada con "ocupado" o Dai leyendo el diario sentada encima, vestida | 3 |
| Ducha | Baño | Cortina cerrada con vapor, se le ve la cabeza cantando, notas musicales | 3 |

**Mesada (hasta 5, con esquina):** 2 piezas, cada una con sus 4 vistas:
- **Recta:** un módulo de bajo mesada con puertitas.
- **Esquina:** el módulo en L que une dos rectas.

Así se pueden armar líneas y esquinas en cualquier dirección.

**Prompt de ejemplo (vistas de un mueble):**
```
Hoja de un mueble para un juego 2D de decorar casas, vista 3/4 frontal (visto un poco desde
arriba, como casa de muñecas), estilo cartoon con contorno fino oscuro y colores suaves, mismo
estilo que esta referencia [adjuntar cuarto vacío]. Fondo blanco liso. Una heladera blanca
retro de dos puertas, dibujada 4 veces, a la misma escala y alineada por la base: 1) de frente,
2) de espalda, 3) de costado mirando a la izquierda, 4) de costado mirando a la derecha. Sin
personas, sin texto, sin piso dibujado, solo una sombrita suave debajo.
```

**Prompt de ejemplo (acción del cartelito):**
```
Usando como referencia exacta a esta persona [adjuntar Dai] y este mueble [adjuntar heladera],
hacé una hoja de sprites de 8 cuadros en 2 filas de 4, fondo blanco liso, mismo estilo de
ilustración. Animación: Dai se acerca a la heladera, abre la puerta (sale una luz fría desde
adentro), mira adentro pensando, saca una porción de torta, cierra la puerta con la cadera y
sonríe. La heladera queda siempre en el mismo lugar y del mismo tamaño en los 8 cuadros. Sin
texto ni números.
```

### 3.3 Cosas chiquitas sin animación (prioridad 2)

Se acomodan igual que los muebles, pero tocarlas no abre nada (a lo sumo hacen un saltito). Una sola vista de frente; si es asimétrica, de frente y de costado.

Planta en maceta, planta colgante, lámpara de pie, velador, alfombra redonda, alfombra larga, cuadro, espejo de pie, almohadones, perchero, cesto de ropa, reloj de pared, guitarra o cello apoyado, arbolito de Navidad chico, pila de libros, guirnalda, cortinas, tapete del baño, toallero, maceta con cactus.

**Prompt de ejemplo:**
```
Hoja de objetos decorativos para un juego 2D de decorar casas, vista 3/4 frontal, estilo cartoon
con contorno fino oscuro y colores suaves, mismo estilo que esta referencia [adjuntar cuarto
vacío]. Fondo blanco liso, cada objeto separado: una planta en maceta de barro, una lámpara de
pie, una alfombra redonda tejida, un cuadro con un paisaje, un espejo de pie, dos almohadones,
un perchero con una bufanda y un arbolito de Navidad chiquito. Misma escala, que se lea cuál
es más grande. Sin texto.
```

---

## 4. Qué gana cada día

**Reemplazado (10/12/2026):** cada nivel tiene 3 monedas y cada moneda da un mueble con animación (27 en total). La lista, el orden por día y los prompts de las vistas están en `prompts-muebles.md`. Los niveles, en `niveles.md`.

---

## 5. Orden para generar las imágenes

1. **Antes de empezar:** confirmar la vista de la casa (sección 0).
2. **Para el 16 (lo mínimo para jugar):** Quieto, Daño y Victoria de los 4 · escenario A (fondo + bloques) · objetos del juego · Pelusa (caminar y aturdida) · los 5 cuartos vacíos · cama y cama de gato (vistas y acción).
3. Después, los muebles en el orden de la tabla del punto 4.
4. Al final, si sobra tiempo: escenarios B y C, decoraciones, fondo medio, Empujar, cosas chiquitas.

**Consejo para que salgan parecidas:** adjuntá siempre la misma referencia de estilo (una hoja de Dai) y, para los muebles, el cuarto vacío ya generado. Cuando salga una imagen que te guste, usala de referencia para las que siguen.
