# CLAUDE.md — Calendario de Adviento (Android / Kotlin / Jetpack Compose)

## Visión del producto
App nativa Android en Kotlin y Jetpack Compose pensada para usarse en el celular.
Cada día (del 1 al 24) se habilita a las `00:00` (hora local):
- **Todos los días incluyen:**
  1. **1 dibujo** (se suma al Álbum de Dibujos, con vista ampliada y soporte para foto/nota).
  2. **Stickers** (se entregan físicamente + versión virtual en la app + preparación/exportación acumulativa para pack de WhatsApp).
  3. **1 vale** (se suma a la Galería de Vales en la app, con estado `Disponible` / `Canjeado`).
  4. **1 frase** del día.
  5. **Pista** siempre presente (ya que el dibujo y los stickers están escondidos; y si hay regalo físico ese día, también acompaña su búsqueda).
- **Revelación con código, todos los días:** al abrir la puerta se ven pista, frase y vale. El código del día revela dibujo y stickers, **haya o no regalo**.
- **Días variables:** Algunos días incluyen además un **regalo físico**; el mismo código del día dispara su celebración.
- **Capa extra (al final):** Botones/gestos ocultos (*Easter eggs*) con referencias internas y animaciones cortas.

## Reglas de arquitectura y código
- **Idioma:** Código y estructura claros y consistentes; textos de interfaz en español natural/rioplatense.
- **Separación de responsabilidades (no mezclar lógica de fechas/reglas dentro de `@Composable`):**
  - `data/` / `model/`: modelos de datos de los 24 días y repositorio/persistencia local (`DataStore` o `SharedPreferences` + JSON/estructura local).
  - `domain/` / `time/`: lógica de desbloqueo a las `00:00` hora local y **Modo Tester** (simular cualquier día del 1 al 24, forzar desbloqueo, probar códigos y resetear progreso).
  - `notifications/` / `alarm/`: programación de notificaciones/alarmas a las `00:00` (contemplando permisos modernos de Android y reinicio del dispositivo).
  - `stickers/`: gestión de stickers desbloqueados, validación/preparación de formatos WebP (`512x512 px`, `<100 KB`, ícono `96x96 px` `<50 KB`) e integración acumulativa con WhatsApp (`ContentProvider` / `Intent`).
  - `ui/`: pantallas y componentes modulares en Jetpack Compose (Grilla de 24 puertas, Detalle del día + validación de código, Álbum de Dibujos, Galería de Vales, Colección de Stickers, Easter Eggs).

## Flujo de trabajo esperado
- Antes de generar mucho código en una etapa nueva, proponer brevemente el plan y los archivos a crear/modificar.
- Mantener el proyecto compilable en cada paso y con un dataset inicial de ejemplo (`mock` de 24 días) fácil de reemplazar por los dibujos, stickers, pistas, frases y vales reales.

## Normas y estado (leer siempre)
@docs/normas-arquitectura.md
@docs/estado-y-decisiones.md
