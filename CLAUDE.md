# CLAUDE.md — Calendario de Adviento (Android / Kotlin / Jetpack Compose)

## Visión del producto
App nativa Android en Kotlin y Jetpack Compose pensada para usarse en el celular.
Cada día (del 1 al 24) se habilita a las `00:00` (hora local):
- **Todos los días incluyen:**
  1. **1 dibujo** (se suma al Álbum de Dibujos, con vista ampliada y soporte para foto/nota) y su **video** sin sonido, que se baja de un repo aparte.
  2. **Stickers** (solo físicos; no aparecen en la app). Sin integración con WhatsApp: se descartó.
  3. **Vales** (caja con ruleta: salen 1, 2 o 3 vales al azar que se suman a la pestaña Vales, con cantidad xN y botón Canjear; besos y abrazos son infinitos).
  4. **Frase** del día: oculta por ahora (campo opcional).
  5. **Pista** siempre presente: adivinanza, ahorcado o puzzle que lleva al escondite físico.
- **Revelación con código, todos los días:** al abrir la puerta se ven la pista y la caja de vales. El código del día revela **solo el dibujo**.
- **Regalos físicos:** algunos días hay regalo, pero es físico y no pasa por la app.
- **Easter eggs:** personajes y objetos internos animados que se sortean en cada apertura de la app, reaccionan al tocarlos y se suman a la pestaña **Encontrados**. Los encontrados se pueden volver a jugar en una mini pantalla.
- **Arbolito (v2, desde el 8/12):** pestaña con un pino para decorar; cada puerta abierta del 8 al 24 suma 5 bolitas, un color de guirnalda y uno de luces.

## Reglas de arquitectura y código
- **Idioma:** Código y estructura claros y consistentes; textos de interfaz en español natural/rioplatense.
- **Separación de responsabilidades (no mezclar lógica de fechas/reglas dentro de `@Composable`):**
  - `data/` / `model/`: modelos de datos de los 24 días y repositorio/persistencia local (`DataStore` o `SharedPreferences` + JSON/estructura local).
  - `domain/` / `time/`: lógica de desbloqueo a las `00:00` hora local y **Modo Tester** (simular cualquier día del 1 al 24, forzar desbloqueo, probar códigos y resetear progreso).
  - `notifications/` / `alarm/`: programación de notificaciones/alarmas a las `00:00` (contemplando permisos modernos de Android y reinicio del dispositivo).
  - `domain/eastereggs/`: sorteo por apertura, encontrados y detector de la puerta impaciente; `ui/eastereggs/`: personajes y animaciones.
  - `ui/`: pantallas y componentes modulares en Jetpack Compose (Grilla de 24 puertas, Detalle del día + validación de código, Álbum de Dibujos, Galería de Vales, Encontrados, Arbolito, Avisos).

## Flujo de trabajo esperado
- Antes de generar mucho código en una etapa nueva, proponer brevemente el plan y los archivos a crear/modificar.
- Mantener el proyecto compilable en cada paso y con un dataset inicial de ejemplo (`mock` de 24 días) fácil de reemplazar por el contenido real.

## Normas y estado (leer siempre)
@docs/normas-arquitectura.md
@docs/estado-y-decisiones.md
