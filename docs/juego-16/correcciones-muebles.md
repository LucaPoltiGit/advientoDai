# Juego del 16 — Correcciones de las hojas de muebles

Revisión del 10/12/2026 de las hojas que ya están en `cosas son terminar/juego del 16/Decoracion de habitacion/`.

## El problema

En las marcadas con (-), las dos vistas de abajo están giradas **unos 45° en vez de 90°**: muestran el frente y el costado a la vez, en diagonal. En la cama, en cambio, el costado se ve plano de frente a la cámara, con el mismo ángulo que las vistas de arriba. Así no encajan en una grilla donde el mueble se gira de a 90°.

| Mueble | Qué pasa en las de abajo | ¿Rehacer? |
|---|---|---|
| Biblioteca | En diagonal | Sí |
| Mesita de luz | En diagonal | Sí |
| Placard | En diagonal | Sí |
| Mesada cocina | En diagonal | Sí |
| Ducha | En diagonal | Sí |
| Tele | En diagonal, como un paralelogramo; de costado debería ser una tira finita | Sí |
| Espejo | En diagonal y además inclinado | Sí |
| Lavarropas | Casi bien, pero en diagonal y con el techo muy a la vista | Sí |
| Silla huevito | **No está girada:** es la de frente con la lámpara cambiada de lado | Sí |
| Estación de gatos | En diagonal, pero es casi igual de todos lados: sirve usando frente y espalda para las 4 posiciones | Opcional |
| Pileta (sin marcar) | De costado debería verse el lado corto, más angosta; está igual de ancha con la escalera cambiada de lugar | Opcional |

**Están bien:** cama, cama de gato, cocina, comedero, escritorio, heladera, inodoro, lavamanos, maquillaje, mesa, encuadernación, reposera, los dos sillones y el palto.

## Cómo corregirlas

Adjuntar **dos imágenes**: la hoja del mueble a corregir y `Cama.jpg` (ejemplo de costado bien hecho). Pegar este prompt cambiando `[DETALLE]` por la línea de ese mueble:

```
Te paso dos imágenes: la primera es la hoja de un mueble que quiero corregir; la segunda (una cama)
es el ejemplo de cómo tienen que quedar las vistas de costado.

Dejá las dos vistas de ARRIBA (frente y espalda) exactamente iguales. Rehacé solo las dos de ABAJO:
el mueble tiene que estar girado 90°, NO 45°. Se tiene que ver el COSTADO del mueble completo y
plano, de frente a la cámara, como en las vistas de costado de la cama: sin diagonal, sin mostrar
el frente y el costado a la vez. El frente del mueble casi no se ve; como mucho, su canto.
Misma cámara que las de arriba (apenas desde arriba, con líneas paralelas, sin punto de fuga), misma
escala, misma altura de apoyo y misma luz.
3) abajo a la izquierda: el frente del mueble mira hacia la izquierda del dibujo;
4) abajo a la derecha: el frente del mueble mira hacia la derecha del dibujo.

En este mueble, de costado se tiene que ver:**Silla huevito:** el huevo de perfil (de costado, con la abertura hacia un lado), el arco metálico visto de canto como una sola línea curva y la lámpara de perfil.

Fondo blanco liso, sin texto, misma grilla de 2×2 con mucho espacio entre celdas.
```

## [DETALLE] de cada uno

- **Biblioteca:** el lateral de madera liso y angosto (la profundidad de la biblioteca), con apenas el canto de los estantes y algún lomo asomando.
- **Mesita de luz:** el lateral de madera liso, con apenas el canto del cajón blanco; el velador de perfil arriba.
- **Placard:** el lateral blanco liso y angosto (la profundidad del placard), con apenas el canto de las puertas.
- **Mesada cocina:** el lateral angosto del bajo mesada, la mesada de granito de canto, y la licuadora, el enchufe y la minipimer de perfil, uno detrás del otro.
- **Ducha:** el box de costado: de un lado la pared de azulejos y del otro el vidrio, con la puerta corrediza de canto.

- **Tele:** de perfil, una tira negra vertical muy finita, con el soporte de pared atrás; la pantalla no se ve.
- **Espejo:** de perfil, una tira finita de madera inclinada hacia atrás, con la pata de apoyo atrás, como una letra A vista de costado.
- **Lavarropas:** los laterales lisos de los dos aparatos apilados; las ventanas redondas no se ven, como mucho el canto de las puertas.
- **Silla huevito:** el huevo de perfil (de costado, con la abertura hacia un lado), el arco metálico visto de canto como una sola línea curva y la lámpara de perfil.
- **Estación de gatos** (opcional): los postes y las plataformas de costado, con el agujero de la casita mirando hacia un lado.
- **Pileta** (opcional): el lado corto de la pileta, más angosta que de frente, con el agua vista desde arriba y la escalerita de perfil en uno de los lados.

**Si vuelve a salir en diagonal**, sumar al prompt: *"como si lo vieras desde el costado de la habitación, no desde una esquina"*.
