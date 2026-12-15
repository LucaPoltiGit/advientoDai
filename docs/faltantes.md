# Faltantes

Lo que necesito de vos, todo en un solo lugar. Marcá con `[x]` lo que esté listo. En la próxima sesión lo leo y sigo desde ahí.

Actualizado: 15/12/2026 (segunda vuelta, con tus respuestas).

1. [Lo más urgente](#1-lo-más-urgente)
2. [Pendientes, en orden](#2-pendientes-en-orden)
3. [Sonidos y música](#3-sonidos-y-música)
4. [Muebles viejos](#4-muebles-viejos)
5. [Adornitos para la casa](#5-adornitos-para-la-casa)
6. [Últimos easter eggs](#6-últimos-easter-eggs)
7. [Hoja del lavamanos](#7-hoja-del-lavamanos)
8. [Lo que ya respondiste](#8-lo-que-ya-respondiste)

---

## 1. Lo más urgente

- [ ] **APK 1.4.0.** Avisame cuando esté todo probado y lo armo. Para que AlmePist esté desde el primer minuto del 16/12 tiene que estar instalado antes de las 00:00; si se instala después, el juego aparece en ese momento y no se pierde nada. Va encima de la versión actual, sin desinstalar.
- [ ] **Video del día 23** (`dia_23.mp4`): falta en el repo de videos. Se sube sin reinstalar la app.

## 2. Pendientes, en orden

- [ ] **1. Sonidos** del juego y de las animaciones de la casa (sección 3).
- [ ] **2. Muebles viejos**, para que la casa no empiece vacía (sección 4).
- [ ] **3. Adornitos** para la casa, sin interacción (sección 5).
- [ ] **4. Últimos easter eggs** (sección 6). Van al final.
- [ ] **5. Hoja del lavamanos** (sección 7): es el único mueble con uso que no tiene animación.
- [ ] **6. Frases al azar de Dai** en la casa. Si no llegamos, no importa.
  - Frases:

---

## 3. Sonidos y música

Van en `app/src/main/assets/audios/juego16/`, con el nombre exacto y en minúsculas. Sirven `.mp3`, `.ogg` o `.wav`. La app los encuentra sola, pero hay que volver a armar el APK. Los marcados con ✱ ya tienen un reemplazo generado; los demás todavía no suenan.

- **Efectos:** cortos (menos de 1 segundo, salvo que diga otra cosa), sin silencio al principio y con volumen parejo.
- **Música:** en bucle, que el final empalme con el principio. La app la pone al 45 %.
- **Si vas a buscar pocos, empezá por estos:** `musica_menu`, `musica_patio`, `musica_casa`, `salto`, `miau` y `dormir`.

### Juego (niveles del 16 al 24)

| Listo | Archivo | Cuándo suena | Idea |
|---|---|---|---|
| [ ] | `salto.mp3` | Al despegar | "boing" suave o "hop" |
| [ ] | `caida.mp3` | Al apoyar después de un salto o una caída | golpecito sordo, polvo |
| [ ] | `golpe_aire.mp3` | Al golpear (aunque no pegue en nada) | "fiu" de un manotazo |
| [ ] | `golpe.mp3` ✱ | Cuando el golpe pega (caja frágil o Pelusa) | "pac" |
| [ ] | `caja_rota.mp3` ✱ | Se rompe una caja frágil | madera que cruje y se parte |
| [ ] | `empujar.mp3` | Empieza a empujar una caja | arrastre corto de madera en el piso |
| [ ] | `boton.mp3` ✱ | Se aprieta un botón del piso | clic grave |
| [ ] | `puerta_abre.mp3` | Una persiana empieza a abrirse | persiana que sube |
| [ ] | `puerta_cierra.mp3` | Una persiana empieza a cerrarse | persiana que baja |
| [ ] | `pelusa_aturdida.mp3` ✱ | La Pelusa queda aturdida | "boing" mareado |
| [ ] | `pelusa_chau.mp3` | La Pelusa desaparece | "puf" |
| [ ] | `auch.mp3` ✱ | Pierde un corazón (la lastiman o se cae) | quejido corto o golpe |
| [ ] | `sin_corazones.mp3` | Se quedó sin corazones y vuelve al farol | "uh-oh" descendente |
| [ ] | `moneda.mp3` ✱ | Agarra una moneda | "cling" brillante |
| [ ] | `farol.mp3` ✱ | Prende un farol (punto de guardado) | campanita |
| [ ] | `nivel_ganado.mp3` ✱ | Llega a la meta | fanfarria corta (1-2 s) |

### Casa

| Listo | Archivo | Cuándo suena | Idea |
|---|---|---|---|
| [ ] | `mueble_poner.mp3` ✱ | Se pone o se suelta un mueble en su lugar | "tunc" de madera |
| [ ] | `mueble_girar.mp3` | Se gira un mueble | arrastre corto |
| [ ] | `mueble_guardar.mp3` ✱ | Se guarda un mueble en la caja | "pop" |
| [ ] | `elegir.mp3` ✱ | Se elige a Dai | "plin" |
| [ ] | `miau.mp3` | Se elige a un gato, o se abre la animación de la torre de los gatos | maullido corto (si hay varios, después se pueden sumar) |
| [ ] | `ronroneo.mp3` | Se abre la animación de la cama de gato | ronroneo de 1-2 s |
| [ ] | `no_llego.mp3` ✱ | No hay camino hasta donde se tocó | "bop" de error suave |
| [ ] | `usar.mp3` ✱ | Se abre la animación de un mueble sin sonido propio (biblioteca, espejo, compu, ropero…) | "pop" suave |
| [ ] | `heladera.mp3` | Dai abre la heladera | puerta de heladera |
| [ ] | `inodoro.mp3` | Dai usa el inodoro | descarga |
| [ ] | `ducha.mp3` | Dai se ducha | agua de ducha (1-2 s) |
| [ ] | `lavarropas.mp3` | Dai pone el lavarropas | lavarropas arrancando |
| [ ] | `agua.mp3` | Dai usa el lavamanos | canilla |
| [ ] | `tele.mp3` | Dai mira la tele | tele que se prende |
| [ ] | `dormir.mp3` | Dai se acuesta (cama, silla huevito, reposera) | bostezo o "zzz" |
| [ ] | `comer.mp3` | Dai en la mesa o la cocina; un gato en sus platos | "ñam" o cubiertos |
| [ ] | `pileta.mp3` | Dai en la pileta | chapuzón |
| [ ] | `mate.mp3` | Dai en la mesada | pava o sorbo de mate |

### Máquina de monedas

| Listo | Archivo | Cuándo suena | Idea |
|---|---|---|---|
| [ ] | `maquina_moneda.mp3` ✱ | Entra la moneda | moneda en la ranura |
| [ ] | `maquina_clavito.mp3` ✱ | La bolita pega en un clavito (suena seguido) | "tic" metálico muy corto |
| [ ] | `maquina_premio.mp3` ✱ | La bolita cae en un casillero | campana |
| [ ] | `mueble_nuevo.mp3` ✱ | Se muestra el mueble ganado | fanfarria |

### Menú

| Listo | Archivo | Cuándo suena | Idea |
|---|---|---|---|
| [ ] | `menu_tocar.mp3` ✱ | Se toca un nivel o un botón del menú | clic suave |
| [ ] | `nivel_nuevo.mp3` ✱ | Aparece un nivel nuevo desbloqueado | campanitas |

### Música (en bucle)

| Listo | Archivo | Dónde |
|---|---|---|
| [ ] | `musica_menu.mp3` | Menú del juego y elección de personaje |
| [ ] | `musica_patio.mp3` | Niveles 16 a 18 |
| [ ] | `musica_deposito.mp3` | Niveles 19 a 21 |
| [ ] | `musica_techos.mp3` | Niveles 22 a 24 |
| [ ] | `musica_casa.mp3` | Casa |
| [ ] | `musica_maquina.mp3` | Máquina de monedas |

---

## 4. Muebles viejos

La idea: la casa arranca con unos muebles viejos puestos, y con las monedas se van ganando los nuevos. Guardar las hojas en `cosas son terminar/juego del 16/Muebles viejos/` con el nombre de la tabla. Propongo estos 8 (sacá o sumá los que quieras):

| Listo | Archivo | Mueble | Ambiente |
|---|---|---|---|
| [ ] | `Colchon viejo.jpg` | colchón en el piso con una manta remendada | Dormitorio |
| [ ] | `Cajon mesita.jpg` | cajón de fruta dado vuelta con una vela, como mesita | Dormitorio |
| [ ] | `Anafe viejo.jpg` | anafe de dos hornallas sobre un mueblecito despintado | Living y cocina |
| [ ] | `Heladera vieja.jpg` | heladera chiquita de los años 60, celeste y con óxido | Living y cocina |
| [ ] | `Sillon viejo.jpg` | sillón gastado con un resorte salido y un parche | Living y cocina |
| [ ] | `Mesa vieja.jpg` | mesa plegable de madera con una pata calzada con un papel | Estudio |
| [ ] | `Inodoro viejo.jpg` | inodoro antiguo con la mochila alta y la cadena | Baño |
| [ ] | `Silla de patio vieja.jpg` | silla plegable de tiras de plástico, gastada | Patio |

Prompt (cambiar lo que está entre corchetes; adjuntar una hoja de `Decoracion de habitacion/`, por ejemplo `Cama.jpg`, para copiar el estilo):

```text
Usando la imagen adjunta como referencia exacta de estilo, encuadre y tamaño, hacé una hoja de
1024 x 1024 con 4 vistas del mismo mueble en 2 filas de 2, sobre fondo blanco liso: 1) de frente,
2) de espaldas, 3) de costado mirando a la izquierda, 4) de costado mirando a la derecha. Mueble:
[colchón en el piso con una manta remendada]. Es un mueble viejo y usado, pero simpático y prolijo, no
sucio ni triste. Estilo cartoon con contorno fino oscuro, colores suaves y apagados, sombreado simple,
visto apenas desde arriba. Las 4 vistas a la misma escala, con las mismas medidas y los mismos colores,
bien separadas entre sí y sin tocar los bordes. Sin personas, sin texto, sin números, sin piso y sin
sombra en el piso.
```

Dos cosas para decidir:

- Cuando se gana el mueble nuevo, ¿el viejo queda en la caja (propuesta) o desaparece?
  - **Respuesta:**
- ¿Los viejos se pueden usar (con animación) o son solo decoración (propuesta)?
  - **Respuesta:**

## 5. Adornitos para la casa

Cosas chicas sin interacción: se ponen, se mueven y se guardan. Una sola vista cada una. Guardar en `cosas son terminar/juego del 16/Adornos/`.

- [ ] `Adornos piso.jpg`: planta en maceta, lámpara de pie, canasto con mantas, pila de libros, puf, alfombra redonda, caja de regalo, rascador chiquito, pelotita de los gatos.
- [ ] `Adornos pared.jpg`: cuadro de los gatos, reloj, guirnalda de luces, espejito redondo, estante con plantas, banderines, ventana con cortinas, corona navideña, póster.

```text
Usando la imagen adjunta como referencia exacta de estilo, hacé una hoja de 1024 x 1024 con 9 objetos
chicos de decoración en 3 filas de 3, sobre fondo blanco liso, vistos de frente: [planta en maceta;
lámpara de pie; canasto con mantas; pila de libros; puf; alfombra redonda; caja de regalo; rascador
chiquito; pelotita de los gatos]. Estilo cartoon con contorno fino oscuro, colores suaves y sombreado
simple. Cada objeto entero, centrado en su cuadro, bien separado de los demás y sin tocar los bordes.
Sin personas, sin texto, sin números, sin piso, sin sombra en el piso y sin líneas de cuadrícula.
```

¿Cómo se consiguen?

- Propuesta: están todos disponibles desde el principio, porque las 27 monedas ya alcanzan justo para los 27 muebles.
  - **Respuesta:**

## 6. Últimos easter eggs

Pueden sumarse 1 o 2 más. De cada uno me falta: qué se ve, qué pasa al tocarlo, el audio (`cosas son terminar/audios/`) y las imágenes (`cosas son terminar/imagenes/`).

| Listo | Nombre | Qué se ve y qué pasa al tocarlo | Audio |
|---|---|---|---|
| [ ] | Juan Carlos | | |
| [ ] | 123 pato | | |
| [ ] | Supermancito | | |
| [ ] | La calabaza | | |
| [ ] | Nonono el coco no | | |
| [ ] | SALchicha | | |
| [ ] | Y se marchó | | |
| [ ] | ¿Sabés cómo salir de aquí? | | |
| [ ] | En mis tiempos | | |
| [ ] | Hola poroto | | |
| [ ] | Cuando alguien me amaba | | |
| [ ] | Perry | | |

## 7. Hoja del lavamanos

Va en `cosas son terminar/juego del 16/Animacion habitacion/Lavamanos.jpg`.

Adjuntar: la hoja de Dai (`DaiQuieto.jpg`) y `Decoracion de habitacion/Lavamanos.jpg`.

```text
Usando como referencia exacta el personaje y el mueble de las imágenes adjuntas, hacé una hoja de
sprites cuadrada de 1024 x 1024 con 16 cuadros en 4 filas de 4, todos del mismo tamaño, sobre fondo
blanco liso. Estilo cartoon con contorno fino oscuro, colores suaves y sombreado simple, igual que las
referencias. Personaje: Dai (una chica de pelo negro muy enrulado y largo, anteojos redondos, buzo lila, jean azul y zapatillas beige). Mueble: lavamanos.
Animación, de izquierda a derecha y de arriba hacia abajo: Cuadros 1 a 4: llega y abre la canilla. 5 a 12: se lava las manos con jabón y salen burbujas. 13 a 16: se seca con una toalla y sonríe.
El mueble queda siempre en el mismo lugar, del mismo tamaño y con la misma forma en los 16 cuadros;
solo se mueve la persona y lo que toca. El cuadro 16 tiene que empalmar con el 1, porque se repite entera. Cada dibujo entero dentro de su cuadro, sin tocar los bordes. Sin texto, sin números, sin
líneas de cuadrícula y sin piso dibujado, solo una sombra suave abajo.
```

## 8. Lo que ya respondiste

| | Tema | Decisión | Estado |
|---|---|---|---|
| 1 | Animaciones de los muebles | Hojas listas | Hecho: 25 muebles (falta el lavamanos) |
| 2 | Tocar un mueble | Con Dai o un gato elegido, lo usa; sin nadie elegido, se abren las opciones | Hecho |
| 3 | Habitantes | Siguen caminando. Frases de Dai, al final | Frases pendientes |
| 4 | Tamaño de los ambientes | Más grandes y a elección, entre un mínimo y un máximo | Hecho: pestaña "Ambiente" |
| 5 | Vidrios de la ducha | Transparentes | Hecho; decime si te gusta |
| 6 | Arbolito como mueble | Sí, como está decorado en su pestaña | Hecho |
| 7 | Silla huevito | Saltear los 3 primeros cuadros | Hecho; decime si conviene rehacerla |
| 8 | Nombre del juego | AlmePist | Hecho |
| 9 | Niveles | Se habilitan a las 00:00 | Ya era así |
| 10 | Monedas | Cuentan al llegar a la meta | Ya era así |
| 11 | Máquina | Cada moneda es un mueble; al final se repiten para que no haya casilleros vacíos | Ya era así |
| 12 | Colores | Siguen el modo del celular | Ya era así |
| 13 | Paquete del 12 | "Animales del santu" | Queda |
