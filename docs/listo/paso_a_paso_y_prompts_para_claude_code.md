# Paso a paso para construir la app con Claude Code

## 0. Preparación del proyecto y plugins recomendados
1. Creá el proyecto Android en **Kotlin + Jetpack Compose**.
2. Guardá el archivo `CLAUDE.md` en la raíz del repositorio.
3. En **Claude Code**, revisá tus plugins instalados (`claude plugin list` o `/plugin`). Si los tenés disponibles, activá:
   - **Planificación / workflow** (por ejemplo `superpowers` o comandos de plan) para dividir cada etapa sin perder arquitectura.
   - **Diseño / UI** (por ejemplo `frontend-design` o guías de UI/Compose) para cuidar animaciones y estética mobile.
   - **Control de versiones** (por ejemplo `commit-commands`) para guardar puntos estables al terminar cada paso.

---

## Paso 1 — Base de datos, persistencia y lógica de `00:00` + Modo Tester
*No hace falta tener los dibujos ni los stickers finales todavía; arrancamos con datos de ejemplo.*

**Prompt para Claude Code:**
> Leé el `CLAUDE.md`. Proponé la estructura de paquetes y archivos para la app de Calendario de Adviento en Kotlin y Jetpack Compose. Definí el modelo de datos de los 24 días (dibujo, sticker, vale, frase, pista, regalo/código opcional y referencia a easter eggs) y creá un dataset inicial de ejemplo de 24 días junto con la persistencia local y un **Modo Tester** para simular cualquier día, probar códigos y resetear el progreso. No escribas todas las pantallas todavía; empezá por la capa de datos, estado y lógica de desbloqueo a las 00:00.

---

## Paso 2 — Grilla de 24 puertas, animaciones, sonido y validación de código
**Prompt para Claude Code:**
> Implementá la pantalla principal con la grilla de 24 puertas en Jetpack Compose, animaciones suaves al abrir, efecto de sonido opcional (con botón de mute) y manejo de puertas bloqueadas (aviso o cuenta regresiva hasta las 00:00). Cuando se abre una puerta disponible, mostrá la pista, la frase, el dibujo, el sticker y el vale; si el día tiene regalo con código, incluí el ingreso y validación del código con feedback claro y celebración.

---

## Paso 3 — Álbum de dibujos, galería de vales y stickers + WhatsApp
**Prompt para Claude Code:**
> Creá la navegación mobile-first y las vistas de:
> 1) **Álbum de Dibujos** (dibujos desbloqueados, vista ampliada y espacio para foto/nota del día),
> 2) **Galería de Vales** (vales obtenidos con toggle para marcar Disponible / Canjeado), y
> 3) **Stickers** (stickers virtuales desbloqueados y flujo para ir acumulándolos en un único pack compatible con WhatsApp: WebP 512x512 < 100KB, ícono 96x96 < 50KB, ContentProvider/Intent y aviso claro si aún faltan stickers para el mínimo del pack).

---

## Paso 4 — Alarmas / notificaciones a las `00:00`
**Prompt para Claude Code:**
> Implementá la programación de notificaciones/alarmas a las 00:00 hora local usando las APIs recomendadas de Android (`AlarmManager` para horarios exactos y `WorkManager` / receivers de reinicio según corresponda, contemplando permisos de notificaciones y alarmas exactas) para avisar cuando se habilita una nueva puerta. Revisá que todo quede limpio y listo para cargar los assets reales.

---

## Paso 5 — Easter Eggs (capa final)
*Usá el prompt detallado en el archivo `easter_eggs.md` cuando el núcleo de la app ya funcione bien.*

---

## Checklist de lo que vas a crear/cargar vos cuando esté lista la base
- [ ] **24 dibujos** (y fotos/notas opcionales para el Álbum de Dibujos).
- [ ] **Stickers** (los físicos + las imágenes limpias en WebP `512x512` con transparencia y `< 100 KB`).
- [ ] **24 pistas, 24 frases y 24 vales** (más los códigos de los días que tengan regalo físico).
- [ ] **Sprites/dibujos opcionales** para los *easter eggs* (gatito negro, cablecito, palomita, gatito naranja y blanco, Roma y los farditos) si querés que tengan tu estilo exacto.