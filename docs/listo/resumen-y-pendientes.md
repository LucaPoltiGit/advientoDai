# Resumen y pendientes — 30/11/2026

## Lo que está hecho
- **Calendario:** 24 cajitas tipo papel de regalo. La puerta N se abre el N/12 a las 00:00. La bloqueada avisa cuánto falta (y hace "toc, toc"); la disponible levanta la solapa con sonido de papel.
- **Detalle del día:** pista y caja de vales con ruleta (1, 2 o 3 vales al azar, con clic por porción y "¡ta-da!"). El código revela el dibujo con una lluvia de papelitos.
- **Pistas con juego:** 8 adivinanzas (con pista extra), 8 ahorcados con un muñeco de nieve que se derrite y 8 puzzles (rompecabezas, memotest, Simón y conectar pares, dos niveles cada uno). Al resolver el ahorcado o el puzzle aparece el escondite.
- **Contenido real:** códigos de fauna y flora argentina (`codigos.txt`, se aceptan con o sin tildes), pistas y escondites, y los 24 dibujos con título.
- **Videos de los dibujos:** "Ver video" en el dibujo revelado (día y Álbum), a pantalla completa y sin sonido. Se bajan del repo público https://github.com/lucapolti-Docente/adviento-videos y quedan guardados en el celular.
- **Dibujos:** álbum de los revelados, vista grande, nota y foto de la galería.
- **Vales:** tarjetas "VALE POR:" con cantidad xN, Canjear con confirmación (sello) y cláusula de uso responsable; besos y abrazos infinitos (con "¡muac!" y corazones).
- **Easter eggs (16):** en cada apertura sale uno distinto, pegado al pie del calendario: Pistacho, palomita + Almendra, cablecito "tuxi", Roma, gatito uiiai, abuela, cucaracha ("¡Nosotros nos encargamos, mami!"), gatito gris, Alexa, las piedras, gato que aplaude (sincronizado con el audio), cafecito, hamburguesa, búho enojado y naranja-mosquita; además, la puerta impaciente. Se cuentan como encontrados apenas se los toca. Pestaña Encontrados con silueta y pista para los que faltan.
- **Sonidos:** generados por la app (puertas, código, caja y ruleta, canje, minijuegos, búho, mosca) más los audios de los easter eggs; todo respeta el botón de silencio.
- **Avisos:** notificación cuando se habilita cada puerta, con hora configurable. Sobrevive a reinicios del celular.
- **Modo Tester** (solo en la versión de prueba): simular días, forzar puertas, probar códigos, ver la app con esos datos, probar el aviso, elegir easter egg y borrar los videos bajados.
- **Se sacó:** el pack de stickers para WhatsApp; stickers y regalos son solo físicos; las frases están ocultas.
- **Calidad:** 176 tests en verde, lint sin errores (solo avisa de versiones nuevas).

## Lo que falta
1. **Videos que faltan (días 9-14 y 17-23), el 5/12:** subirlos al repo de videos con **Add file → Upload files**, con el nombre `dia_NN.mp4` (dos dígitos: `dia_09.mp4`, `dia_17.mp4`). La app los toma sola; GitHub puede tardar unos minutos en mostrarlos. Si se reemplaza uno ya bajado, usar "Borrar videos descargados" en el Tester.
2. **Prueba final** en el celular con la versión de prueba.
3. **Instalar en su celular:**
   - Crear la clave de firma con `keytool` y guardarla fuera del repo.
   - Configurar la firma de la versión release (lo hace Claude) y generar el APK. `local.properties` tiene que seguir teniendo `videos.repo`.
   - Instalarlo por USB o mandando el archivo.
   - Probar el aviso y sacar la app del ahorro de batería si hace falta.
4. **Opcional:** decidir si vuelven las frases (`"phrase"` en cada día de `calendario.json`), personajes propios (`assets/eggs/<nombre>.webp`, nombres en `ui/eastereggs/EggSprite.kt`), ajustar algún sonido, ícono y nombre de la app, actualizar librerías.

## Dónde mirar
- Detalle técnico y decisiones: `docs/estado-y-decisiones.md`
- Normas del proyecto: `docs/normas-arquitectura.md`
- Pistas y escondites: `docs/pistas_y_escondites_24_d_as.md`; juegos: `docs/especificaci_n_de_minijuegos_8_puzzles.md`
