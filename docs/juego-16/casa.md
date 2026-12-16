# AlmePist (juego del 16) — La casa para decorar

Versión de prueba del 12/12/2026. Se abre desde el Tester → "Decorar la casa" (solo en la de prueba), en horizontal.

## Cómo es
- **Cinco ambientes:** Dormitorio (14×4 celdas), Living y cocina (18×4), Estudio (14×4), Baño (11×4) y Patio (18×4). Se cambia de uno a otro con las pestañas de arriba.
- **Tamaño a elección (15/12):** en la pestaña "Ambiente" del panel, ancho de 8 a 22 y fondo de 3 a 6 celdas (`RoomSize`), por ambiente. Se guarda en `HouseState.sizes`; sin cambios, vale el de arranque (`RoomId.defaultSize`). Si al achicar un mueble quedara afuera, no se achica y avisa (`HouseRules.resize`). Agrandar el tamaño de arranque no rompe lo guardado; achicarlo sí.
- **Más anchos que la pantalla (13/12):** la celda sale del alto (igual en todos los ambientes, así no se achica) y el ambiente se corre de costado arrastrando el piso o la pared. Un mueble arrastrado contra un borde también lo corre. Abajo, una barrita muestra qué parte se ve. Un mueble nuevo de la caja va lo más cerca posible de la columna del medio de lo que se ve (`HouseRules.placeAnywhere(nearColumn)`).
- **Panel que se oculta:** "Ocultar" achica el panel de la derecha y deja más lugar para el ambiente; "Muebles y ambiente" lo vuelve a abrir.
- **Vista:** casita de muñecas cortada. Arriba, la pared del fondo (distinta en cada ambiente; en el patio, cielo y cerca); abajo, el piso en cuadrícula, visto apenas desde arriba: cada fila se dibuja más baja que ancha.
- **Muebles:** cada uno ocupa un rectángulo de celdas (tabla abajo). Se apoya sobre el borde de adelante de sus celdas y lo de adelante tapa a lo de atrás. La sombra la dibuja la app (la de las hojas se saca al recortar).
- **Caja de muebles** (panel de la derecha): tocar un mueble lo pone en el primer lugar libre del ambiente que se ve (de atrás hacia adelante). Si no entra, avisa.
- **Mover:** arrastrar el mueble; el lugar se pinta de verde si entra y de rojo si no. Al soltar en rojo vuelve a donde estaba.
- **Elegido** (tocarlo): aparece arriba "Girar", "Guardar" (vuelve a la caja) y "Listo". Girar va de a un cuarto de vuelta: frente, costado, espalda, el otro costado. De costado ocupa las celdas al revés; si contra una pared no entra, se corre lo justo.
- **Tres capas** (`FurnitureLayer`), cada una choca solo consigo misma: piso, pared y alfombras. Las alfombras van abajo de todo y se camina por encima; para arrastrar una, primero hay que tocarla.
- **Pared:** 6 filas de alto (`HouseRules.WALL_ROWS`), `y` contada desde el piso. Tele, cuadros, ventana, estantes… se cuelgan a cualquier altura y pueden quedar arriba de un mueble; la lámpara de techo, siempre arriba.
- **Apoyar cosas:** lo chico (`FurnitureKind.small`) se arrastra sobre una mesa, mesada, estante o estantería y queda en el lugar libre más cercano (`PlacedFurniture.on` y `spot`; cuántos lugares, `spots`; dónde caen, `spotAt` en `FurnitureLook.kt`). Se mueve con su mueble y, si ese se guarda, vuelve a la caja. No cambia la animación de uso.
- **Guardar todo:** en el panel "Muebles"; vacía solo el ambiente que se ve, con confirmación.
- **Cantidades:** la caja muestra "x5" si hay varios iguales (`copies`).
- **Piso:** pestaña "Ambiente" del panel, uno por ambiente. Siete pisos: madera clara, madera oscura, cerámica blanca, ajedrez, alfombra rosa, piedra y pasto.
- Todo se guarda solo, en `house.json` (`tester_house.json` en el Tester). La caja muestra lo que se tiene (`GameRules.ownedFurniture`); desde "Decorar la casa" del Tester, todo.
- **La casa empieza con los 10 muebles viejos puestos** (`HouseRules.starter`, una sola vez: `HouseState.furnished`). Sin animación; al guardarlos quedan en la caja, al final.

## Adornos (15/12)
- Se ganan al terminar un nivel por primera vez: 41 premios en 9 niveles, parejos y al azar; en cualquier orden, con el último no queda ninguno (`GameRules.decorFor`, con test). Quedan anotados en `LevelRecord.decor` y se ven en el cartel de fin de nivel. Un nivel ganado antes de esta versión los da al volver a ganarlo.
- 27 adornos, 5 estantes, 6 mesadas lisas, 2 de esquina y la alfombra grande, que es un solo premio de 16 partes (4 esquinas, 8 bordes y 4 centros: de 3×3 a 4×4).
- Mesadas lisas y alfombra llenan justo sus celdas (`fillsCells`), así empalman. La **mesada de esquina** se armó a partir de la lisa: la hoja dibujada está en diagonal y no encajaba.
- Imágenes: `py -3.12 scripts/preparar_adornos.py` (los viejos salen de `preparar_casa.py`).

## Usar un mueble (15/12)
- **Con un habitante elegido, tocar un mueble lo manda a usarlo:** camina hasta ahí y, si es de los suyos, se abre una ventanita con la pared y el piso del ambiente y solo ese mueble. **Sin nadie elegido, tocar un mueble abre las opciones** (Girar, Guardar, Listo). Decisión de la persona a cargo.
- La animación tiene una **entrada** que se ve una vez y un **bucle** que se repite: en la cama queda durmiendo; en la ducha, bañándose. Se cierra con la cruz, tocando afuera o con "atrás", y la casa sigue igual. Con animaciones reducidas queda quieta en el primer cuadro del bucle.
- Sin globitos, carteles ni la animación de "esperar".
- **Hojas:** `cosas son terminar/juego del 16/Animacion habitacion/`. Se preparan con `py -3.12 scripts/preparar_animaciones_casa.py "cosas son terminar/juego del 16/Animacion habitacion" app/src/main/assets/house` (~1,5 min; con claves al final, solo esas): recorta el fondo, apoya cada cuadro abajo y arma `house/animations/<mueble>.webp` y `animations.json` (`intro`, `loop`, `fps`, `loopFps`). Qué cuadros van en cada parte: `SHEETS`.
- **Están los 26 muebles con uso** (28 hojas: la camita y los platos tienen una por gato, `cat_bed_pistacho`…). El arbolito, los viejos y los adornos no llevan. Un test revisa que no falte ninguna.
- La mesada viene cortada abajo en la hoja: va al ras del borde de la ventanita (`CUT_AT_BOTTOM` en `FurnitureUsePopup.kt`).
- Quién usa cada mueble: `domain/house/FurnitureUse.kt` (camita, platos y torre, los gatos; el resto, Dai).

## Habitantes
- **Dai, Pistacho y Almendra** caminan por el ambiente que se ve (imágenes del juego: `idle` y `walk`) y cada tanto pasean solos. Al cambiar de ambiente aparecen cerca del medio de lo que se ve.
- **Tocar a uno lo elige** (aro claro en los pies); tocarlo otra vez lo suelta. Con uno elegido, tocar el piso lo hace caminar; tocar un mueble lo hace ir hasta ahí y, si es de los suyos y tiene animación, se abre la ventanita al llegar.
- **Caminos:** de celda en celda (también en diagonal, sin cortar esquinas), esquivando los muebles del piso (`domain/house/HouseWalking.kt`). Se para del lado del frente del mueble; si no hay lugar, a un costado y si no, atrás. Si no hay forma de llegar, suena `no_llego`.
- Si se pone un mueble encima de alguno, sale a la celda libre más cercana.
- Tamaño: Dai al 95 % y los gatos al 75 % de su tamaño en el juego (un bloque = una celda). Lógica en `domain/house/HouseResidents.kt` (con tests); dibujo en `components/ResidentDrawing.kt`.

## Muebles

| Día | Mueble | Celdas (ancho × fondo) | Notas |
|---|---|---|---|
| 16 | Cama | 2×2 | |
| 16 | Mesita de luz | 1×1 | |
| 16 | Cama de gato | 1×1 | |
| 17 | Heladera | 1×1 | |
| 17 | Cocina | 1×1 | |
| 17 | Platos de los gatos | 2×1 | |
| 18 | Lavarropas | 1×1 | |
| 18 | Inodoro | 1×1 | Al 70 % de su celda, en proporción con Dai |
| 18 | Lavamanos | 1×1 | |
| 19 | Ducha | 2×2 | |
| 19 | Mesa con sillas | 2×2 | |
| 19 | Sillón de dos | 2×1 | |
| 20 | Sillón | 1×1 | |
| 20 | Tele | 2 de ancho × 3 de alto | En la pared, solo de frente |
| 20 | Biblioteca | 2×1 | |
| 21 | Escritorio | 2×2 | |
| 21 | Mesa de encuadernar | 2×2 | |
| 21 | Placar | 2×1 | |
| 22 | Espejo | 1×1 | |
| 22 | Tocador | 2×2 | |
| 22 | Silla huevito | 2×2 | |
| 23 | Torre de los gatos | 1×1 | Solo frente y espalda (la hoja es la vieja, con los costados en diagonal) |
| 23 | Palto | 2×2 | Una sola vista; el dibujo es más grande que su lugar |
| 23 | Pileta | 3×3 | |
| 24 | Reposera | 1×2 | |
| 24 | Mesada | 2×1 | Al 72 % de sus celdas: la tapa, apenas arriba de la cintura de Dai |
| 24 | Arbolito | 2×2 | El pino de la pestaña Arbolito con su decoración: lo dibuja la app (`ui/components/tree/DecoratedTree.kt`) y cambia solo al decorarlo. Una sola vista, sin animación |

Todas las vistas de un mueble se dibujan a la **misma escala**, la del frente (llena el ancho del mueble de frente): así, al girarlo, no se agranda ni se achica. Un costado puede salirse un poco de sus celdas. El fondo de cada mueble sale de la proporción de su dibujo de costado, así no cambia de tamaño al girarlo. Por eso algunos difieren de la propuesta de `prompts-muebles.md` (cama 2×2 en vez de 2×3; pileta 3×3 en vez de 3×2). Cualquier medida se cambia en `FurnitureKind.kt` (y el dibujo dentro de su lugar, en `spriteScale` de `FurnitureLook.kt`). Las casas guardadas se acomodan solas al leerlas (`HouseRules.settle`): lo que ya no entra se corre y, si no hay lugar, vuelve a la caja.

## Imágenes
- `python scripts/preparar_casa.py "cosas son terminar/juego del 16/Decoracion de habitacion" app/src/main/assets/house` (tarda ~2 min) separa las 4 vistas de cada hoja por su silueta, saca el fondo blanco y la sombra gris, y escribe `house/furniture/<mueble>_<vista>.webp` y `manifest.json`. Qué hoja es cada mueble: `SHEETS` en el script. Se usan las hojas nuevas; la única "(-)" es la de la estación de gatos, porque no hay otra (el script falla si se cuela otra). Con nombres al final (`egg_chair pool`) recorta solo esos.
- Huecos blancos encerrados (entre barrotes, mimbre, ramas, la manija de la heladera): se sacan a partir del tamaño de `HOLES`, por mueble. En los muebles con partes blancas (inodoro, lavamanos, lavarropas, placar, mesada, ducha) no se sacan, porque se borraría el mueble.
- Sombra del piso que viene en las hojas (`drop_shadow`): gris claro casi sin color en la franja de abajo de cada vista, la que toca el fondo y la que queda encerrada (el disco de la silla huevito, entre las patas de la mesa). En la mesa se busca en todo el alto (se veía entre los barrotes de las sillas). En los muebles de `WHITE_BASE` (blancos o con partes gris claro abajo: torre y cama de gato, vidrio del espejo) solo se saca la que toca el fondo.
- **Texturas de piso:** dejar `app/src/main/assets/house/floors/<nombre>.webp` y la app la usa sola en vez del piso dibujado. Una imagen **cuadrada** por celda (256×256 o 512×512 px), que se pueda repetir sin que se note la unión, vista desde arriba. La app la achica de alto como el resto del piso. Nombres: `wood_light`, `wood_dark`, `tile_white`, `tile_checker`, `carpet_pink`, `stone`, `grass`. Para sumar un piso nuevo: agregarlo a `FloorStyle` (en `HouseState.kt`), su nombre en `strings.xml` y en `HouseTexts.kt`.
- **Patrones de pared:** `app/src/main/assets/house/walls/<ambiente>.webp` (`bedroom`, `living`, `study`, `bathroom`), cuadrados y sin costura; entran dos de alto y reemplazan a la pared dibujada, también en la ventanita. El zócalo lo dibuja la app. Prompts de pisos y paredes: `docs/faltantes.md`.

## Código
- Reglas (Kotlin puro, con tests): `domain/house/HouseRules.kt` (entra o no, poner, mover, girar, guardar, piso y orden de dibujo).
- Modelo: `model/house/` (`FurnitureKind`, `Facing`, `RoomId`, `FloorStyle`, `HouseState`). Los nombres se guardan: no renombrar.
- Guardado: `HouseRepository` → `data/house/DataStoreHouseRepository.kt`.
- Pantalla: `ui/screens/house/` (`HouseNavigation`, `HouseScreen`, `HouseViewModel`, `HouseUiState`) y sus piezas en `components/`: `RoomCanvas` (dibujo y gestos), `RoomGeometry` (dónde cae cada celda), `RoomBackdrop` (marco y paredes), `FloorDrawing` (pisos), `HouseArt` (carga de imágenes a medida que hacen falta), `FurnitureBox`, `FloorPicker`, `RoomTabs`, `SelectionBar` y `HouseTexts`. Colores en `HouseColors` (`ui/theme/Color.kt`).

## Arreglos (13/12/2026)
- **Manija de la heladera y patas de la pileta:** las borraba `drop_shadow` como "sombra encerrada" (gris claro en la franja de abajo). Ahora `fridge` y `pool` están en `WHITE_BASE`: de la sombra se saca solo lo que toca el fondo.

## Arreglos (15/12/2026)
- **Ducha:** vidrios transparentes (`SEE_THROUGH` y `GLASS_ZONE` en `scripts/preparar_casa.py`); de espaldas es un panel opaco.
- **Mesita de luz:** tenía un agujero en la pantalla del velador.
- **Piso:** rayitas finas entre celdas (se dibujaba en fracciones de píxel).

## Pendiente
- Rayita gris abajo del espejo de espaldas y línea punteada abajo de la base de la ducha (restos de la sombra; chicos).
- Patrones de piso y pared, rehacer la hoja del palto y frases de Dai (`docs/faltantes.md`).
- Para revisar un mueble solo: `python scripts/preparar_casa.py "cosas son terminar/juego del 16/Decoracion de habitacion" app/src/main/assets/house pool fridge` y mirarlo sobre fondo oscuro.
