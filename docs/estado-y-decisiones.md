# Estado y decisiones — 2026-11-25

## Estado
**Pasos 1 a 5 terminados** (Paso 5 = easter eggs), pendientes de la revisión funcional de la persona a cargo. Próximo: contenido real e instalación firmada en el celular.
- Barra inferior: Calendario, Dibujos (`album/` + detalle `drawing/`), Vales (`vouchers/`) y Encontrados (`found/`). El detalle del día, el del dibujo, Avisos y el Tester van sin barra.
- La app abre en el calendario (`ui/screens/calendar/`); cada puerta lleva al detalle del día (`ui/screens/day/`).
- En debug, el ícono de llave abre el Modo Tester. El Tester usa su propio progreso y ajustes (`tester_progress.json`, `tester_settings.json`). Su interruptor "Usar las pruebas en la app" hace que calendario y detalle muestren esos datos, con un aviso; resetear lo apaga. En release no existe ni el Tester ni el interruptor.
- Verificar con `./gradlew assembleDebug testDebugUnitTest lintDebug` (JAVA_HOME = JBR 21). Lint solo avisa de versiones nuevas: se actualizan en bloque cuando convenga.
- Contexto: `paso_a_paso_y_prompts_para_claude_code.md` e `ideas_y_prompt_de_easter_eggs.md` en la raíz del repo
  (otros textos los nombran `paso_a_paso_prompts.md` y `easter_eggs.md`).

## Reglas implementadas (Paso 1)
- Una puerta abierta sigue abierta aunque después se atrase el reloj.
- El código solo se valida con la puerta abierta; uno incorrecto no cambia nada. Abrir, validar y canjear no pisan fechas previas.
- El vale se canjea sin código y puede volver a `Disponible`.
- Progreso ilegible: se guarda una copia `*.corrupt-*.bak` junto al archivo y se arranca de cero.
- Contenido inválido: la pantalla muestra el motivo en vez de cerrarse.
- Dibujos y stickers del mock son rutas de assets todavía inexistentes.

## Reglas implementadas (Paso 2)
- Puerta bloqueada: aviso con la fecha si falta un día o más; si falta menos, horas y minutos redondeados hacia arriba.
- Puerta disponible: levanta la solapa (450 ms) y abre el día; con animaciones del sistema desactivadas, abre directo.
- Al entrar al día se registra la apertura; suena solo la primera vez.
- Código correcto: lluvia dorada (sin regalo) o papelitos de colores (con regalo) y la vista baja hasta lo revelado. El regalo va primero.
- Sonidos sintetizados en `sound/GeneratedSoundEffects.kt` (reemplazables); el silencio se guarda en `app_settings.json`.
- Dibujos y stickers muestran un marcador de lugar con el título hasta que existan los archivos.

## Reglas implementadas (Paso 3)
- Álbum: solo dibujos revelados, en orden de día. Nota (en blanco = sin nota) y foto de la galería con permiso persistente; ambas solo para dibujos revelados.
- Vales: los de puertas abiertas, separados en disponibles y canjeados.
- Imágenes con Coil desde `assets/`; si falta el archivo se ve el marcador de lugar.
- La pestaña Stickers y el pack de WhatsApp se quitaron por decisión de la persona a cargo; los stickers se ven en el detalle del día.

## Reglas implementadas (Paso 5: easter eggs)
- Cada apertura de la app (no al rotar) sortea uno de los 9 del sorteo, distinto del anterior (`domain/eastereggs/`). Se guarda en `eggs.json` junto con los encontrados.
- Aparecen solo en el calendario, en un escenario al pie de la grilla (no tapan puertas). Al completar la interacción quedan encontrados. Gatos con nombre: **Pistacho** (negro, más chiquito, ojos verdes) y **Almendra** (naranja y blanca).
  - Pistacho: se asoma desde abajo con el Lottie y mira para los costados (después de la subida repite desde el cuadro 24); al tocarlo sale corriendo con su tira de sprites.
  - Palomita: alterna entre picotear y caminar (tiras de sprites); al tocarla entra Almendra corriendo y se la lleva.
  - Cablecito: chisporrotea; al tocarlo, destello blanco en toda la pantalla, chispas, "tuxi" y zumbido.
  - Roma (cabrita marroncita clara): farditos para dar tocándolos o arrastrándolos; salta, mastica y le sale un corazón por bocado; al terminar los fardos, lluvia de corazones en abanico.
  - Gatito uiiai (GIF `uiiai.gif`): quieto hasta el primer toque, que lo pone a bailar y guarda `uiiaiActivated` en `eggs.json`; desde entonces aparece bailando. 5 toques en 3 s → fiesta a pantalla completa con `uiiai.mp3` (sin archivo: 20 s con la melodía generada), baila con el GIF (sin giro agregado: el GIF ya gira solo), el fondo cambia de color y a los 4 s sale a pasearse por lugares al azar. 3 toques en la pantalla cortan todo.
  - Abuela con bastón: tambalea; al tocarla se caen el bastón y ella y suena `mala_persona.mp3` una vez. Queda en el piso: no se repite.
  - Cucaracha: camina de lado a lado; al tocarla entran Almendra y Pistacho corriendo (tiras de sprites), la agarran, festejan con la tira de reposo, dicen "¡Listo, todo bien!" saltando y se van.
  - Gatito gris: mira su plato vacío; al tocarlo el plato se llena y él se va cabizbajo mientras suena `melancolico.mp3` (tarda lo que dure el audio; sin archivo, 6 s).
  - Alexa: redonda y blanca; al tocarla se prende el aro celeste de abajo (con un brillo que corre) y suena `no_rey.mp3`; cuando termina el audio se apaga y llueve 8 s en toda la pantalla (sin archivo, el audio dura 11 s).
- Audios en `app/src/main/assets/audios/` (ver `LEEME.txt`). Respetan el silencio de la app; si falta un archivo o el sonido está apagado, todo dura lo mismo sin sonido (`sound/EggClips.kt`).
- Puerta impaciente (reactiva): 3 toques en 2,5 s sobre la misma puerta bloqueada → frase graciosa. El aviso de puerta bloqueada es un cartel no modal que se cierra solo, para poder seguir tocando.
- Pestaña Encontrados: los 10, con silueta y pista para los que faltan.
- Personajes vectoriales con contorno, sombras y partes animadas por separado (patas, colas, antenas, boca, ojos) en `ui/eastereggs/art/`. Se reemplazan dejando `assets/eggs/<archivo>.webp` (nombres en `ui/eastereggs/EggSprite.kt`); con imagen propia se pierden las partes animadas por separado, pero se mantienen los movimientos de conjunto.
- Con animaciones del sistema desactivadas: sin movimientos de reposo, reacciones instantáneas y destello más suave.
- Tester: elegir qué easter egg mostrar (vuelve al calendario, lo arma de cero y baja hasta él; el chip del actual queda marcado) y reiniciar encontrados (también duerme al uiiai).
- Animaciones en `assets/eggs/anim/`, con nombres, cuadros, fps y hacia dónde mira cada tira en `ui/eastereggs/anim/EggAnimations.kt`. Tiras: 48×48 los gatos (12 cuadros quietos, 6 corriendo), 48×32 picotear (4) y 32×32 caminar (24). Lottie con Lottie Compose, GIF con Coil GIF. Si falta un archivo se ve el dibujo vectorial de antes. Pixel art sin suavizado y con la misma escala por píxel entre tiras.
- Se movieron desde `res/drawable/animaciones/` porque Android no acepta subcarpetas ni GIF/Lottie/zip en `res/drawable/`. El `.lottie` es un zip: se usa el JSON de adentro.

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
- Dibujos: `app/src/main/assets/drawings/dia_01.webp` … `dia_24.webp` (o cambiar la ruta en `calendario.json`). Cualquier formato que Android lea sirve; se ven cuadrados.
- Stickers: los archivos que nombra cada día en `calendario.json` (`stickers/dia_NN_M.webp`); por ahora solo se listan con su descripción.
- Animaciones de los easter eggs: `app/src/main/assets/eggs/anim/` (ver `EggAnimations.kt`).
- Personajes de los easter eggs (opcional): `app/src/main/assets/eggs/<archivo>.webp`, con fondo transparente.
- Audios de los easter eggs: `app/src/main/assets/audios/` (`mala_persona.mp3`, `melancolico.mp3`, `uiiai.mp3`, `no_rey.mp3`).
- Textos, códigos, vales y regalos: `app/src/main/assets/calendario.json`.

## Estética (aprobada en curso)
- Cajitas cuadradas tipo calendario de regalo (referencia local en `ejemplos de estilo/`, fuera de Git): papel rojo, verde y blanco alternado, motivo suave (nieve, rayas, estrellitas), número arriba a la izquierda.
- Estado por detalle: bloqueada = apagada; abierta = esquina doblada; revelada = cinta dorada con moño.
- Formas rectas con esquinas apenas suavizadas; las curvas quedan en detalles (guirnalda, moño). Títulos en Fraunces (OFL, licencia en `assets/licenses/`).
- Colores en `ui/theme/Color.kt` (Material) y `ui/theme/DoorColors.kt` (cajitas).

## Decidido por la persona a cargo
- Revelación por etapas: al abrir la puerta se ven **pista, frase y vale**. **Dibujo y stickers se revelan con un código, todos los días**, haya o no regalo.
- Si hay regalo físico, es opcional y el mismo código del día dispara su celebración.
- El código va escondido junto al dibujo y los stickers físicos.
- Se sigue `normas-arquitectura.md`.

## Propuesto por Claude (corregible)
- Comparación de códigos sin distinguir mayúsculas ni espacios. Sin límite de intentos.
- La puerta N abre el N/12/2026 a las 00:00 de la zona del celular; las atrasadas quedan abiertas, también después del 24.
- Contenido en `assets/calendario.json`; progreso aparte en DataStore con JSON.
- Modo Tester solo en debug y con progreso separado del real.
- minSdk 26, compileSdk 36, un módulo, paquete `com.adviento.calendario`.

## Modelo
```kotlin
AdventDay(day, code, drawing, stickers, voucher, phrase, hint,
          gift: PhysicalGift? = null, easterEggRef: String? = null)
PhysicalGift(description)
DayProgress(openedAt, codeValidatedAt, voucherRedeemedAt, note, photoUri)
```
`codeValidatedAt` es lo que revela dibujo y stickers. Invariante: 24 días, del 1 al 24, sin repetir; `code` no vacío; al menos un sticker.

## Paquetes
```text
com.adviento.calendario/
├─ AdvientoApp.kt, AppContainer.kt, MainActivity.kt
├─ core/{helper,constants}
├─ model/
├─ domain/{repository,usecase,time}
├─ data/{content,progress}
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
