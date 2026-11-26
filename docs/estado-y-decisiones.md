# Estado y decisiones — 2026-11-25

## Estado
**Pasos 1 a 4 terminados**, pendientes de la revisión funcional de la persona a cargo. Próximo: easter eggs (a definir), contenido real e instalación firmada en el celular.
- Barra inferior: Calendario, Dibujos (`album/` + detalle `drawing/`), Vales (`vouchers/`) y Stickers (`stickers/`). El detalle del día, el del dibujo y el Tester van sin barra.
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
- Stickers: los de días revelados, acumulados en packs de hasta 30 (`adviento_1`, `adviento_2`…). Un pack se puede agregar si tiene 3 o más, todos los archivos cumplen las reglas y WhatsApp está instalado.
- Reglas de WhatsApp en `stickers/StickerRules.kt`: sticker WebP 512 × 512 ≤ 100 KB con 1 a 3 emojis; ícono PNG 96 × 96 ≤ 50 KB. La pantalla lista cada archivo con problemas.
- `stickers/StickerContentProvider.kt` expone los packs a WhatsApp (lee el progreso que muestra la app; en debug puede ser el del Tester). `webp` y `png` quedan sin comprimir en el APK.
- Imágenes con Coil desde `assets/`; si falta el archivo se ve el marcador de lugar.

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
- Stickers: los archivos que nombra cada día en `calendario.json` (`stickers/dia_NN_M.webp`), más el ícono `stickers/tray.png`.
- Textos, códigos, vales, regalos, emojis y datos del pack: `app/src/main/assets/calendario.json`.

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
├─ notifications/   (Paso 4)
├─ stickers/        (Paso 3)
└─ ui/{theme,components,navigation,scaffold,screens}
```
Paso 1 incluye una sola pantalla: `ui/screens/tester/`.

## Entorno (esta PC)
- El Java del PATH es 8: no sirve para Gradle. Usar `C:\Program Files\Android\Android Studio1\jbr` (21).
- SDK: `%LOCALAPPDATA%\Android\Sdk` (API 36). Gradle 8.13 en caché. AVD sin probar.
- `kotlin-lsp` 271.2085.0 en `%LOCALAPPDATA%\Programs\kotlin-lsp`; lanzador en `~/.local/bin/kotlin-lsp.cmd`.
- WhatsApp: 3 a 30 stickers por pack; con más de uno por día pueden hacer falta varios packs.
