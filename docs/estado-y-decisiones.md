# Estado y decisiones — 2026-11-30

## Estado
**Pasos 1 a 6 terminados** (5 = easter eggs, 6 = pistas con minijuegos), más sonidos, 17 easter eggs y videos de los dibujos; revisado y aprobado por la persona a cargo el 30/11. Contenido real cargado (dibujos, códigos, pistas, audios y los primeros 11 videos). Falta: subir los videos que faltan el 5/12, la prueba final y la instalación firmada en el celular.
- Barra inferior: Calendario, Dibujos (`album/` + detalle `drawing/`), Vales (`vouchers/`) y Encontrados (`found/`). El detalle del día, el del dibujo, Avisos y el Tester van sin barra.
- La app abre en el calendario (`ui/screens/calendar/`); cada puerta lleva al detalle del día (`ui/screens/day/`).
- En debug, el ícono de llave abre el Modo Tester. El Tester usa su propio progreso y ajustes (`tester_progress.json`, `tester_settings.json`). Su interruptor "Usar las pruebas en la app" hace que calendario y detalle muestren esos datos, con un aviso; resetear lo apaga. En release no existe ni el Tester ni el interruptor.
- Verificar con `./gradlew assembleDebug testDebugUnitTest lintDebug` (JAVA_HOME = JBR 21). Lint solo avisa de versiones nuevas: se actualizan en bloque cuando convenga.
- Contexto: `paso_a_paso_y_prompts_para_claude_code.md` e `ideas_y_prompt_de_easter_eggs.md` en la raíz del repo
  (otros textos los nombran `paso_a_paso_prompts.md` y `easter_eggs.md`).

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
- Sonidos sintetizados (sin archivos): recetas en `sound/SoundRecipes.kt` con las piezas de `sound/Synth.kt`; `GeneratedSoundEffects` los prepara al arrancar y los reproduce. El silencio se guarda en `app_settings.json` y lo respetan todos (`AppSound` en `AppContainer`).
- Sonidos (30/11/2026): solapa de papel al abrir una puerta disponible, toc-toc en una cerrada, resorte en la puerta impaciente, aviso al prender el sonido, campanita al entrar por primera vez, "bop bop" con código incorrecto, papel que se rompe al tocar la caja de vales, clic (con vibración) por cada porción de la ruleta, "¡ta-da!" al frenar, burbujita por cada vale que aparece, sello al canjear y "¡muac!" con besos y abrazos.
- Si falta el archivo del dibujo, se ve un marcador de lugar con el título.

## Reglas implementadas (Paso 3)
- Álbum: solo dibujos revelados, en orden de día. Nota (en blanco = sin nota) y foto de la galería con permiso persistente; ambas solo para dibujos revelados.
- Vales (rediseño 2026-11-28): no van en `calendario.json`. Al abrir la puerta aparece una caja; al tocarla gira una ruleta 1·2·3 y salen esa cantidad de vales al azar entre los 7 tipos (pueden repetirse): matecito, masaje, 5 minutos de puntitos sin quejarte, peli que quieras ver, actividad sin celulares, juego de mesa y comidita que quieras (`model/VoucherKind.kt`, textos en `strings.xml`). Se guardan apenas salen (`DayProgress.vouchers`); volver a entrar muestra los mismos.
- Pestaña Vales: tarjetas "VALE POR:" agrupadas por tipo con sello xN, botón Canjear con confirmación (resta uno, no se deshace; `AdventProgress.redeemedVouchers`) y "!" con la cláusula de uso responsable. Besos y abrazos son infinitos (∞): se confirman y tiran corazones, pero no se restan. Un tipo en 0 desaparece.
- Tester: muestra los vales del día y "Volver a tirar la ruleta" (cierra la caja otra vez).
- Imágenes con Coil desde `assets/`; si falta el archivo se ve el marcador de lugar.
- La pestaña Stickers y el pack de WhatsApp se quitaron por decisión de la persona a cargo.

## Reglas implementadas (Paso 5: easter eggs)
- Cada apertura de la app (no al rotar) sortea uno de los 16 del sorteo, distinto del anterior (`domain/eastereggs/`). Se guarda en `eggs.json` junto con los encontrados.
- Aparecen solo en el calendario, en un escenario al pie de la grilla (no tapan puertas), pegado al borde de abajo de la pantalla aunque sobre lugar. Al completar la interacción quedan encontrados. Gatos con nombre: **Pistacho** (negro, más chiquito, ojos verdes) y **Almendra** (naranja y blanca).
  - Pistacho: se asoma desde abajo con el Lottie y mira para los costados (después de la subida repite desde el cuadro 24); al tocarlo sale corriendo con su tira de sprites.
  - Palomita: alterna entre picotear y caminar (tiras de sprites); al tocarla entra Almendra corriendo y se la lleva.
  - Cablecito: chisporrotea; al tocarlo, destello blanco en toda la pantalla, chispas, "tuxi" y zumbido.
  - Roma (cabrita marroncita clara): farditos para dar tocándolos o arrastrándolos; salta, mastica y le sale un corazón por bocado; al terminar los fardos, lluvia de corazones en abanico.
  - Gatito uiiai (GIF `uiiai.gif`): quieto hasta el primer toque, que lo pone a bailar y guarda `uiiaiActivated` en `eggs.json`; desde entonces aparece bailando. 5 toques en 3 s → fiesta a pantalla completa con `uiiai.mp3` (sin archivo: 20 s con la melodía generada), baila con el GIF (sin giro agregado: el GIF ya gira solo), el fondo cambia de color y a los 4 s sale a pasearse por lugares al azar. 3 toques en la pantalla cortan todo.
  - Abuela con bastón: tambalea; al tocarla se caen el bastón y ella y suena `mala_persona.mp3` una vez. Queda en el piso: no se repite.
  - Cucaracha: camina de lado a lado; al tocarla entran Almendra y Pistacho corriendo (tiras de sprites), la agarran, festejan con la tira de reposo, dicen "¡Nosotros nos encargamos, mami!" saltando y se van.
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
- Pestaña Encontrados: los 17, con silueta y pista para los que faltan. Nombres, textos y pistas en `ui/eastereggs/EggTexts.kt` (los usa también el Tester).
- Personajes vectoriales con contorno, sombras y partes animadas por separado (patas, colas, antenas, boca, ojos) en `ui/eastereggs/art/`. Se reemplazan dejando `assets/eggs/<archivo>.webp` (nombres en `ui/eastereggs/EggSprite.kt`); con imagen propia se pierden las partes animadas por separado, pero se mantienen los movimientos de conjunto.
- Con animaciones del sistema desactivadas: sin movimientos de reposo, reacciones instantáneas y destello más suave.
- Tester: elegir qué easter egg mostrar (vuelve al calendario, lo arma de cero y baja hasta él; el chip del actual queda marcado) y reiniciar encontrados (también duerme al uiiai).
- Animaciones en `assets/eggs/anim/`, con nombres, cuadros, fps y hacia dónde mira cada tira en `ui/eastereggs/anim/EggAnimations.kt`. Tiras: 48×48 los gatos (12 cuadros quietos, 6 corriendo), 48×32 picotear (4) y 32×32 caminar (24). Lottie con Lottie Compose, GIF con Coil GIF. Si falta un archivo se ve el dibujo vectorial de antes. Pixel art sin suavizado y con la misma escala por píxel entre tiras.
- Android no acepta subcarpetas ni GIF/Lottie/zip en `res/drawable/`: la app usa las copias de `assets/eggs/anim/` y los originales descargados quedan en `cosas son terminar/originales/animaciones/` (fuera de Git). El `.lottie` es un zip: se usa el JSON de adentro.
- Recursos de trabajo: `cosas son terminar/` es local y está en `.gitignore`. Lo que ya se copió a la app va a `audios/listo/` e `imagenes/listo/`.

## Reglas implementadas (Paso 6: pistas y minijuegos)
- Fuente: `docs/pistas_y_escondites_24_d_as.md` (escondites y textos) y `docs/especificaci_n_de_minijuegos_8_puzzles.md` (juegos).
- La pista de cada día es `DayHint` (`model/DayHint.kt`), con `"type"` en `calendario.json`: 8 adivinanzas (`riddle`: versos, pista extra y escondite), 8 ahorcados (`hangman`: palabra, ayuda y escondite) y 8 puzzles (`puzzle`: juego, nivel y escondite). Días 1, 4, 7… adivinanza; 2, 5, 8… puzzle; 3, 6, 9… ahorcado.
- Resolver queda guardado en `DayProgress.hintSolvedAt` (`SolveHintUseCase`) y suena una campanita. Volver a entrar muestra el escondite directo.
- Adivinanza: versos y botón "Ver pista extra". El escondite nunca se muestra (decisión de la persona a cargo); pedir la pista extra es lo que se guarda.
- Ahorcado: teclado de 27 letras (con Ñ), los espacios ya visibles, 6 errores. En vez de ahorcado, un muñeco de nieve que pierde gorro, brazos, bufanda y nariz y se derrite (`hint/MeltingSnowman.kt`). Al perder no se muestra la palabra: "Volver a intentar" reinicia sin castigo. Al ganar aparece el escondite.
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
- Configurable en la pantalla "Avisos" (campanita del calendario): prender/apagar y hora del aviso (por defecto 00:00). Las puertas siempre se habilitan a las 00:00; la hora solo mueve el aviso. Se guarda en `app_settings.json`.
- Una sola alarma a la vez: el próximo aviso (`UnlockPolicy.nextReminder`). Al sonar avisa (si los avisos siguen prendidos y la puerta ya está habilitada) y programa la siguiente; después del aviso de la 24 no queda ninguna. Con los avisos apagados no hay alarma.
- `notifications/ReminderController.kt` decide qué programar y reprograma solo al cambiar los ajustes; los receptores trabajan fuera del hilo principal con `goAsync`.
- Se reprograma al abrir la app, al reiniciar el celular, al cambiar hora o zona y al actualizar la app (`notifications/RescheduleReceiver.kt`).
- Alarma exacta con `USE_EXACT_ALARM` (Android 13+) o `SCHEDULE_EXACT_ALARM` (12); si el sistema no la permite, una aproximada que igual despierta al celular.
- Siempre usa el reloj real, aunque el Tester simule otro día. El Tester tiene "Probar aviso en 10 segundos".
- Permiso de avisos (Android 13+): tarjeta en el calendario mientras falten puertas y los avisos estén prendidos, y aviso en la pantalla "Avisos"; la primera vez pide el permiso y después abre los ajustes. "Ahora no" la oculta para siempre.
- Verificado en el emulador (Android 15): alarma exacta para el 1/12 00:00, aviso de prueba recibido y alarma reprogramada después de reiniciar.

## Cómo cargar el contenido real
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
- Colores en `ui/theme/Color.kt` (Material) y `ui/theme/DoorColors.kt` (cajitas).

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
├─ domain/{repository,usecase,time,minigames}
├─ data/{content,progress,video}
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
