# Actualización v2 — Calendario de Adviento

Este documento detalla las nuevas funcionalidades para la actualización de la app (a lanzarse antes del **8 de diciembre**), asegurando la **preservación total del progreso actual** de la usuaria.

---

## Paso 0: Reglas Críticas de Actualización y Persistencia

1. **NO perder datos existentes:**
   * Mantener exactamente el mismo `applicationId` en `build.gradle.kts`.
   * Mantener la misma firma de compilación (`debug` si la versión instalada es debug, o el mismo `keystore` si es release).
   * Incrementar `versionCode` en `+1` (y actualizar `versionName`, ej. `"1.1"` o `"2.0"`).
   * **PROHIBIDO** renombrar, borrar o alterar el formato de las claves actuales en `DataStore` / `SharedPreferences` / Base de datos (puertas abiertas, vales, galería, easter eggs encontrados).
   * Toda nueva información (estado del arbolito, decoraciones desbloqueadas, etc.) debe guardarse bajo **claves nuevas y separadas**.
2. **Modo Test:**
   * Incluir una constante booleana fácil de cambiar (ej. `FORCE_UNLOCK_TREE_TAB = false`) para poder probar la pestaña del arbolito en el celular antes del 8 de diciembre, y volverla a `false` para el APK final.

---

## Paso 1: Nueva Pestaña "Arbolito de Navidad" (Oculta hasta el 8/12)

### 1.1 Visibilidad en la Navegación
* Agregar una nueva pestaña en la barra inferior de navegación.
* **Regla de visibilidad:** Debe estar **completamente oculta** hasta el **8 de diciembre** inclusive (`LocalDate.now() >= LocalDate(2026, 12, 8)` o según la lógica de fecha del calendario). Hasta esa fecha, la barra inferior se ve exactamente igual que ahora.

### 1.2 Desbloqueo Diario (a partir del Día 8)
* A partir del día 8 (inclusive en adelante), cada día desbloqueado le otorga a la usuaria un kit de decoración para el árbol:
  * **1 Bolita de decoración:** Cada bolita es única, con un dibujo/diseño distinto (los recursos gráficos se irán cargando en `res/drawable/`).
  * **1 Color nuevo de Guirnalda:** El diseño/trazo de la guirnalda es siempre el mismo, pero cada día suma un nuevo color disponible.
  * **1 Color nuevo de Luces:** El diseño de las luces es siempre el mismo, pero cada día suma un nuevo color disponible.

### 1.3 El Árbol y el Lienzo (Pantalla Completa)
* **Diseño del pino:** Un árbol de Navidad compuesto por **5 secciones** (5 niveles de pino), ocupando el protagonismo total de la pantalla.
* **Coordenadas normalizadas (`0f..1f`):** Tanto las bolitas colocadas como los trazos de guirnaldas y luces deben guardarse con coordenadas relativas al tamaño del contenedor del árbol para que no se desfasen entre distintos tamaños de pantalla.

### 1.4 Mecánicas de Decoración (Modo Libre)
* **Bolitas (Colocación libre):**
  * Selecciona una bolita desbloqueada de su bandeja y la suelta/coloca en cualquier parte del árbol.
* **Guirnaldas (Modo Lápiz):**
  * Funciona como un lápiz de dibujo libre (`detectDragGestures` en `Canvas`): donde pasa el dedo, dibuja una guirnalda del color seleccionado (si hace un mamarracho, queda el mamarracho).
  * Debe permitir elegir entre **3 tamaños** (fino, medio, grueso).
* **Luces (Modo Lápiz):**
  * Funciona igual que el lápiz de dibujo libre: donde pasa el dedo, traza una tira de luces del color seleccionado.
  * Tiene **1 solo tamaño fijo**.
* **Edición y Borrado:**
  * Selector de herramientas: Bolitas / Guirnalda / Luces / Goma de borrar.
  * Botón de **Deshacer** (última acción) y modo **Borrar** (para tocar una bolita puesta o un trazo y eliminarlo, permitiendo cambiar colores o rehacer decoraciones).
  * Guardado automático en persistencia local.

### 1.5 Controles de Iluminación
* **Botón Prender/Apagar Luces:** Enciende o apaga el brillo/titileo de todas las luces dibujadas en el árbol.
* **Botón Luz de Pantalla / Ambiente:** Oscurece el fondo de la pantalla (modo noche/apagado) para que las luces encendidas del árbol resalten y brillen mucho más fuerte.

---

## Paso 2: Álbum de Easter Eggs con Pop-up Simulador (Mini Pantalla)

* **Requerimiento:** En la sección/galería donde se listan los Easter Eggs, cuando la usuaria toca un Easter Egg que **ya encontró**, debe abrirse un **pop-up / diálogo modal** que simule una **mini pantalla**.
* **Comportamiento:**
  * Dentro de esa mini pantalla se reproduce/simula el Easter Egg completo (su animación, audio o interacción) en un entorno aislado, **fuera del calendario principal**.
  * Los Easter Eggs aún no encontrados siguen bloqueados sin mostrar el pop-up.

---

## Paso 3: Nuevos Easter Eggs Extras

* Preparar la estructura del pool de Easter Eggs para sumar un par de Easter Eggs nuevos adicionales que se integrarán en esta actualización (manteniendo la regla de sorteo aleatorio sin repetir el inmediatamente anterior).

---

## Orden de Trabajo Sugerido para Claude Code
1. Revisar el esquema actual de persistencia (`DataStore`/`SharedPreferences`) y confirmar qué claves existen para no tocarlas.
2. Implementar el **Pop-up Simulador** en la sección de Easter Eggs.
3. Implementar la **pestaña del Arbolito** (oculta por fecha, con árbol de 5 secciones, bolitas libres, lápiz de guirnalda en 3 tamaños, lápiz de luces tamaño fijo, goma/deshacer y botones de luces + luz de pantalla).
4. Integrar el desbloqueo diario de bolitas/colores a partir del día 8 y los nuevos Easter Eggs.