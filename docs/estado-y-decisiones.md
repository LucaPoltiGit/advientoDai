# Estado y decisiones — 2026-12-15

## Estado
**Pasos 1 a 6 terminados** (5 = easter eggs, 6 = pistas con minijuegos), más sonidos, 17 easter eggs y videos de los dibujos; revisado y aprobado por la persona a cargo el 30/11. Contenido real cargado (dibujos, códigos, pistas, audios y los primeros 11 videos). La versión 1.0.1 ya está instalada en su celular y la está usando (etapa 1).
**Actualización v2 (3/12/2026, versión 1.1.0):** arbolito, mini pantalla de los easter eggs y 7 easter eggs nuevos (parte 3) hechos; falta subir los videos que faltan el 5/12 e instalar la actualización antes del 8/12. Resumen por sesión: `docs/historial.md`. Especificación: `docs/listo/especificaci_n_actualizaci_n_v2_arbolito_visor_easter_eggs.md`.
**Versión 1.2.0 (4/12/2026, `versionCode` 4):** easter eggs nuevos (Un mono, Onini), Oscar dibujado en vectores, tutorial del piano y arreglos de recortes y sonido. Misma firma y mismo `applicationId` que la 1.1.0, sin cambios en lo guardado: probado en el emulador instalando la 1.2.0 encima de la 1.1.0 sin perder una puerta abierta.
**Versión 1.3.0 (8/12/2026, `versionCode` 5):** arreglo de los botones del arbolito en vertical, barra inferior en una línea, "Recargar video" y sección Juegos en Encontrados (ver "Actualización 1.3.0").
**Arreglos del 15/12/2026 (sin APK final todavía, siguen en la 1.3.0 / `versionCode` 5):** ver "Arreglos del 15/12". Para el APK con el juego: 1.4.0, `versionCode` 6.
**Juego del 16 (8-13/12/2026, en curso):** los 9 niveles, menú con desbloqueo por día, monedas guardadas, máquina de monedas y casa con los muebles ganados. Desde el 13/12 también está en la final (atajo "Juego" en la barra desde el 16/12); falta probarlo entero (ver "Juego del 16").
- Menú del juego (13/12): `docs/juego-16/menu.md`. Máquina de monedas: `docs/juego-16/maquina.md`. **Todo lo que tiene que completar la persona a cargo (preguntas, prompts, sonidos): `docs/faltantes.md`**; leerlo al empezar, ahí deja sus respuestas.
- Índice de `docs/`: `docs/LEEME.md`. Qué se hizo en cada sesión: `docs/historial.md`.
- Barra inferior hasta el 15/12: Calendario, Arbolito (desde el 8/12), Dibujos (`album/` + detalle `drawing/`), Vales (`vouchers/`) y Encontrados (`found/`). **Desde el 16/12:** Calendario, Arbolito, Juego, Casa y Vales; Dibujos y Encontrados pasan al menú hamburguesa (ver "Menú y colores"). El detalle del día, el del dibujo, Ajustes y el Tester van sin barra.
- La app abre en el calendario (`ui/screens/calendar/`); cada puerta lleva al detalle del día (`ui/screens/day/`).
- En debug, el ícono de llave abre el Modo Tester. El Tester usa su propio progreso y ajustes (`tester_progress.json`, `tester_settings.json`). Su interruptor "Usar las pruebas en la app" hace que calendario y detalle muestren esos datos, con un aviso; resetear lo apaga. En release no existe ni el Tester ni el interruptor.
- APK final (30/11/2026): `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`, versión 1.3.0 (`versionCode` 5; la 1.2.0 era el 4, la 1.1.0 el 3 y la 1.0.1 el 2), sin Tester. Se firma con `adviento.jks` en `../adviento-firma/` (fuera de Git, con su `LEEME.txt`); los datos van en `local.properties` (`release.storeFile` relativo a la raíz, sin `E:` porque lint lo marca). Sin la clave se arma sin firmar. **La clave hay que conservarla**: un APK nuevo solo se instala encima (sin perder el progreso) si tiene la misma firma; para cada actualización, subir `versionCode`.
- La de prueba se instala aparte (`com.adviento.calendario.prueba`, "Adviento (prueba)", nombre en `src/debug/res/values/strings.xml`): conviven en el mismo celular con progreso separado. Desde el 4/12 la de prueba va siempre en tema oscuro (fondo verde pino, como su celular, que está en modo oscuro) para revisar el contraste (`AdvientoRoot` y `MainActivity`, con `BuildConfig.DEBUG`); la final sigue el modo del sistema.
- Verificar con `./gradlew assembleDebug testDebugUnitTest lintDebug` (JAVA_HOME = JBR 21). Lint solo avisa de versiones nuevas: se actualizan en bloque cuando convenga.
- Contexto: `paso_a_paso_y_prompts_para_claude_code.md` e `ideas_y_prompt_de_easter_eggs.md` en `docs/listo/` (etapa 1, ya hecha)
  (otros textos los nombran `paso_a_paso_prompts.md` y `easter_eggs.md`).

## Actualización v2 — Arbolito (3/12/2026)
- **Sin tocar lo guardado:** mismo `applicationId` y misma firma. El arbolito vive en `tree.json` (`TreeState`); el del Tester, en `tester_tree.json`, que también se borra al resetear el Tester. `progress.json`, `eggs.json` y `app_settings.json` no cambian.
- **Pestaña:** aparece cuando se habilita la puerta del 8 (`TreeUnlockPolicy.isTabVisible`, con el mismo reloj que las puertas, así el Tester simulando el 8 o un día posterior también la muestra). Hasta entonces la barra queda igual que en la 1.0.1. `FORCE_UNLOCK_TREE_TAB` (`core/constants/TreeConstants.kt`) la muestra con todos los paquetes para probar; **tiene que quedar en `false` para el APK final**.
- **Paquetes:** del 8 al 24, uno por día, y se gana **al abrir la puerta de ese día** (aunque se abra tarde; decisión de la persona a cargo). Cada uno trae 5 bolitas, 1 color de guirnalda y 1 de luces. Orden en `domain/tree/TreeCatalog.kt`: 8 navidad, 9 gatitos, 10 fruta, 11 caramelo, 12 animales, 13 flores, 14 estaciones, 15 comida, 16 lanas, 17 deporte, 18 verdura, 19 cuadriculado, 20 instrumentos, 21 mar, 22 espacio, 23 cuadros, 24 navidad2 ("Nochebuena"). El 24 la guirnalda es arcoíris y las luces son de colores.
- **En la puertita:** cuando abre la caja de regalo del día, abajo aparece "Para el arbolito" con las 5 bolitas, los colores nuevos y "Ir al arbolito" (`day/components/TreeKitCard.kt`).
- **Solo en el árbol** (pedido de la persona a cargo): bolitas, guirnalda y luces van sobre el pino, con un margen chico (`TreeGeometry.isOnTree`, misma silueta que el dibujo). Una bolita tocada o soltada en la pared no se cuelga o vuelve a su lugar; de un trazo quedan solo los tramos sobre el pino. El lienzo pide excluir el gesto de "atrás" del sistema, pero Android solo lo respeta en los últimos ~200 dp de cada borde: un trazo que arranca pegado al borde más arriba igual vuelve atrás.
- **Bolitas:** `assets/tree/ornaments/<paquete>_<1..5>.webp` (192 px, fondo transparente), sacadas de las hojas de 5 con `scripts/extraer_bolas.py` (originales en `cosas son terminar/imagenes/listo/arbolito/`). Cada bolita se cuelga **una sola vez**: sale de la bandeja y vuelve si se borra (propuesta de Claude). Se pueden arrastrar para moverlas.
- **Guirnalda y luces:** lápiz libre (lo que se dibuja queda). Guirnalda de lamé en 3 grosores; luces con un solo grosor, lamparitas cada tanto que titilan cada una a su ritmo (quietas con animaciones reducidas). Coordenadas de 0 a 1 sobre un lienzo de proporción fija (`TreeGeometry.ASPECT`), así no se corren entre pantallas.
- **Goma y Deshacer:** la goma saca lo que esté más arriba donde se toca. Deshacer vuelve atrás colocar, mover, dibujar y borrar (hasta 50 pasos, solo mientras está abierta la pantalla). Todo se guarda solo.
- **Luces y cuarto:** botón para prender/apagar las luces y otro para apagar la luz del cuarto. A oscuras, el pino y los adornos se oscurecen, las luces brillan más, tiñen la pared con su color y la estrella brilla.
- **Paquete nuevo:** al entrar con paquetes sin ver, un cartel muestra sus bolitas y los colores que estrena (`TreeState.seenKits`).
- Diseño: pino vectorial propio de 5 pisos inspirado en `Arbol 1.jpg` (`components/PineTree.kt`), living con pared a rayas y piso de madera; colores en `TreeColors` (`ui/theme/Color.kt`).

## Actualización 1.3.0 (8/12/2026)
- **Botones del arbolito:** en vertical no respondían luces, noche ni deshacer. El lienzo solo tenía la proporción (`aspectRatio`) y se estiraba hasta arriba, tapando el encabezado. Ahora tiene tamaño fijo (`treeHeight`) y el encabezado se dibuja encima.
- **Barra inferior:** con el arbolito son 5 pestañas y "Calendario" y "Encontrados" se partían en dos líneas. Las etiquetas van en una línea y, si no entran, achican la letra (`BarLabel`, hasta 9 sp).
- **Recargar video:** debajo de "Ver video" (día y Álbum). Lo vuelve a bajar aunque ya esté guardado, pidiendo sin caché (`?v=<hora>` y `Cache-Control: no-cache`), y lo reproduce. El viejo se borra recién cuando el nuevo bajó entero: si falla, queda el anterior (`DayVideoRepository.load(day, refresh)`, `DayVideoPlayback.reload`).
- **Juegos en Encontrados** (desde el 15/12, en su propia pantalla: "Juegos de pistas")**:** al final, los ahorcados y puzzles de las puertas ya abiertas (las adivinanzas no), con la cajita de su día. Se juegan en una pantalla aparte (`GameReplayDialog`) que no guarda nada ni muestra el escondite: al ganar dice "¡Lo resolviste!" con "Jugar otra vez". Los juegos pasaron a `ui/components/games/` (`hangman/` y `puzzle/`) porque los usan el detalle del día y Encontrados.

## Juego del 16 — versión de prueba (8/12/2026, en curso)
- Idea: el 16 se desbloquea un plataformero 2D con un nivel por día (16 al 24). Cada nivel ganado da muebles para una casita de 5 cuartos (se decoran y el personaje los usa). Elige personaje al empezar (Dai, Luca, Pistacho, Almendra); todos con las mismas habilidades. Mecánicas: cajas para empujar, botones de piso + puertas de su color, cajas frágiles que se rompen de un golpe y la Pelusa (enemigo: un golpe o saltarle encima la aturde, otro golpe la saca). Lista de imágenes y prompts: `docs/juego-16/`.
- **Solo en la de prueba:** Tester → "Probar juego del 16". Pantalla horizontal y sin barras mientras está abierto. Arriba se elige el nivel: los 9 reales (16 al 24) o el de prueba (`TestLevel.kt`). Sin casa, sonidos, progreso ni desbloqueo por fecha todavía.
- **Monedas y muebles (10/12, decisión de la persona a cargo):** 3 monedas por nivel; al final cada moneda se mete en una máquina que da un mueble con animación (27; lista y prompts en `docs/juego-16/prompts-muebles.md`, referencia de vista `Cama.jpg`). La moneda 1 es la de más a la izquierda (`PlatformerLevel.coins`). El arbolito (mueble 27) es el mismo pino que ella decora en la pestaña Arbolito. Los muebles del patio (palto, pileta, reposera) suman un ambiente: el patio.
- **Los 9 niveles (10/12):** 16-18 patio, 19-21 depósito, 22-24 techos; qué enseña cada uno y dónde están las monedas en `docs/juego-16/niveles.md`. Se editan en `scripts/niveles_juego16.py`, que escribe `domain/platformer/levels/LevelNN.kt` y los dibujos de `docs/juego-16/niveles/`. `PlatformerLevels` los reúne. Una Pelusa que desapareció vuelve a los 10 s si el personaje no está cerca (los niveles 18, 20, 21 y 24 la necesitan arriba de un botón).
- Motor en Kotlin puro (`domain/platformer/`, con tests): paso fijo de 1/120 s, salto de 2,86 bloques (sube 2, no 3), margen después del borde y antes de tocar el piso. Los niveles se escriben como filas de texto (leyenda en `PlatformerLevel.parse`). Una caja que se cae del nivel vuelve a su lugar.
- Imágenes: `python scripts/preparar_juego16.py "cosas son terminar/juego del 16" app/src/main/assets/game16` (tarda ~100 s) recorta las hojas (fondo blanco y sombra afuera, alineadas por los pies) y separa bloques y decoraciones; arma `manifest.json`.
  - Personajes: cada dibujo se separa por su silueta, no por celdas parejas (un puño o un arco que se pasa de su celda no aparece en el cuadro de al lado). Los dibujos de las hojas no están a la misma distancia que las celdas (cada ~275-283 px y no 288): se ajusta una recta posición = a + b·columna y cada cuadro se alinea por su lugar en esa grilla, así no se corren al animar.
  - Huecos blancos encerrados: se sacan según `HOLES_MIN` (por personaje; Almendra casi no, por su pelaje blanco) y `DECOR_HOLES` (cerca, trineo, cartel, buzón, leña; el muñeco de nieve no).
  - `EXTRA_SCALE` achica hojas dibujadas más grandes: Almendra "wait" al 80 % (pedido de la persona a cargo). Desde el 13/12 viven en `src/main/assets` (van también en la final).
- Imágenes de los objetos (12/12): cajas (una por escenario), frágil, botones, persiana, meta, farol, corazones, Pelusa y efectos salen de `game16/objects/` (`ObjectArtDrawing.kt`); si falta una, se usa el dibujo vectorial de `PlaceholderObjects.kt`. La moneda también (desde el 15/12).
- Escenarios (12/12): patio (16-18), depósito (19-21) y techos (22-24) con sus bloques, adornos y fondos. El cielo va en una sola copia un poco más ancha que la pantalla que se corre a lo largo del nivel (repetido se veían dos lunas). El depósito lleva una bruma clara entre el decorado y el nivel (`warehouseHaze`): si no, las cajas del fondo se confundían con la que se empuja. Los pozos del patio llevan sombra (`drawPits`, `yardPit`): se veía el pueblo abajo del piso.
- **Arreglos después de probarlo (12/12):** la frágil se dibuja con su proporción (más ancha que alta; antes se estiraba a un cuadrado). Depósito sin fondo medio (eran cajas flotando; el lejano ya trae estanterías y piso) y con el cielo apoyado abajo (`farAnchor` en el manifest). Techos recortados con un umbral más exigente (`solid=95, clear=25`: de noche se veían los grises claros del borde) y sin el blanco de las plataformas. La chimenea (ladrillo de los techos) se apila: tapa arriba y cuerpo repetido (`brickStack` en el manifest, `drawStackedBrick`). Abajo del fondo medio sigue un degradé oscuro de su color (`midBottomColor`): en los pozos se veía dónde terminaba. Moneda 2 del 17 a la fila 4 (en la 5 se agarraba rompiendo las 3 frágiles) y farol del 21 en la columna 77 (estaba al lado de la meta).
- **Teclado** (12/12, pedido de la persona a cargo, para probar en el emulador desde la compu): flechas (o A/D) para caminar, flecha arriba (o W) para saltar y espacio para golpear (`components/KeyboardControls.kt`).
- **Un golpe rompe una sola frágil** (12/12, propuesta de Claude): la más cercana a la altura del golpe. Antes, al golpear saltando se rompían dos de una torre y no se podía "romper solo la de arriba" (17, 19) ni "exactamente 2" (21).
- Cámara (`FollowCamera` en `components/GameCanvas.kt`): se adelanta hacia donde mira el personaje y, al darse vuelta, el adelanto cambia de a poco (~0,6 s; directo con animaciones reducidas). En vertical queda abajo y solo sube si el personaje se acerca al borde de arriba.
- **Casa para decorar (12/12, versión de prueba, sin commit):** Tester → "Decorar la casa". Dormitorio, living y cocina, estudio, baño y patio, cada uno con su cuadrícula; los muebles se ponen desde la caja, se arrastran, se giran de a 90° y se guardan; el piso se elige por ambiente y se reemplaza solo por una textura cuando esté (`house/floors/<nombre>.webp`). Por ahora con todos los muebles. Detalle en `docs/juego-16/casa.md`. La pantalla horizontal pasó a `ui/components/LandscapeFullScreen.kt` (la usan el juego y la casa).
- **Casa, a arreglar primero:** las patas de la pileta y la manija de la heladera (quedó transparente). Ver "Pendiente" en `docs/juego-16/casa.md`.
- Pendiente: probar y ajustar los niveles jugando, y confirmar la vista y los ambientes de la casa (lista completa en `docs/historial.md`).

## Arreglos del 15/12/2026
- **Casa:** con un habitante elegido, tocar un mueble lo manda a usarlo y se abre una ventanita (pared y piso del ambiente, solo ese mueble) con una entrada y un bucle; sin nadie elegido, se abren las opciones. 26 muebles con animación. Tamaño de cada ambiente a elección, entre un mínimo y un máximo. Ver `docs/juego-16/casa.md`.
- **Arbolito como mueble 27:** la imagen se dibuja con la decoración de la pestaña Arbolito (`ui/components/tree/DecoratedTree.kt`).
- **El juego se llama AlmePist** en la app (en los documentos y en el código sigue como "juego del 16").
- **Moneda dibujada** (`game16/objects/coin.webp`, 6 cuadros, `CoinIcon.kt`) en niveles, menú y máquina.
- **Menú de niveles** sobre el mapa dibujado y cartel de fin de nivel con máquina, volver a jugar y menú. Ver `docs/juego-16/menu.md`.
- **Máquina:** rampitas en los costados (soltada en el borde, la moneda caía derecho).
- **Faroles de adorno** fuera de todos los niveles, también el que estaba pintado en el fondo del patio y se repetía (`erase_yard_lamp` en `scripts/preparar_juego16.py`): se confundían con el de guardado, que se queda. El tanque de agua de los techos, sin blanco entre las patas.
- **Barra inferior:** después de "Ir al arbolito" desde un día, "Calendario" no respondía: Navigation restauraba el arbolito guardado. Ahora "Calendario" vuelve a la pantalla de base con `popBackStack` (`AdvientoRoot`).
- **Gatito gris:** al cambiar de pestaña vuelve con el plato vacío (antes quedaba el plato solo, que se podía volver a llenar).
- **Paquete del 12** del arbolito: "Animales del santu" (no "de granja": decisión de la persona a cargo).
- **Oscar** usa hojas de animación (`oscar_camina/come/contento.webp`, 8 cuadros cada una); se borró el dibujo vectorial.
- **Pendientes** (detalle en `docs/faltantes.md`): patrones de piso y pared, últimos 5 easter eggs, `comer`, hoja nueva del palto y frases al azar de Dai.
- **Segunda tanda (a la noche, sin APK final todavía):** 46 sonidos del juego, la casa, la máquina y el menú (`scripts/preparar_sonidos_juego16.py` → `assets/audios/juego16/`; algunos en bucle con `GameSounds.loop`; falta `comer`, con reemplazo generado; **sin música**, decisión de la persona a cargo), casa que empieza con muebles viejos, adornos que se ganan al terminar niveles, cosas que se apoyan en mesas, mesadas y estantes, alfombra por partes y animación del lavamanos. Ver `docs/juego-16/casa.md`.
- **Medidas en la casa** (después de probarla): mesa 2×2 e inodoro 1×1, más chicos; mesada 2×1, más grande. Lo ya puesto se acomoda solo (`HouseRules.settle`).

## Menú y colores (15/12/2026, pedido de la persona a cargo)
- **Menú hamburguesa** (`ui/scaffold/AppMenu.kt`), con su botón en el encabezado de las pantallas principales: Dibujos, Encontrados, Juegos de pistas, Máquina de monedas y Ajustes. Antes del 16/12 solo tiene Juegos de pistas y Ajustes. Qué va en la barra y qué en el menú: `TopLevelDestination.inBar` / `inMenu` (con test). Se abre solo con el botón, no deslizando: se pisaba con dibujar en el arbolito.
- **Juegos de pistas** (`ui/screens/hintgames/`): los ahorcados y puzzles de las puertas abiertas, en lista. Salieron de Encontrados.
- **Ajustes** (antes "Avisos"): colores y avisos. La campanita del calendario se sacó: está en el menú.
- **Colores:** Oscuro (el de siempre) y Colorido (rosa, naranja y amarillo, con las cajitas en esos colores). Se guarda en `app_settings.json` (`AppSettings.theme`). Mientras no se elija, se sigue el modo del celular como hasta ahora; la de prueba arranca en oscuro. Los íconos de las barras del sistema siguen al tema (`SystemBarsStyle`).
- Arbolito, niveles y máquina conservan sus propios colores con cualquier tema; la barra de la casa va siempre en oscuro porque está sobre la noche.
- **Todos los colores en `ui/theme/Color.kt`** (antes repartidos en 9 archivos).

## Actualización v2 — Vales especiales (3/12/2026)
- **Día 8:** la caja no gira la ruleta. Dice "¡Es momento de armar el arbolito!", guarda un vale de cada uno de los 7 tipos y a los 3,5 s (o con "Ir al arbolito") lleva a la pestaña del arbolito; al volver al día se ven los 7 vales.
- **Día 24:** gira la ruleta como siempre y suma, además, un vale de cada tipo. La ruleta muestra solo lo que salió al girar.
- Reglas en `domain/usecase/VoucherPlan.kt`, aplicadas en `DrawVouchersUseCase`.

## Actualización v2 — Mini pantalla de Encontrados (3/12/2026)
- Tocar un easter egg ya encontrado abre un celular dibujado con ese easter egg jugable, igual que en el calendario: destello, lluvia y fiesta del uiiai quedan dentro del marco. No guarda nada (ni encontrados ni el uiiai). "Otra vez" lo reinicia; tocar afuera o "Cerrar" lo cierra y corta los audios.
- La puerta impaciente se prueba con una puerta cerrada: toc-toc con cada toque y una frase con tres seguidos.
- Los que no se encontraron siguen sin abrir nada. Código: `ui/screens/found/components/EggSimulatorDialog.kt` e `ImpatientDoorDemo.kt`; el fondo de la fiesta pasó a `ui/eastereggs/PartyColor.kt`.

## Actualización v2 — Easter eggs nuevos (parte 3, 3/12/2026)
Eran 24 en Encontrados (23 en el sorteo más la puerta impaciente). Imágenes preparadas con `scripts/preparar_easter_eggs_v2.py` desde los originales, ahora en `cosas son terminar/imagenes/listo/easter_eggs_v2/` (separa los cuadros de cada hoja, saca el fondo y arma tiras WebP en `assets/eggs/anim/`; con nombres al final arma solo esos, p. ej. `girasol carpincho`). Carpincho y girasol (4/12) se recortan con `matte()`: fondo liso conocido, huecos encerrados incluidos y el borde con el color del dibujo, sin halo blanco.
- **ASMR** (`Headphones`): auriculares rosas; al tocarlos suena `pelotuda.mp3` y alternan los cuadros "vibrando" y "saltando con notas" hasta que termina. El audio venía en Ogg Opus con nombre .mp3: se pasó a mp3 de verdad.
- **Gato baile** (`DancingCat`): gato blanco sentado (`gato_blanco.webp`, de `gato.jpg`); al tocarlo se cambia por `gato_baile.gif` 10 s (dos vueltas del GIF).
- **Le chupa** (`Capybara`): carpincho echado que pestañea (a veces lento, con sueño) y el mate en la otra punta (4/12: sin el hueco blanco entre la bombilla y el pecho). Se lo da tocando o arrastrando el mate: suena `le_chupa.mp3` y toma (cuadros de `tomando.png`) unos 5 s; después el mate vuelve.
- **Oscar** (`Sheep`): oveja de boina azul y bufanda a cuadros negra y rosa, con hojas dibujadas por la persona a cargo (15/12, `scripts/preparar_easter_eggs_v2.py oscar_camina oscar_come oscar_contento`). Pasea libre y cada tanto baja la cabeza, arranca pasto, sube con el pasto en la boca y mastica. Al tocarla suena `oscar.mp3` y se pone contenta (ojitos en arco, sonrisa abierta y saltitos) hasta que termina; no mueve la boca como si hablara (pedido de la persona a cargo, 4/12).
- **Pedrope** (`Raccoon`): mapache que pasea libre y cada tanto se sienta (y a veces ladea la cabeza). En la punta, el equipo de música: al tocarlo suena `pedrope.mp3`, Pedro se cambia por el GIF en el círculo (`pedro_baile.webp`, sin el fondo negro y más liviano) y la pantalla se llena de luces de boliche (`DiscoOverlay`, efecto de pantalla completa como la lluvia; en la mini pantalla queda dentro del marco). Tocar el parlante otra vez lo corta; si el escenario desaparece, las luces se apagan.
- **Piano** (`Piano`): una octava de do a do con sostenidos (8 blancas, 5 negras), dibujado, con Do Re Mi… escrito en las blancas. Cada tecla suena al apoyarla (sonido sintetizado `SoundEffect.Piano*`, respeta el silencio) y se pueden tocar varias a la vez. Tutorial (4/12): "We Wish You a Merry Christmas" nota a nota (do fa fa sol fa mi re re re sol sol la sol fa mi do do la la si♭ la sol fa re do re sol mi fa). La próxima tecla se prende verde y avanza al tocarla; una equivocada suena pero no avanza. Al terminar suena la fanfarria del código y caen los papelitos (`CelebrationOverlay`, ahora en `ui/components/`, efecto de pantalla completa `EggEffects.onConfetti`); a los 3,5 s vuelve a empezar. Lógica en `domain/minigames/PianoLesson.kt` (con test).
- **Planta** (`Sunflower`): girasol que baila contento y una regadera. Al llevarla encima (arrastrando o tocando) la inclina, riega, y el girasol se preocupa, llora y se marchita. Queda marchito hasta la próxima apertura (en la mini pantalla, "Otra vez" lo revive). Sin sonido (no se pidió).
- Un audio mudo (sonido apagado o sin archivo) ahora también se puede cortar antes de tiempo (`SilentClipSession`).
- **Un mono** (`Monkey`, 4/12): un señor de galera toma té en una punta al azar, cortado contra el borde de abajo porque no tiene piernas, y mira hacia el centro (`senor.webp`, 6 cuadros); cuando la taza llega a la boca suena `sorbo.mp3`. Al tocarlo se queda quieto con la taza abajo (cuadro 1), aparece el globo "¿Sabés qué le dijo un mono a otro mono?" y en la otra punta el botón "¿Qué?". Con el botón el señor se va y aparece el mono (`mono.webp`, 8 cuadros a 13 cuadros/s) saltando como loco de acá para allá lo que dura `mono.mp3` (10,7 s, una sola vez: el audio ya trae la repetición); donde queda el mono vuelve el señor tomando té. Queda encontrado al tocar al señor. Originales en `easter_eggs_v2/unmono/`, recortados con `matte()`: el señor sin tomar el borde de abajo como fondo, con el hueco blanco de abajo de la taza sacado por posición (`gap_under_cup`, porque la camisa y el interior de la taza también son blancos encerrados) y el borde suavizado (`ramp`); el mono sacando solo los huecos blancos grandes (los de la cola, ≥ 400 px), así no se borran los dientes ni los ojos. Ahora son 26 en Encontrados (25 en el sorteo más la puerta impaciente; ver Onini).
- **Onini** (`Duck`, 4/12): un pato come semillas en una esquina al azar, mirando hacia el centro (`pato.webp`, 9 cuadros de `pato_quieto.jpg` sin la pantalla verde, alineados por las patas). Las semillas las dibuja la app (`seed*` en `EggPalette`): se acaban de a una con cada picotazo y después caen nuevas. Al tocarlo suena `onionioni.mp3` (26,8 s): se queda parado, a los 3 s baila (`pato_baile.webp`, el GIF sin el fondo blanco y con la sombra semitransparente) y a los 6, 9, 12, 15, 18, 21 y 24 s (tiempos de Ableton, medidos con `playTimed`) aparece un pato más bailando, en un lugar y tamaño al azar (los chicos más atrás). Mientras dura, la pantalla se tiñe de una luz tenue celeste y azul (`MoodLightOverlay`, efecto de pantalla completa `EggEffects.onMoodLightChange`; en la mini pantalla queda dentro del marco). Al terminar se van los demás y vuelve a comer. Originales en `easter_eggs_v2/onini/`.

## Easter eggs de diciembre (16/12/2026)
Siete nuevos: ahora son 33 en Encontrados (32 en el sorteo más la puerta impaciente). Originales en `cosas son terminar/eastereggs/listo/`. Se preparan con `scripts/preparar_easter_eggs_diciembre.py`; los cuadros y el audio de los videos salen antes con `scripts/cuadros_video.ps1` (Windows Media, sin ffmpeg).
- **123 pato** (`CapDuck`): un pato de gorrita come semillas; al tocarlo baila (el video sin la pantalla verde, `123pato_baile.webp`) mientras suena `123pato.mp3` y después vuelve a comer.
- **Cuando alguien me amaba** (`Heartbroken`): un chico pestañea; al tocarlo suena un golpe (el del juego, `juego16/golpe.ogg`), llora y canta `cuando_alguien.mp3` (venía muy bajito: se subió). Queda llorando; si se lo toca otra vez, vuelve a cantar (propuesta de Claude).
- **Juan Carlos** (`Ghost`): un fantasma se asoma apenitas atrás de una cortina y se esconde. Al tocarlo suena `juan_carlos.mp3` y sigue espiando; a los 7 s sale y se pasea a los saltitos; al terminar vuelve a la cortina.
- **La calabaza** (`PumpkinCats`): tres gatitos quietos; al tocarlos se cambian por el video sin el verde (`calabaza.webp`) con su audio (`calabaza.ogg`) y después vuelven.
- **Perry** (`Platypus`): al tocarlo suena "un ornitorrinco". El sombrero del piso se le pone tocándolo o arrastrándolo: suena el sombrero, "¡Perry!" y cambia a la pose; desde ahí, al tocarlo, "Perry el ornitorrinco".
- **Nonono el coco no** (`CocoCats`): igual que La calabaza, con el gris, el blanco y el rosa (los dos en `DancingCatsEgg.kt`). Los huecos blancos entre gatitos se sacan por posición (`gaps` en el script).
- **¿Tú sabes cómo salir de aquí?** (`LostRiders`): ella espera a caballo en una esquina y él camina en la otra. Al tocar a cualquiera, ella pregunta (`tu_sabes.mp3`), él se para y contesta con una manzana (`a_los_caballos.mp3`) y ella se enoja (`tu_sabesss.mp3`) mientras él queda quieto. Después vuelven al principio (propuesta de Claude, así se puede repetir).

## Cómo sumar un easter egg nuevo
- Agregarlo a `EasterEggId` (antes de `ImpatientDoor`): entra solo en el sorteo (`sessionEggs`, sin repetir el anterior) y en Encontrados.
- Textos en `EggTexts.kt` y `strings.xml`; dibujo de la tarjeta en `FoundCard.EggPicture`; el personaje en `ui/eastereggs/eggs/` y su caso en `EasterEggStage` (así anda también en la mini pantalla). Recursos en `assets/eggs/` y `assets/audios/`.
- Los nombres de `EasterEggId` se guardan en `eggs.json`: no renombrar los que ya existen.

## Reglas implementadas (Paso 1)
- Una puerta abierta sigue abierta aunque después se atrase el reloj.
- El código solo se valida con la puerta abierta; uno incorrecto no cambia nada. Abrir, validar y canjear no pisan fechas previas.
- Progreso ilegible: se guarda una copia `*.corrupt-*.bak` junto al archivo y se arranca de cero.
- Contenido inválido: la pantalla muestra el motivo en vez de cerrarse.

## Reglas implementadas (Paso 2)
- Puerta bloqueada: aviso con la fecha si falta un día o más; si falta menos, horas y minutos redondeados hacia arriba.
- Puerta disponible: levanta la solapa (450 ms) y abre el día; con animaciones del sistema desactivadas, abre directo.
- Al entrar al día se registra la apertura; suena solo la primera vez.
- Código correcto: lluvia de papelitos de colores y la vista baja hasta el dibujo.
- Sonidos sintetizados (sin archivos): recetas en `sound/SoundRecipes.kt` con las piezas de `sound/Synth.kt`; `GeneratedSoundEffects` los prepara al arrancar y los reproduce. Desde el 4/12 salen por el canal multimedia (`USAGE_GAME`, como los audios): antes iban como "sonidos del sistema", que en muchos celulares se callan en vibrar o van con otro volumen (lo más probable para que el piano no sonara en su celular). El silencio se guarda en `app_settings.json` y lo respetan todos (`AppSound` en `AppContainer`).
- Sonidos (30/11/2026): solapa de papel al abrir una puerta disponible, toc-toc en una cerrada, resorte en la puerta impaciente, aviso al prender el sonido, campanita al entrar por primera vez, "bop bop" con código incorrecto, papel que se rompe al tocar la caja de vales, clic (con vibración) por cada porción de la ruleta, "¡ta-da!" al frenar, burbujita por cada vale que aparece, sello al canjear y "¡muac!" con besos y abrazos.
- Si falta el archivo del dibujo, se ve un marcador de lugar con el título.

## Reglas implementadas (Paso 3)
- Álbum: solo dibujos revelados, en orden de día. Nota (en blanco = sin nota) y foto de la galería con permiso persistente; ambas solo para dibujos revelados.
- Vales (rediseño 2026-11-28; el 8 y el 24 tienen vales extra, ver "Vales especiales"): no van en `calendario.json`. Al abrir la puerta aparece una caja; al tocarla gira una ruleta 1·2·3 y salen esa cantidad de vales al azar entre los 7 tipos (pueden repetirse): matecito, masaje, 5 minutos de puntitos sin quejarte, peli que quieras ver, actividad sin celulares, juego de mesa y comidita que quieras (`model/VoucherKind.kt`, textos en `strings.xml`). Se guardan apenas salen (`DayProgress.vouchers`); volver a entrar muestra los mismos.
- Pestaña Vales: tarjetas "VALE POR:" agrupadas por tipo con sello xN, botón Canjear con confirmación (resta uno, no se deshace; `AdventProgress.redeemedVouchers`) y "!" con la cláusula de uso responsable. Besos y abrazos son infinitos (∞): se confirman y tiran corazones, pero no se restan. Un tipo en 0 desaparece.
- Tester: muestra los vales del día y "Volver a tirar la ruleta" (cierra la caja otra vez).
- Imágenes con Coil desde `assets/`; si falta el archivo se ve el marcador de lugar.
- La pestaña Stickers y el pack de WhatsApp se quitaron por decisión de la persona a cargo.

## Reglas implementadas (Paso 5: easter eggs)
- Cada apertura de la app (no al rotar) sortea uno de los del sorteo (23 desde la v2), distinto del anterior (`domain/eastereggs/`). Se guarda en `eggs.json` junto con los encontrados.
- Aparecen solo en el calendario, en un escenario al pie de la grilla (no tapan puertas), pegado al borde de abajo de la pantalla aunque sobre lugar. Al completar la interacción quedan encontrados. Gatos con nombre: **Pistacho** (negro, más chiquito, ojos verdes) y **Almendra** (naranja y blanca).
  - Pistacho: se asoma desde abajo con el Lottie y mira para los costados (después de la subida repite desde el cuadro 24); al tocarlo sale corriendo con su tira de sprites.
  - Palomita: alterna entre picotear y caminar (tiras de sprites); al tocarla entra Almendra corriendo y se la lleva.
  - Cablecito: chisporrotea; al tocarlo, destello blanco en toda la pantalla, chispas, "tuxi" y zumbido.
  - Roma (cabrita marroncita clara): farditos para dar tocándolos o arrastrándolos; salta, mastica y le sale un corazón por bocado; al terminar los fardos, lluvia de corazones en abanico.
  - Gatito uiiai (GIF `uiiai.gif`): quieto hasta el primer toque, que lo pone a bailar y guarda `uiiaiActivated` en `eggs.json`; desde entonces aparece bailando. 5 toques en 3 s → fiesta a pantalla completa con `uiiai.mp3` (sin archivo: 20 s con la melodía generada), baila con el GIF (sin giro agregado: el GIF ya gira solo), el fondo cambia de color y a los 4 s sale a pasearse por lugares al azar. 3 toques en la pantalla cortan todo.
  - Abuela con bastón: tambalea; al tocarla se caen el bastón y ella y suena `mala_persona.mp3` una vez. Queda en el piso: no se repite.
  - Cucaracha: camina de lado a lado; al tocarla entran Almendra y Pistacho corriendo (tiras de sprites), la agarran, festejan con la tira de reposo, dicen "¡Nosotros nos encargamos, mami!" saltando y se van. El cartel va arriba y al centro del escenario (4/12): pegado a Almendra a veces se salía de la pantalla.
  - Gatito gris: mira su plato vacío; al tocarlo el plato se llena y él se va cabizbajo mientras suena `melancolico.mp3` (tarda lo que dure el audio; sin archivo, 6 s).
  - Alexa: redonda y blanca; al tocarla se prende el aro celeste de abajo (con un brillo que corre) y suena `no_rey.mp3`; cuando termina el audio se apaga y llueve 8 s en toda la pantalla (sin archivo, el audio dura 11 s).
  - Las piedras (30/11/2026): una chiquita y una grandota; cada una se agrieta y se parte en pedazos al tocarla, con `faaaa_agudo.mp3` (la chica) o `faaaa.mp3` (la grande).
  - Gato que aplaude: gato negro sentado (foto `eggs/gato_negro.webp`, de `gatoNegro.jpg` sin el fondo blanco) y una galletita (emoji); al tocar la galletita vuela hasta él, se cambia por el gato que aplaude y suena `gato_aplauso.mp3`; al terminar vuelve el sentado. Animación `eggs/anim/gato_aplauso.webp`: WebP animado sacado de `gatoMemeAplauso.gif` con el fondo verde quitado (antes de Android 9 queda quieto). Sincronía: el audio saltea sus primeros 170 ms (`EggClip.startMillis`) y arranca cuando el WebP ya se ve; el primer cuadro del WebP dura 320 ms más, así los 4 aplausos del audio caen con las manos.
  - Cafecito: ☕ que, al tocarlo, baila con `cafecito.mp3`; a los 4,45 s lo reemplaza 😊 y a los 9,85 s 🫂, bailando hasta el final (tiempos medidos en Ableton).
  - Hamburguesa: 🍔 que se aplasta y estira al ritmo mientras suena `pefeto.mp3`.
  - Búho enojado: búho verde propio (sin logos) que golpetea el piso con la pata; cada toque lo enoja más, ulula (sonido generado) y te reta con una frase distinta.
  - Naranja: al tocarla llega zumbando una mosca, la naranja se hace dos, se le ponen de ojos y dice "Soy una mosquita". Queda así hasta la próxima apertura.
  - Cassie (30/11/2026): gatita naranja de vestido que pasea libre por todo el ancho (arranca caminando, camina casi siempre y cada tanto se para un ratito o se da vuelta, espejada). En el piso, un jabón (izquierda) y una manzana (derecha). Arranca con 3 moscas dando vueltas (sin manchas: decisión de la persona a cargo). Se le dan tocándolos o arrastrándolos hasta ella: con el jabón se lava (`cassie_burbujas.mp3`), se van las moscas y salen burbujas que suben y explotan; con la manzana come (`cassie_comiendo.mp3`) y le salen corazones. Cada cosa se usa una vez por apertura; queda encontrada con la primera. Tiras de 5 cuadros de 210×224 (`cassie_camina/come/lava.webp`), burbuja de 3 cuadros y mosca de 2, armadas desde `cosas son terminar/imagenes/listo/cassie/` con los pies abajo y la cabeza centrada; se dibujan suavizadas (`SpriteSheet.smooth`).
- Los que tienen audio quedan encontrados apenas se los toca (antes la abuela y Alexa recién contaban al terminar el audio, y si se cambiaba de pestaña no se guardaban).
- Audios en `app/src/main/assets/audios/` (ver `LEEME.txt`). Respetan el silencio de la app; si falta un archivo o el sonido está apagado, todo dura lo mismo sin sonido (`sound/EggClips.kt`).
- Puerta impaciente (reactiva): 3 toques en 2,5 s sobre la misma puerta bloqueada → frase graciosa. El aviso de puerta bloqueada es un cartel no modal que se cierra solo, para poder seguir tocando.
- Pestaña Encontrados: todos (24 desde la v2), con silueta y pista para los que faltan. Nombres, textos y pistas en `ui/eastereggs/EggTexts.kt` (los usa también el Tester).
- Personajes vectoriales con contorno, sombras y partes animadas por separado (patas, colas, antenas, boca, ojos) en `ui/eastereggs/art/`. Se reemplazan dejando `assets/eggs/<archivo>.webp` (nombres en `ui/eastereggs/EggSprite.kt`); con imagen propia se pierden las partes animadas por separado, pero se mantienen los movimientos de conjunto.
- Con animaciones del sistema desactivadas: sin movimientos de reposo, reacciones instantáneas y destello más suave.
- Tester: elegir qué easter egg mostrar (vuelve al calendario, lo arma de cero y baja hasta él; el chip del actual queda marcado) y reiniciar encontrados (también duerme al uiiai).
- Animaciones en `assets/eggs/anim/`, con nombres, cuadros, fps y hacia dónde mira cada tira en `ui/eastereggs/anim/EggAnimations.kt`. Tiras: 48×48 los gatos (12 cuadros quietos, 6 corriendo), 48×32 picotear (4) y 32×32 caminar (24). Lottie con Lottie Compose, GIF con Coil GIF. Si falta un archivo se ve el dibujo vectorial de antes. Pixel art sin suavizado y con la misma escala por píxel entre tiras.
- Android no acepta subcarpetas ni GIF/Lottie/zip en `res/drawable/`: la app usa las copias de `assets/eggs/anim/` y los originales descargados quedan en `cosas son terminar/originales/animaciones/` (fuera de Git). El `.lottie` es un zip: se usa el JSON de adentro.
- Recursos de trabajo: `cosas son terminar/` es local y está en `.gitignore`. Lo que ya se copió a la app va a `audios/listo/` e `imagenes/listo/`.

## Reglas implementadas (Paso 6: pistas y minijuegos)
- Fuente: `docs/listo/pistas_y_escondites_24_d_as.md` (escondites y textos) y `docs/listo/especificaci_n_de_minijuegos_8_puzzles.md` (juegos).
- La pista de cada día es `DayHint` (`model/DayHint.kt`), con `"type"` en `calendario.json`: 8 adivinanzas (`riddle`: versos, pista extra y escondite), 8 ahorcados (`hangman`: palabra, ayuda y escondite) y 8 puzzles (`puzzle`: juego, nivel y escondite). Días 1, 4, 7… adivinanza; 2, 5, 8… puzzle; 3, 6, 9… ahorcado.
- Resolver queda guardado en `DayProgress.hintSolvedAt` (`SolveHintUseCase`) y suena una campanita. Volver a entrar muestra el escondite directo.
- Adivinanza: versos y botón "Ver pista extra". El escondite nunca se muestra (decisión de la persona a cargo); pedir la pista extra es lo que se guarda.
- Ahorcado: la "Ayuda:" se ve solo en la de prueba; en la final no (decisión de la persona a cargo, 30/11/2026, versión 1.0.1). Teclado de 27 letras (con Ñ), los espacios ya visibles, 6 errores. En vez de ahorcado, un muñeco de nieve que pierde gorro, brazos, bufanda y nariz y se derrite (`hint/MeltingSnowman.kt`). Al perder no se muestra la palabra: "Volver a intentar" reinicia sin castigo. Al ganar aparece el escondite.
- Puzzles (`components/puzzle/PuzzleHost.kt`), todos con "Reiniciar tablero", vibración y sonido al acertar:
  - Rompecabezas de intercambio: 3×3 (día 2) y 4×4 con "Ver guía" 2 s (día 14). Arranca sin piezas en su lugar. Imagen: ilustración propia vectorial (noche de nieve con casita, arbolito, regalos, Pistacho y Almendra, `WinterScene.kt`), por decisión de la persona a cargo para no spoilear dibujos.
  - Memotest: 6 pares (día 5) y 8 pares (día 17), con íconos dibujados (gatos, corazón, estrella, mate, fardo, arbolito, regalo). Un par distinto se da vuelta a los 700 ms.
  - Simón: 4 botones con tono propio; de 2 a 4 pasos (día 8) y de 3 a 6, más rápido (día 20). Un error repite la ronda.
  - Conectar pares: 4×4 con 3 pares (día 11) y 5×5 con 4 pares (día 23), tableros fijos con solución verificada por test. Se arrastra desde donde se apoya el dedo, o a toques celda por celda; no se pueden pisar otros caminos.
- La lógica de los juegos es Kotlin puro en `domain/minigames/` (con tests); la pantalla solo guarda el estado del tablero y los tiempos de animación.
- Tester: muestra tipo de pista, escondite y si está resuelta, con "Marcar la pista como resuelta" / "Volver a cerrar la pista".
- Códigos: fauna y flora argentina (lista en `codigos.txt`, en la raíz). La comparación ignora tildes, diéresis y la Ñ (`ÑANDÚ` = `nandu`).

## Videos de los dibujos (30/11/2026)
- El dibujo revelado (detalle del día y detalle del Álbum) tiene "Ver video": se reproduce a pantalla completa y **sin sonido** (Media3, sin pista de audio ni foco de audio).
- Los videos viven en el repo **público** https://github.com/lucapolti-Docente/adviento-videos (decisión de la persona a cargo: más simple), uno por día con el nombre `dia_NN.mp4` en la raíz de `main`. La app lo baja la primera vez por `raw.githubusercontent.com` y lo guarda en `files/videos/`; después anda sin conexión. Un 404 = "todavía no está": cuando se sube el archivo, la app lo encuentra sola, sin reinstalar (GitHub puede tardar unos minutos en mostrar un archivo nuevo).
- Configuración en `local.properties` (fuera de Git): `videos.repo=lucapolti-Docente/adviento-videos`; entra a `BuildConfig`. Si algún día se hace privado, se agrega `videos.token=<clave de solo lectura>` y la app usa la API de contenidos. Sin repo, avisa "Los videos todavía no están conectados".
- Un video ya bajado no se vuelve a pedir: si se reemplaza en el repo, el Tester tiene "Borrar videos descargados".
- Código: `data/video/GitHubVideoRepository.kt`, `domain/usecase/DayVideoPlayback.kt`, `ui/components/video/`.

## Simplificación (29/11/2026)
- Stickers y regalos son **solo físicos**: se sacaron de la app (modelo, JSON, detalle, Tester y su celebración especial). El código del día revela **solo el dibujo**.
- Frases: ocultas por ahora. `AdventDay.phrase` es opcional y se sacó de `calendario.json`; si se vuelve a poner `"phrase"` en un día, aparece arriba de la pista (y en el Tester).

## Reglas implementadas (Paso 4)
- Configurable en Ajustes, sección "Avisos" (menú hamburguesa): prender/apagar y hora del aviso (por defecto 00:00). Las puertas siempre se habilitan a las 00:00; la hora solo mueve el aviso. Se guarda en `app_settings.json`.
- Una sola alarma a la vez: el próximo aviso (`UnlockPolicy.nextReminder`). Al sonar avisa (si los avisos siguen prendidos y la puerta ya está habilitada) y programa la siguiente; después del aviso de la 24 no queda ninguna. Con los avisos apagados no hay alarma.
- `notifications/ReminderController.kt` decide qué programar y reprograma solo al cambiar los ajustes; los receptores trabajan fuera del hilo principal con `goAsync`.
- Se reprograma al abrir la app, al reiniciar el celular, al cambiar hora o zona y al actualizar la app (`notifications/RescheduleReceiver.kt`).
- Alarma exacta con `USE_EXACT_ALARM` (Android 13+) o `SCHEDULE_EXACT_ALARM` (12); si el sistema no la permite, una aproximada que igual despierta al celular.
- Siempre usa el reloj real, aunque el Tester simule otro día. El Tester tiene "Probar aviso en 10 segundos".
- Permiso de avisos (Android 13+): tarjeta en el calendario mientras falten puertas y los avisos estén prendidos, y aviso en Ajustes; la primera vez pide el permiso y después abre los ajustes. "Ahora no" la oculta para siempre.
- Verificado en el emulador (Android 15): alarma exacta para el 1/12 00:00, aviso de prueba recibido y alarma reprogramada después de reiniciar.

## Cómo cargar el contenido real
- Bolitas del arbolito: hojas de 5 bolitas sobre fondo blanco → `python scripts/extraer_bolas.py <carpeta> app/src/main/assets/tree/ornaments`; el paquete de cada día en `TreeCatalog.kt` y su nombre en `strings.xml` (`tree_pack_*`).
- Dibujos: cargados en `app/src/main/assets/drawings/dia_01.jpeg` … `dia_24.jpeg` (copiados de `cosas son terminar/Dibj/N.jpeg`), con títulos en `calendario.json`.
- Animaciones de los easter eggs: `app/src/main/assets/eggs/anim/` (ver `EggAnimations.kt`).
- Personajes de los easter eggs (opcional): `app/src/main/assets/eggs/<archivo>.webp`, con fondo transparente.
- Audios de los easter eggs: `app/src/main/assets/audios/` (lista y uso en `LEEME.txt`).
- Videos de los dibujos: repo https://github.com/lucapolti-Docente/adviento-videos, `dia_NN.mp4` en la raíz de `main` (ver "Videos de los dibujos").
- Códigos, títulos de los dibujos y pistas (y frases, si se vuelven a usar): `app/src/main/assets/calendario.json`. Los vales salen de la ruleta (tipos en `VoucherKind.kt` y `strings.xml`).

## Estética (aprobada en curso)
- Cajitas cuadradas tipo calendario de regalo (referencia local en `ejemplos de estilo/`, fuera de Git): papel rojo, verde y blanco alternado, motivo suave (nieve, rayas, estrellitas), número arriba a la izquierda.
- Estado por detalle: bloqueada = apagada; abierta = esquina doblada; revelada = cinta dorada con moño.
- Formas rectas con esquinas apenas suavizadas; las curvas quedan en detalles (guirnalda, moño). Títulos en Fraunces (OFL, licencia en `assets/licenses/`).
- Colores en `ui/theme/Color.kt`.

## Decidido por la persona a cargo
- Revelación por etapas: al abrir la puerta se ven **la pista y la caja de vales**. **El dibujo se revela con el código del día**, todos los días.
- Stickers y regalos son físicos y no aparecen en la app. El código va escondido junto a ellos.
- Frases ocultas por ahora (puede volver a decidirse).
- Videos sin sonido, en un repo público aparte (más simple que uno privado con clave).
- Se sigue `normas-arquitectura.md`.

## Propuesto por Claude (corregible)
- Comparación de códigos sin distinguir mayúsculas, espacios ni tildes. Sin límite de intentos.
- La puerta N abre el N/12/2026 a las 00:00 de la zona del celular; las atrasadas quedan abiertas, también después del 24.
- Contenido en `assets/calendario.json`; progreso aparte en DataStore con JSON.
- Modo Tester solo en debug y con progreso separado del real.
- minSdk 26, compileSdk 36, un módulo, paquete `com.adviento.calendario`.

## Modelo
```kotlin
AdventDay(day, code, drawing, hint: DayHint, phrase: String? = null, easterEggRef: String? = null)
DayProgress(openedAt, codeValidatedAt, hintSolvedAt, vouchers: List<VoucherKind>?, note, photoUri)
AdventProgress(days, redeemedVouchers: Map<VoucherKind, Int>)  // disponibles = ganados - canjeados
```
`codeValidatedAt` es lo que revela el dibujo. Invariante: 24 días, del 1 al 24, sin repetir; `code` no vacío.

## Paquetes
```text
com.adviento.calendario/
├─ AdvientoApp.kt, AppContainer.kt, MainActivity.kt
├─ core/{helper,constants}
├─ model/
├─ domain/{repository,usecase,time,minigames,tree}
├─ data/{content,progress,video,tree}
├─ domain/eastereggs, data/{eastereggs,settings}
├─ notifications/
├─ sound/
└─ ui/{theme,components,navigation,scaffold,screens,eastereggs}
```

## Entorno (esta PC)
- El Java del PATH es 8: no sirve para Gradle. Usar `C:\Program Files\Android\Android Studio1\jbr` (21).
- SDK: `%LOCALAPPDATA%\Android\Sdk` (API 36). Gradle 8.13 en caché. AVD `Medium_Phone_API_35` (Android 15) funciona.
- `kotlin-lsp` 271.2085.0 en `%LOCALAPPDATA%\Programs\kotlin-lsp`; lanzador en `~/.local/bin/kotlin-lsp.cmd`.
- `uiautomator dump` no responde mientras hay animaciones infinitas (easter eggs): para probarlos, tocar por coordenadas.
