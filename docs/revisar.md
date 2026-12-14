# Para revisar (lo que necesita a la persona a cargo)

Lista que va armando Claude mientras trabaja solo (sesión del 13/12/2026). Cada punto dice qué falta y por qué.

## 1. Decoración del cuarto
- [ ] Mirar en el celular la manija de la heladera y las patas de la pileta (ya recortadas de nuevo).
- [ ] Rayita gris abajo del espejo de espaldas y línea punteada abajo de la base de la ducha: son chicas; si molestan, se ajusta el recorte.
- [ ] Vidrios de la ducha: se ve el blanco de la hoja. ¿Los hago semitransparentes?

## 9. Ambientes más anchos
- [ ] ¿El tamaño de los ambientes está bien? Ahora: dormitorio 11, living 14, estudio 11, baño 8 y patio 14 celdas de ancho (`RoomId` en `HouseState.kt`). Se pueden agrandar más sin perder lo guardado.

## 2 y 3. Personajes en la casa y globitos
- [ ] Están Dai, Pistacho y Almendra (como pediste). ¿Sumo a Luca? Las imágenes ya están (las del juego).
- [ ] Los textos de los globitos los inventé yo (uno para Dai y otro para los gatos por cada mueble): están en `strings.xml` como `house_use_<mueble>_person` y `_cat`. Cambialos a gusto.
- [ ] No hay dibujos de "sentada", "acostada" ni "durmiendo": mientras usan algo, Dai queda parada al lado (o cosiendo, en el escritorio y la mesa de encuadernar) y los gatos juegan. Si querés que se acuesten en la cama o se sienten en el sillón, hacen falta hojas nuevas (por ejemplo: Dai sentada de frente, Dai acostada, gato hecho bollito).
- [ ] Tamaños: Dai al 95 % y los gatos al 75 % de su tamaño en el juego.

## 4. Sonidos del juego
- [ ] Conseguir los archivos y nombrarlos como dice `docs/juego-16/sonidos.md` (van en `app/src/main/assets/audios/juego16/`). Son 40 efectos y 6 músicas; mientras tanto, 20 tienen un reemplazo sintetizado.
- [ ] ¿Querés sonidos distintos para Pistacho y Almendra (dos maullidos)? Hoy es uno solo (`miau`).

## 5. Menú del juego
- [ ] El nombre "Juego del 16" queda como título del menú. ¿Le ponemos otro nombre al juego?
- [ ] Un nivel se habilita a las 00:00 de su día aunque no se haya abierto la puerta. ¿Preferís que pida abrir la puerta primero?
- [ ] Las monedas cuentan solo al llegar a la meta (si sale a la mitad, se pierden las de esa partida).
- [ ] Antes de armar el APK final: `FORCE_UNLOCK_GAME` en `false` (ya está así).

## 6. Máquina de monedas
- [ ] Cada moneda da sí o sí un mueble (no hay casilleros vacíos ni "perdiste"). ¿Te gusta así o querés que algún casillero sea "otra vez"?
- [ ] Los casilleros muestran 5 muebles al azar de los que faltan; apuntar con el lanzador sirve para elegir cuál. ¿Bien o preferís que sea pura suerte?
- [ ] El arbolito (mueble 27) todavía no está como mueble en la casa.
- [ ] Faltan los archivos de sonido de la máquina (nombres en `docs/juego-16/sonidos.md`).

## 7. Atajo en la barra
- [ ] "Juego" aparece entre Arbolito y Dibujos desde el 16/12 (6 botones; "Encontrados" se achica un poco). ¿Te gusta el nombre "Juego" y el lugar?
- [ ] Antes del APK final: subir `versionCode` (6) y `versionName` (1.4.0) y comprobar que `FORCE_UNLOCK_GAME` y `FORCE_UNLOCK_TREE_TAB` estén en `false`. No lo hice: lo armamos cuando decidas lo de arriba.
