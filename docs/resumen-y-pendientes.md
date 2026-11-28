# Resumen y pendientes — 26/11/2026

## Lo que está hecho
- **Calendario:** 24 cajitas tipo papel de regalo. La puerta N se abre el N/12 a las 00:00. La bloqueada avisa cuánto falta; la disponible levanta la solapa.
- **Detalle del día:** frase, pista y vale (ticket con Disponible/Canjeado). El código revela dibujo y stickers con una lluvia de papelitos; si hay regalo, festeja más.
- **Dibujos:** álbum de los revelados, vista grande, nota y foto de la galería.
- **Vales:** separados en disponibles y canjeados.
- **Encontrados:** colección de easter eggs (10), con silueta y pista para los que faltan.
- **Avisos:** notificación cuando se habilita cada puerta. Se prende o apaga y se elige la hora desde la campanita. Sobrevive a reinicios del celular.
- **Easter eggs:** en cada apertura sale uno distinto, al pie del calendario: Pistacho, palomita + Almendra, cablecito "tuxi", Roma, gatito uiiai (GIF que queda bailando después del primer toque), abuela, cucaracha, gatito gris y Alexa. Gatos y palomita con tiras de sprites, Pistacho asomándose con Lottie. Además, la puerta impaciente (3 toques en una puerta bloqueada).
- **Sonidos:** campanitas generadas y botón de silencio.
- **Modo Tester** (solo en la versión de prueba): simular días, forzar puertas, probar códigos, ver la app con esos datos, probar el aviso y elegir easter egg.
- **Se sacó:** el pack de stickers para WhatsApp.
- **Calidad:** 130 tests en verde, sin errores de lint, todo en commits.

## Lo que falta
1. **Vales:** lo próximo. Definir qué querés cambiar o agregar.
2. **Contenido real** en `app/src/main/assets/`:
   - `drawings/dia_01.webp` … `dia_24.webp`
   - `calendario.json`: códigos reales, pistas, frases, vales y regalos. Hoy tiene datos de ejemplo.
   - `stickers/` con los archivos que nombra el JSON. Por ahora solo se muestra su descripción.
3. **Audios** en `app/src/main/assets/audios/`: `mala_persona.mp3`, `melancolico.mp3`, `uiiai.mp3` y `no_rey.mp3`. Después, ajustar los tiempos (cuándo empieza la lluvia de Alexa, cuánto dura la fiesta del uiiai).
4. **Personajes propios (opcional):** `assets/eggs/<nombre>.webp`, con fondo transparente. Los nombres están en `ui/eastereggs/EggSprite.kt`.
5. **Instalar en su celular:**
   - Crear la clave de firma con `keytool` (el comando está en la conversación) y guardarla fuera del repo.
   - Configurar la firma de la versión release (lo hace Claude) y generar el APK.
   - Instalarlo por USB o mandando el archivo.
   - Probar el aviso y sacar la app del ahorro de batería si hace falta.
6. **Opcional:** sonidos definitivos, ícono y nombre de la app, actualizar librerías y una revisión de código independiente antes de entregar.

## Dónde mirar
- Detalle técnico y decisiones: `docs/estado-y-decisiones.md`
- Normas del proyecto: `docs/normas-arquitectura.md`
