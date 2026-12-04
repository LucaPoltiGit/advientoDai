# Especificación de Minijuegos — Los 8 Días de Puzzle

Este documento define los **4 tipos de minijuegos** (con **2 niveles de dificultad cada uno**) que corresponden a los **8 días de tipo Puzzle** del Calendario de Adviento.

Al completar exitosamente el minijuego de un día, se debe mostrar una animación/celebración breve y **revelar el texto del escondite** correspondiente a ese día.

> **Implementado (29/11/2026).** Diferencias con este texto: el rompecabezas usa una ilustración propia dibujada en código (`WinterScene.kt`), no una imagen de `res/drawable/`; el nivel 2 es 4×4; el Simón nivel 2 arranca en 3 pasos; los íconos también son vectoriales propios. Detalle en `estado-y-decisiones.md` (Paso 6).

---

## Asignación por Día (8 Días de Puzzle)

| Día | Minijuego | Nivel | Texto del escondite que se revela al ganar |
| :--- | :--- | :--- | :--- |
| **2** | **Swap Puzzle** (Intercambio) | Nivel 1 (Fácil) | Atrás del pizarrón de corcho |
| **5** | **Memo-test** (Pares) | Nivel 1 (Fácil) | Arriba de la heladera, abajo del mantel que tapa la heladera |
| **8** | **Simón Dice** (Secuencia) | Nivel 1 (Fácil) | En su mueble de maquillaje |
| **11** | **Conectar Pares** (Connect Dots) | Nivel 1 (Fácil) | Donde están los rascadores de nuestros hijos |
| **14** | **Swap Puzzle** (Intercambio) | Nivel 2 (Medio) | Abajo de la biblioteca |
| **17** | **Memo-test** (Pares) | Nivel 2 (Medio) | En su mochila |
| **20** | **Simón Dice** (Secuencia) | Nivel 2 (Medio) | En mi cello |
| **23** | **Conectar Pares** (Connect Dots) | Nivel 2 (Medio) | Abajo de la silla |

---

## Detalle Técnico y Reglas de Cada Minijuego (para Claude Code)

### 1. Swap Puzzle (Intercambio de piezas)
* **Mecánica:** Una ilustración/imagen (de `res/drawable/`, configurable por día) se recorta dinámicamente en una grilla de piezas cuadradas mezcladas. El usuario toca una pieza (se resalta con borde) y luego toca otra para intercambiarlas de lugar hasta reconstruir la imagen original.
* **Niveles:**
  * **Nivel 1 (Día 2):** Grilla de **3x3** (9 piezas).
  * **Nivel 2 (Día 14):** Grilla de **3x4** o **4x4** (12 o 16 piezas, con opción de botón "Ver guía" que muestra la imagen completa semi-transparente por 2 segundos).
* **Condición de victoria:** Todas las piezas están en su índice original.

---

### 2. Memo-test (Encontrar pares)
* **Mecánica:** Tablero de cartas boca abajo con ilustraciones/íconos temáticos del proyecto (gatitos, café, fardos, estrellitas, corazones, etc. desde `res/drawable/` o íconos vectoriales lindos). Al tocar dos cartas se voltean con animación; si coinciden quedan descubiertas, si no, vuelven a darse vuelta tras ~700ms.
* **Niveles:**
  * **Nivel 1 (Día 5):** Grilla de **3x4** (**12 cartas / 6 pares**).
  * **Nivel 2 (Día 17):** Grilla de **4x4** (**16 cartas / 8 pares**).
* **Condición de victoria:** Todos los pares han sido descubiertos.

---

### 3. Simón Dice (Secuencia visual/sonora corta)
* **Mecánica:** Se muestran 4 botones/tarjetas grandes con colores e íconos distintos. En cada ronda, el sistema ilumina una secuencia de botones (acompañada de un tono suave o vibración sutil) y el usuario debe repetirla tocando en el mismo orden. Si se equivoca en un paso, reinicia esa misma ronda de inmediato sin frustración.
* **Niveles:**
  * **Nivel 1 (Día 8):** Secuencia progresiva hasta **4 pasos** (ej. empieza en 2, sube a 3 y termina en 4).
  * **Nivel 2 (Día 20):** Secuencia progresiva hasta **6 pasos** (más rápida y desafiante).
* **Condición de victoria:** Completar con éxito la última secuencia del nivel.

---

### 4. Conectar Pares / Líneas (Connect Dots mini)
* **Mecánica:** Una grilla cuadrada contiene pares de nodos (puntos/íconos iguales de distintos colores). El usuario arrastra el dedo desde un nodo hasta su pareja trazando un camino por celdas adyacentes (horizontal/vertical) sin cruzarse con otros caminos ya trazados. Al tocar un nodo conectado, permite rehacer su trazo fácilmente.
* **Niveles:**
  * **Nivel 1 (Día 11):** Grilla de **4x4** con **3 pares** de colores/íconos.
  * **Nivel 2 (Día 23):** Grilla de **5x5** con **4 pares** de colores/íconos (asegurando que todos los tableros predefinidos tengan solución garantizada).
* **Condición de victoria:** Todos los pares están conectados simultáneamente sin cruces.

---

## Requisitos de Arquitectura en Jetpack Compose
* **Router unificado:** Crear un composable `PuzzleHost(dayNumber: Int, puzzleConfig: PuzzleConfig, onPuzzleSolved: () -> Unit)` que delegue al minijuego y nivel correspondiente.
* **UX mobile-first:**
  * Botón discreto de **"Reiniciar tablero"** en todos los minijuegos.
  * Feedback táctil (`LocalHapticFeedback`) al encajar piezas, encontrar pares o completar secuencias.
  * Al ganar, mostrar animación de éxito y revelar de forma clara y destacada el texto del escondite del día.