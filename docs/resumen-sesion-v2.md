# Resumen de la sesión — actualización v2 (3/12/2026)

Versión **1.1.0** (`versionCode` 3). Se instala encima de la 1.0.1 que ella ya usa: el `applicationId` y la firma son los mismos, y no se tocó nada de lo guardado (`progress.json`, `eggs.json` y `app_settings.json` siguen igual). Commit principal: `6aca621`.

Especificación original: `docs/listo/especificaci_n_actualizaci_n_v2_arbolito_visor_easter_eggs.md`. El detalle técnico de cada parte está en `docs/estado-y-decisiones.md`.

## 1. Arbolito (pestaña nueva)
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

## 2. Vales especiales
- **Día 8:** no hay ruleta. Aparece "¡Es momento de armar el arbolito!", se guarda un vale de cada uno de los 7 tipos y la app lleva sola a la pestaña del arbolito. Al volver al día se ven los 7 vales.
- **Día 24:** la ruleta gira como siempre y además suma un vale de cada tipo.

## 3. Mini pantalla en Encontrados
- Tocar un easter egg ya encontrado abre un celular dibujado donde se puede jugar igual que en el calendario.
- El destello, la lluvia, la fiesta del uiiai y el boliche quedan dentro del marco. Ahí no se guarda nada.
- "Otra vez" lo reinicia; "Cerrar" o tocar afuera lo cierra.
- La puerta impaciente se prueba con una puerta cerrada.

## 4. Easter eggs nuevos (parte 3)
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

## 5. Ordenamiento
- Los documentos viejos y la especificación de la v2 pasaron a `docs/listo/`.
- Los originales ya usados (bolitas del arbolito, easter eggs) pasaron a `cosas son terminar/imagenes/listo/`.
- Se actualizaron `CLAUDE.md`, `docs/estado-y-decisiones.md` y `assets/audios/LEEME.txt`.

## Verificación
- Todo se probó en el emulador, en el calendario y en la mini pantalla.
- `./gradlew assembleDebug testDebugUnitTest lintDebug`: 198 tests sin fallas (1 salteado). Lint da 17 avisos, todos de versiones nuevas.
- **APK final:** `app/build/outputs/apk/release/app-release.apk`, 1.1.0, firmado, sin Tester y con el arbolito escondido hasta el 8.
- **APK de prueba:** `app/build/outputs/apk/debug/app-debug.apk`. Se instala aparte como "Adviento (prueba)" y trae el Tester.

## Pendiente
- Subir los videos que faltan (5/12) al repo de videos.
- Instalar la 1.1.0 en su celular **antes del 8/12**.
- `FORCE_UNLOCK_TREE_TAB` tiene que seguir en `false` para cualquier APK final.
