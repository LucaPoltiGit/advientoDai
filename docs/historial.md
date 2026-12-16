# Historial de sesiones

Lo que se hizo en cada sesión, de la más nueva a la más vieja. El detalle técnico y las reglas vigentes están en `estado-y-decisiones.md`.

## 16/12/2026 — Siete easter eggs nuevos

- 123 pato, Cuando alguien me amaba, Juan Carlos, La calabaza, Perry, Nonono el coco no y ¿Tú sabes cómo salir de aquí? Detalle en `estado-y-decisiones.md` ("Easter eggs de diciembre").
- Casa: "Guardar todo" y mesadas más bajas.

## 15/12/2026 (segunda parte) — Respuestas de la persona a cargo

- **Casa:** ventanita con la pared y el piso del ambiente, entrada y bucle, para 25 muebles. Con un habitante elegido lo usa; sin nadie, opciones. Tamaño de cada ambiente a elección. Ducha con vidrios transparentes.
- **Arbolito como mueble 27**, con la decoración real de su pestaña.
- **El juego se llama AlmePist.** Moneda dibujada (`Moneda.jpg`) en niveles, menú y máquina.
- **Oscar** con sus tres hojas (camina, come, contento); se borró el dibujo vectorial.
- **Arreglos vistos al probar:** agujero en la mesita de luz, rayitas en el piso, y el nombre y "Otra vez" de la mini pantalla de Encontrados, que no se leían en oscuro.
- **Documentos:** `faltantes.md` rehecho con las respuestas, los pendientes en orden y los prompts de muebles viejos y adornitos.

## 15/12/2026 — Revisión del juego y arreglos

La persona a cargo jugó los 9 niveles y pasó una lista de correcciones. Detalle en `estado-y-decisiones.md` ("Arreglos del 15/12").
- **Juego:** fondo dibujado en el menú de niveles, tanque de agua sin blanco, sin faroles de adorno, rampitas en la máquina y tres botones al terminar un nivel.
- **Casa:** ventanita con la animación de cada mueble (8 de 26). Fuera los globitos, los textos y la pose de esperar.
- **Otros:** "Calendario" después de "Ir al arbolito", el gatito gris que vuelve y "Animales del santu".
- **Menú hamburguesa, Ajustes con tema Colorido y pantalla Juegos de pistas;** barra con Juego y Casa desde el 16. Todos los colores en un solo archivo.
- **Documentos:** `faltantes.md` reúne preguntas, prompts (moneda, Oscar, 18 muebles) y los 46 archivos de sonido; reemplaza a `revisar.md` y `juego-16/sonidos.md`.

## 13/12/2026 — Lista de pendientes del juego y la casa (trabajo autónomo)

Lo que hay que decidir quedó en `docs/revisar.md` (ahora en `docs/faltantes.md`). Los puntos 8, 10 y 11 no se tocaron (dependen de ella).
- **1. Decoración del cuarto:** manija de la heladera y patas de la pileta arregladas en el recorte.
- **9. Ambientes más anchos:** se recorren de costado arrastrando el piso; el panel se puede ocultar.
- **2 y 3. Habitantes:** Dai, Pistacho y Almendra caminan, van adonde se toca, usan los muebles y muestran un globito.
- **4. Sonidos:** lista de nombres de archivo en `docs/juego-16/sonidos.md` (ahora en `docs/faltantes.md`); la app usa sonidos generados mientras falten.
- **5. Menú del juego:** 9 niveles que se habilitan con su puerta, monedas guardadas al ganar (`docs/juego-16/menu.md`).
- **6. Máquina de monedas:** pachinko que cambia monedas por muebles; la casa muestra solo los ganados (`docs/juego-16/maquina.md`).
- **7. Atajo en la barra:** "Juego" (control de consola) entre Arbolito y Dibujos, desde el 16/12. Con 6 entra en una línea (las etiquetas se achican solas). Las imágenes del juego y la casa pasaron a `src/main/assets` para que anden en la final.

## 12/12/2026 — Casa para decorar (versión de prueba)

Primero se hizo el commit del juego (`2e36a6c`). La casa queda sin commit, para revisarla antes.

**Quedó para la próxima:** arreglar las patas de la pileta y la manija de la heladera, que quedó transparente (causas probables y cómo revisarlas en `docs/juego-16/casa.md`, "Pendiente").

- **Ambientes:** dormitorio, living y cocina, estudio, baño y patio, cada uno con su cuadrícula de piso y su pared (rayas rosas, lunares, boiserie verde, azulejos; el patio con cielo y cerca). Vista de casita de muñecas cortada.
- **Muebles:** los 26 de las hojas recortados con `scripts/preparar_casa.py` (4 vistas cada uno, sin fondo ni sombra). La torre de los gatos usa solo frente y espalda (la hoja es la vieja); el palto, una sola vista.
- **Cómo funciona:** tocar un mueble de la caja lo pone; arrastrarlo lo mueve (verde si entra, rojo si no); elegido se puede girar o guardar. La tele va en la pared. Piso a elección en cada ambiente, con lugar para las texturas.
- Probado en el emulador: poner, mover, girar, guardar, piso y los cinco ambientes. 246 tests sin fallas (13 nuevos de las reglas de la casa); lint solo avisa de versiones.
- **Después de su revisión:** había fondo blanco entre los barrotes de las sillas, en el mimbre de la silla huevito, entre la manija y la heladera, entre las ramas del palto y en la pileta: ahora se sacan también los huecos chicos en esos muebles. Al girar, algunos muebles cambiaban de tamaño (sillón de dos, inodoro, reposera, placar) porque cada vista se estiraba hasta llenar sus celdas: ahora todas usan la escala del frente. Se confirmó que se usan las hojas nuevas (solo la estación de gatos es la "(-)").
- **Segunda revisión:** en la base de la cocina, la heladera, el lavarropas, el placar, la mesada, el palto, el escritorio, la silla huevito, la mesa de encuadernar y entre las patas y los barrotes de la mesa quedaba la sombra gris de las hojas. El script ahora la saca (`drop_shadow`), cuidando las partes grises de verdad (base de la torre de gatos, cama de gato, vidrio del espejo).
- Detalle en `docs/juego-16/casa.md`.

## 12/12/2026 — Imágenes de los escenarios y objetos en los 9 niveles

La sesión anterior se cortó mientras ponía las imágenes nuevas: ya estaban recortadas (escenarios B y C, cajas, botones, persiana, meta, farol, corazones, Pelusa y efectos) y el código las usaba, pero quedaban 2 tests rotos y faltaba revisar los niveles.

- **Tests rotos:** los dos eran nuevos y no se habían llegado a correr. El de la Pelusa como escalón tenía mal los controles. El de la torre de frágiles mostró un problema real: un golpe en el aire rompía dos cajas. Ahora **un golpe rompe una sola frágil**, la más cercana a la altura del golpe (test nuevo).
- **Revisión de los 9 niveles** en el emulador, enteros y a tamaño de juego: todas las piezas en su lugar, sin recortes ni huecos. Arreglos:
  - **Dos lunas** en los techos: el cielo se repetía espejado. Ahora es una sola copia que se corre a lo largo del nivel.
  - **Depósito:** la caja para empujar y las estanterías se confundían con las cajas del fondo. Una bruma clara entre el decorado y el nivel las separa.
  - **Pozos del patio:** abajo del piso se veía el cielo o el pueblo. Ahora llevan sombra y se leen como pozo.
- El texto del Tester ya no dice que los objetos son dibujos provisorios (solo la moneda).
- Verificación: `./gradlew assembleDebug testDebugUnitTest lintDebug` sin errores (233 tests, 17 avisos de versiones). **Sin commit todavía.**

### Después de que ella lo probó en la compu
- Teclado en el juego (flechas, arriba salta, espacio pega) para jugar en el emulador.
- Frágiles con su forma (se veían angostas), moneda del 17 que se agarraba sin las cajas, farol del 21 al lado de la meta.
- Depósito: sin el fondo medio (cajas flotando) y con el fondo lejano apoyado en el piso.
- Techos: sin bordes blancos en bloques, plataformas y adornos; la chimenea se apila como una chimenea alta; los pozos ya no muestran dónde termina el fondo medio. La chimenea de adorno perdió el humito (era gris claro y se iba con el recorte).

**Pendiente:** probar los niveles jugando y ajustar, la moneda y la máquina, guardar las monedas, la casa, sonidos y desbloqueo por fecha, y pasar las imágenes a `src/main/assets`.

---

## 10/12/2026 — Muebles, monedas y los 9 niveles del juego del 16

**Decidido por la persona a cargo:** cada nivel tiene 3 monedas y cada moneda da un mueble con animación. Son 27, con su lista y su orden. Las hojas de los muebles llevan 4 vistas en 2×2 (frente, espalda y los dos costados), para poder girarlos en la casa. La primera, `Cama.jpg`, salió bien y es la referencia para las demás.

- `docs/juego-16/prompts-muebles.md`: los 26 prompts que faltan, con nombre de archivo, ambiente y lugar en la casa. Las animaciones van después.
- Los 9 niveles, en 3 ambientes, se van complicando. Se diseñaron con `scripts/niveles_juego16.py`, que los dibuja para revisarlos. Detalle en `docs/juego-16/niveles.md`.
- Motor: monedas (`o`), ambiente de cada nivel y la Pelusa que vuelve a los 10 s.
- Pantalla: selector de nivel en el Tester, monedas en el HUD y en el cartel final. La moneda va en vectores hasta que llegue su imagen.
- Tests nuevos: reglas de los 9 niveles, monedas, la Pelusa que vuelve, la caja que cae al romper la frágil, la caja que queda arriba de otra y la Pelusa aturdida sobre el botón.
- Verificación: `./gradlew assembleDebug testDebugUnitTest lintDebug` sin errores (17 avisos de versiones). **Sin commit todavía.**

**Pendiente:** probar los niveles jugando, recortar los escenarios B y C, la moneda y la máquina, y guardar las monedas juntadas.

---

## 8/12/2026 — Versión 1.3.0 y juego del 16 (versión de prueba)

**Versión 1.3.0** (`versionCode` 5): botones del arbolito en vertical, barra inferior en una línea, "Recargar video" y Juegos en Encontrados. Detalle en `estado-y-decisiones.md` ("Actualización 1.3.0").

### Diseño del juego del 16
Se desbloquea el 16/12: un plataformero 2D con puzzles para el celular acostado, con un nivel por día del 16 al 24 (9 niveles). Cada nivel ganado da muebles para una casita vacía; ahí el personaje camina adonde se toca y, al tocar un mueble, se abre un cartelito con la animación de usarlo.

Lo que decidió la persona a cargo:
- Se elige personaje al empezar (Dai, Luca, Pistacho o Almendra), **todos con las mismas habilidades**.
- "Wait" es lo que hacen si se quedan quietos un rato.
- Pocas mecánicas que se van complicando: **cajas para empujar, botones de piso con puertas y enemigos**. La palanca queda para después.
- Un solo fondo o, como mucho, tres.
- La meta es una **caja de muebles cerrada**.
- Ella dibuja todas las imágenes; Claude arma los niveles y las mecánicas.
- Muebles con animación (más de uno por día, y algunos chiquitos sin animación): ver la lista en `juego-16/lista-de-imagenes.md`.

Propuesto por Claude, **falta confirmar**: casa de 5 ambientes en fila (baño, dormitorio, living-comedor, cocina y estudio), vista 3/4 frontal tipo casa de muñecas, y Pistacho y Almendra paseando solos por la casa. Sumado por Claude: cajas frágiles que se rompen de un golpe y la Pelusa como enemigo.

### Documentos nuevos (`docs/juego-16/`)
- `lista-de-imagenes.md`: todo lo que hay que dibujar (personajes, escenarios, objetos, casa y muebles), con prompts de ejemplo y qué muebles van cada día.
- `prompts-escenario.md`: 24 prompts que se pueden pegar solos para los fondos, bloques, decoraciones, objetos, la Pelusa y los efectos de los escenarios A (patio nevado), B (depósito de mudanzas) y C (techos de noche).

### Versión de prueba (solo en "Adviento (prueba)")
- Tester → "Probar juego del 16": elegir personaje y jugar un nivel de prueba en el patio nevado (escenario A), en horizontal y a pantalla completa.
- Motor propio en Kotlin puro con tests: caminar, saltar (con margen al dejar un borde y salto apretado un poco antes de caer), golpe, empujar cajas, botones y puertas, cajas frágiles, la Pelusa, faroles de guardado y 3 corazones.
- Las imágenes se recortan con `scripts/preparar_juego16.py`. Los objetos que todavía no tienen imagen (cajas, botones, puertas, Pelusa, meta, farol y corazones) están dibujados en vectores.

### Arreglos después de probarlo en su celular
- **Se corría al estar quieto:** en las hojas, los dibujos no están a la misma distancia que las celdas parejas (cada ~275-283 px y no cada 288). Ahora el script mide la separación real de cada hoja y alinea cada cuadro según eso.
- **El fondo saltaba al darse vuelta:** la cámara se adelanta hacia donde mira el personaje; ahora ese cambio es suave (algo más de medio segundo).
- **Restos de blanco:** huecos blancos encerrados (entre las patas de Pistacho, entre las tablas de la cerca, en el trineo, el cartel, el buzón y la leña). En Almendra no se sacan, por su pelaje blanco.
- **Luca con pedazos de otro cuadro** en el golpe y el cello: ahora cada dibujo se separa por su silueta y no por celdas parejas.
- **Almendra sentada parecía más grande:** su hoja de espera se achica al 80 %.
- Ningún error era de las imágenes: los tres eran del recorte o de la cámara.

### Verificación
`./gradlew assembleDebug testDebugUnitTest lintDebug` sin errores (lint: 17 avisos de versiones nuevas). Probado en el emulador; los últimos arreglos se revisaron sobre las imágenes recortadas. APK de prueba: `app/build/outputs/apk/debug/app-debug.apk`. **Sin commit todavía.**

### Pendiente del juego
1. Imágenes que faltan (las va haciendo ella): objetos, Pelusa, efectos, escenarios B y C, casa y muebles.
2. Los 9 niveles reales (16 al 24).
3. La casa: cuartos, muebles para acomodar, el personaje que camina y los cartelitos con animación.
4. Sonidos, guardar el progreso y desbloquear el 16/12 (y un nivel por día).
5. Pasar las imágenes de `src/debug/assets` a `src/main/assets` antes del APK final.
6. Confirmar la vista y los ambientes de la casa antes de pedir los muebles.
7. Revisar que estén todos los videos en el repo (el 5/12 faltaban los días 9-14 y 17-23).

---

## 3/12/2026 — Actualización v2 (versión 1.1.0)

Versión **1.1.0** (`versionCode` 3). Se instala encima de la 1.0.1 que ella ya usa: el `applicationId` y la firma son los mismos, y no se tocó nada de lo guardado (`progress.json`, `eggs.json` y `app_settings.json` siguen igual). Commit principal: `6aca621`.

Especificación original: `docs/listo/especificaci_n_actualizaci_n_v2_arbolito_visor_easter_eggs.md`. El detalle técnico de cada parte está en `docs/estado-y-decisiones.md`.

### 1. Arbolito (pestaña nueva)
- La pestaña aparece recién cuando se habilita la puerta del 8/12. Hasta ese día la barra queda igual que en la 1.0.1.
- Es un pino propio de 5 pisos, inspirado en `Arbol 1.jpg`, en un living con pared a rayas y piso de madera.
- Hay 17 paquetes, del día 8 (navidad) al 24 (navidad2, "Nochebuena"). Cada uno trae 5 bolitas, 1 color de guirnalda y 1 de luces, y se gana **al abrir la puerta de ese día**.
- Las 85 bolitas se sacaron de las hojas de 5 con `scripts/extraer_bolas.py`.
- Herramientas:
  - **Bolitas:** cada una se cuelga una sola vez y se puede arrastrar para moverla.
  - **Guirnalda:** lápiz libre en 3 grosores.
  - **Luces:** lápiz libre de un solo grosor, con lamparitas que titilan.
  - **Goma.**
  - **Deshacer:** hasta 50 pasos.
  - **Prender y apagar las luces.**
  - **Apagar la luz del cuarto:** modo noche, en el que las luces brillan, tiñen la pared y la estrella se ilumina.
- **Correcciones pedidas:**
  - Bolitas, guirnalda y luces solo se pueden poner sobre el árbol. Se permite que se salgan un poquito, pero en la pared no.
  - En la puertita del día, después de abrir la caja de regalo, aparece "Para el arbolito" con las 5 bolitas y los colores nuevos.
- **Error arreglado:** la tarjeta "Para el arbolito" solo aparecía al salir y volver a entrar. Ahora sale apenas terminan de mostrarse los vales.
- Todo se guarda solo, en `tree.json`. El Tester tiene su propio arbolito, que se borra al resetear las pruebas.

### 2. Vales especiales
- **Día 8:** no hay ruleta. Aparece "¡Es momento de armar el arbolito!", se guarda un vale de cada uno de los 7 tipos y la app lleva sola a la pestaña del arbolito. Al volver al día se ven los 7 vales.
- **Día 24:** la ruleta gira como siempre y además suma un vale de cada tipo.

### 3. Mini pantalla en Encontrados
- Tocar un easter egg ya encontrado abre un celular dibujado donde se puede jugar igual que en el calendario.
- El destello, la lluvia, la fiesta del uiiai y el boliche quedan dentro del marco. Ahí no se guarda nada.
- "Otra vez" lo reinicia; "Cerrar" o tocar afuera lo cierra.
- La puerta impaciente se prueba con una puerta cerrada.

### 4. Easter eggs nuevos (parte 3)
Ahora hay 24 en Encontrados. Las imágenes se prepararon con `scripts/preparar_easter_eggs_v2.py`, que separa los cuadros, saca los fondos y arma las tiras. Los originales están en `cosas son terminar/imagenes/listo/easter_eggs_v2/`.

| Easter egg | Qué hace |
|---|---|
| ASMR | Auriculares rosas: al tocarlos suena `pelotuda` y vibran y saltan con notitas. |
| Gato baile | Gato blanco sentado: al tocarlo baila con `baile.gif` 10 s. |
| Le chupa | Carpincho echado que pestañea. Se le da el mate (tocando o arrastrando), suena `le_chupa` y toma. |
| Oscar | Oveja de boina que pasea, se agacha y come pasto. Al tocarla "habla" mientras suena `oscar`. |
| Pedrope | Mapache que pasea y se sienta. El equipo de música pone `pedrope`, el mapache baila en el círculo y la pantalla se llena de luces de boliche. Tocarlo otra vez lo apaga. |
| Piano | Una octava de do a do con sostenidos; cada tecla suena al apoyarla. |
| Planta | Girasol que baila. Al regarlo con la regadera se marchita y queda así hasta la próxima apertura. |

**Detalles:**
- `pelotuda.mp3` en realidad era Ogg Opus: se pasó a mp3 de verdad.
- El GIF de Pedro quedó sin el fondo negro y pesa menos (de 8,9 MB a 0,7 MB).

### 5. Ordenamiento
- Los documentos viejos y la especificación de la v2 pasaron a `docs/listo/`.
- Los originales ya usados (bolitas del arbolito, easter eggs) pasaron a `cosas son terminar/imagenes/listo/`.
- Se actualizaron `CLAUDE.md`, `docs/estado-y-decisiones.md` y `assets/audios/LEEME.txt`.

### Verificación
- Todo se probó en el emulador, en el calendario y en la mini pantalla.
- `./gradlew assembleDebug testDebugUnitTest lintDebug`: 198 tests sin fallas (1 salteado). Lint da 17 avisos, todos de versiones nuevas.
- **APK final:** `app/build/outputs/apk/release/app-release.apk`, 1.1.0, firmado, sin Tester y con el arbolito escondido hasta el 8.
- **APK de prueba:** `app/build/outputs/apk/debug/app-debug.apk`. Se instala aparte como "Adviento (prueba)" y trae el Tester.

---

## 30/11/2026 — Etapa 1 terminada (versión 1.0.1)

Primera versión completa, instalada en su celular.

### Lo que quedó hecho
- **Calendario:** 24 cajitas tipo papel de regalo. La puerta N se abre el N/12 a las 00:00. La bloqueada avisa cuánto falta (y hace "toc, toc"); la disponible levanta la solapa con sonido de papel.
- **Detalle del día:** pista y caja de vales con ruleta (1, 2 o 3 vales al azar, con clic por porción y "¡ta-da!"). El código revela el dibujo con una lluvia de papelitos.
- **Pistas con juego:** 8 adivinanzas (con pista extra), 8 ahorcados con un muñeco de nieve que se derrite y 8 puzzles (rompecabezas, memotest, Simón y conectar pares, dos niveles cada uno). Al resolver el ahorcado o el puzzle aparece el escondite.
- **Contenido real:** códigos de fauna y flora argentina (`codigos.txt`, se aceptan con o sin tildes), pistas y escondites, y los 24 dibujos con título.
- **Videos de los dibujos:** "Ver video" en el dibujo revelado (día y Álbum), a pantalla completa y sin sonido. Se bajan del repo público https://github.com/lucapolti-Docente/adviento-videos y quedan guardados en el celular.
- **Dibujos:** álbum de los revelados, vista grande, nota y foto de la galería.
- **Vales:** tarjetas "VALE POR:" con cantidad xN, Canjear con confirmación (sello) y cláusula de uso responsable; besos y abrazos infinitos (con "¡muac!" y corazones).
- **Easter eggs (16):** en cada apertura sale uno distinto, pegado al pie del calendario: Pistacho, palomita + Almendra, cablecito "tuxi", Roma, gatito uiiai, abuela, cucaracha ("¡Nosotros nos encargamos, mami!"), gatito gris, Alexa, las piedras, gato que aplaude (sincronizado con el audio), cafecito, hamburguesa, búho enojado y naranja-mosquita; además, la puerta impaciente. Se cuentan como encontrados apenas se los toca. Pestaña Encontrados con silueta y pista para los que faltan.
- **Sonidos:** generados por la app (puertas, código, caja y ruleta, canje, minijuegos, búho, mosca) más los audios de los easter eggs; todo respeta el botón de silencio.
- **Avisos:** notificación cuando se habilita cada puerta, con hora configurable. Sobrevive a reinicios del celular.
- **Modo Tester** (solo en la versión de prueba): simular días, forzar puertas, probar códigos, ver la app con esos datos, probar el aviso, elegir easter egg y borrar los videos bajados.
- **Se sacó:** el pack de stickers para WhatsApp; stickers y regalos son solo físicos; las frases están ocultas.
- **Calidad:** 176 tests en verde, lint sin errores (solo avisa de versiones nuevas).
