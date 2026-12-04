# Easter Eggs — Ideas, reglas y prompt para Claude Code

## Reglas generales
- Se agregan en la **etapa final** como una capa modular para no ensuciar la lógica del calendario.
- **Sorteo por apertura de app:** Cada vez que se inicia una sesión de la app, se sortea cuál de los *easter eggs* aleatorios aparece (evitando repetir exactamente el mismo de la apertura anterior).
- **Reacción por interacción:** El *easter egg* de la puerta cerrada es reactivo (no depende del sorteo de inicio) y convive con el que haya tocado en esa sesión.

---

## Lista de Easter Eggs definidos

1. **Gatito negro asomándose (aleatorio al abrir):**
   - Aparece asomado discretamente desde un borde o detrás de un elemento.
   - Al apartarlo / tocarlo, se esconde y se va con una animación corta.

2. **Puerta cerrada impaciente (reactivo):**
   - Cuando se toca varias veces seguidas una puerta que todavía está bloqueada, aparece un mensaje gracioso pidiéndole que no sea impaciente.

3. **Cablecito pelado — "tuxi" (aleatorio al abrir):**
   - Aparece un cablecito pelado asomando.
   - Al apartarlo / tocarlo, dispara una pequeña animación de electricidad/chispas y muestra el texto `"tuxi"`.

4. **Palomita + gatito naranja y blanco (aleatorio al abrir):**
   - Aparece una palomita en pantalla.
   - Al apartarla / interactuar, entra un gatito naranja y blanco y se la lleva.

5. **Dar fardito a Roma (aleatorio al abrir):**
   - Aparece una cabrita llamada **Roma** junto con **farditos** disponibles en pantalla.
   - Al arrastrar o tocar los farditos para dárselos de comer, Roma hace una animación contenta comiendo.

---

## Nuevas ideas que vayan surgiendo
- *(Anotá acá cualquier otro guiño interno que se te ocurra antes de llegar al Paso 5).*

---

## Prompt listo para Claude Code (Paso 5)
> Agregá el sistema de Easter Eggs de forma modular sin afectar la lógica principal del calendario:
> 1) Un sorteo al iniciar cada sesión de la app que elija aleatoriamente cuál de los easter eggs aleatorios aparece (evitando repetir el mismo de la sesión anterior):
>    - Un gatito negro asomado que se esconde y se va al apartarlo;
>    - Un cablecito pelado que al apartarlo muestra animación de electricidad y el texto "tuxi";
>    - Una palomita que al apartarla es llevada por un gatito naranja y blanco;
>    - Una cabrita llamada Roma con farditos para darle de comer (arrastrando o tocando los farditos para que coma con animación).
> 2) Un detector de toques repetidos en puertas bloqueadas que muestre frases graciosas pidiéndole que no sea impaciente.
> Dejá los sprites/ilustraciones desacoplados para poder reemplazarlos fácilmente por dibujos propios.