# Juego del 16 — Los 9 niveles

Un nivel por día, del 16 al 24, en 3 ambientes. Cada nivel tiene **3 monedas**; al final, cada moneda se mete en una máquina que da un mueble (lista en `prompts-muebles.md`). La moneda 1 es la de más a la izquierda.

- Se editan en `scripts/niveles_juego16.py` (no en los `.kt`, que el script vuelve a escribir).
- `python scripts/niveles_juego16.py docs/juego-16/niveles` rearma los `.kt` y los dibujos de esta carpeta (`niveles/nivel_NN.png`).
- Se prueban en la de prueba: Tester → "Probar juego del 16" → elegir el número arriba.

En los dibujos: marrón = suelo, rojo oscuro = ladrillo o chimenea, beige = plataforma, **o** = moneda, **C** = caja, **F** = frágil, **E** = Pelusa, **S** = farol de guardado, rosa = meta; botones `r` `a` `y` y puertas `R` `A` `Y` (rojo, azul, amarillo).

## Cómo se van complicando

| Día | Ambiente | Lo nuevo | Monedas |
|---|---|---|---|
| 16 | Patio | Saltar pozos y escalones, plataformas, pared de frágiles, la primera Pelusa | En el camino · plataforma de arriba · arriba de la Pelusa |
| 17 | Patio | **Empujar cajas** para subir paredes de 3; tirar una caja desde una repisa | Arriba de la primera pared · plataforma alta · casita escondida (se entra rompiendo una frágil, desde la derecha) |
| 18 | Patio | **Botones y puertas**: caja sobre el botón, caja tirada de la repisa sobre el botón y **Pelusa aturdida arriba del botón** | Pasando la primera puerta · arriba, en la zona de la Pelusa · arriba del techito |
| 19 | Depósito | Pila alta de frágiles, estanterías en escalera, **una caja que cae arriba de otra** para subir una pared de 4 | En el camino · arriba de las estanterías · saltando desde la pared |
| 20 | Depósito | **Corral**: la Pelusa pisa el botón y abre la puerta cada tanto; **romper la frágil para que la caja caiga sobre el botón**; una caja que abre dos puertas | En el camino · adentro del corral · caja + pared + plataforma |
| 21 | Depósito | Todo lo del depósito junto, más largo | En el camino · arriba de las estanterías · detrás de las frágiles, arriba de la pared |
| 22 | Techos | Saltar entre techos a distintas alturas, chimeneas, guirnaldas para cruzar | En el camino · guirnalda de arriba · salto alto en la guirnalda del medio |
| 23 | Techos | **Subir**: de la vereda al edificio por guirnaldas en zigzag (la cámara sube) | En el camino · arriba del edificio · abajo, entre dos edificios (si se cae, vuelve al farol) |
| 24 | Techos | Nochebuena: un poco de todo y el techo final con la caja que cae sobre el botón rojo | En el camino · arriba de la pared · en el aire, saltando el pozo |

## Reglas que se agregaron al motor

- **Monedas:** se agarran al tocarlas y se ven arriba, al lado de los corazones. El cartel del final dice cuántas se juntaron. Si se pierde una vida, las agarradas no se pierden.
- **La Pelusa vuelve:** 10 s después de desaparecer vuelve a su lugar, si el personaje no está cerca. Si no volviera, en los niveles que la necesitan arriba de un botón (18, 20, 21 y 24) se podía quedar trabado.
- Hay tests que revisan que cada nivel tenga 3 monedas en lugares libres, lugar para las personas al empezar, la meta apoyada y una puerta por cada botón de su color. También revisan las tres mecánicas nuevas de los niveles: la caja que cae al romper la frágil, la caja que queda arriba de otra y la Pelusa aturdida arriba del botón.

## Falta

- **Probarlos jugando** y ajustar (distancias, cantidad de Pelusas, dónde van los faroles).
- La moneda que gira y la máquina (cuando estén las imágenes). Hasta entonces la moneda está dibujada en vectores.
- Guardar qué monedas se juntaron en cada nivel (para no repetir muebles y poder volver a buscar las que faltan) y desbloquear un nivel por día.
- Las imágenes de los 3 ambientes ya están (12/12): los 9 niveles se revisaron enteros en el emulador.
- Si una caja queda trabada (por ejemplo, tirada para el lado equivocado de una repisa), por ahora hay que tocar "Reiniciar".
