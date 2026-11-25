# Estado y decisiones — 2026-11-25

## Estado
**Paso 1 terminado** (modelo, `calendario.json` mock, DataStore, desbloqueo 00:00, Modo Tester). Próximo: **Paso 2**.
- Debug abre en el Modo Tester; release muestra "Falta poco" hasta el Paso 2.
- El Tester usa su propio progreso y ajustes (`tester_progress.json`, `tester_settings.json`); no hay forma de que la app real use datos del Tester. Si el Paso 2 lo necesita, se agrega un interruptor.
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
