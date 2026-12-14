# Juego del 16 — Sonidos

Carpeta: `app/src/main/assets/audios/juego16/`. Cada archivo se llama **exactamente** como dice la columna "Archivo" (en minúsculas), con extensión `.mp3`, `.ogg` o `.wav`. La app los encuentra sola: no hay que tocar código. Si falta uno, suena un reemplazo sintetizado (los marcados con ✱) o nada. Todos respetan el botón de silencio de la app.

Recomendaciones: efectos cortos (menos de 1 s salvo que diga otra cosa), sin silencio al principio (si no, llegan tarde), volumen parejo entre todos. La música, en bucle sin corte (que el final empalme con el principio) y no muy fuerte: la app la pone al 45 %.

Código: lista en `domain/game16/GameSound.kt`; cuándo suena cada uno en `domain/platformer/PlatformerSoundCues.kt` (juego), `domain/house/HouseSoundCues.kt` y `HouseViewModel` (casa). Reproductor: `sound/GameSoundPlayer.kt`.

## Juego (niveles del 16 al 24)

| Archivo | Cuándo suena | Idea |
|---|---|---|
| `salto` | Al despegar | "boing" suave o "hop" |
| `caida` | Al apoyar después de un salto o una caída | golpecito sordo, polvo |
| `golpe_aire` | Al golpear (aunque no pegue en nada) | "fiu" de un manotazo |
| `golpe` ✱ | Cuando el golpe pega (caja frágil o Pelusa) | "pac" |
| `caja_rota` ✱ | Se rompe una caja frágil | madera que cruje y se parte |
| `empujar` | Empieza a empujar una caja | arrastre corto de madera en el piso |
| `boton` ✱ | Se aprieta un botón del piso | clic grave |
| `puerta_abre` | Una persiana empieza a abrirse | persiana que sube |
| `puerta_cierra` | Una persiana empieza a cerrarse | persiana que baja |
| `pelusa_aturdida` ✱ | La Pelusa queda aturdida | "boing" mareado |
| `pelusa_chau` | La Pelusa desaparece | "puf" |
| `auch` ✱ | Pierde un corazón (la lastiman o se cae) | quejido corto o golpe |
| `sin_corazones` | Se quedó sin corazones y vuelve al farol | "uh-oh" descendente |
| `moneda` ✱ | Agarra una moneda | "cling" brillante |
| `farol` ✱ | Prende un farol (punto de guardado) | campanita |
| `nivel_ganado` ✱ | Llega a la meta | fanfarria corta (1-2 s) |

## Casa

| Archivo | Cuándo suena | Idea |
|---|---|---|
| `mueble_poner` ✱ | Se pone o se suelta un mueble en su lugar | "tunc" de madera |
| `mueble_girar` | Se gira un mueble | arrastre corto |
| `mueble_guardar` ✱ | Se guarda un mueble en la caja | "pop" |
| `elegir` ✱ | Se elige a Dai | "plin" |
| `miau` | Se elige a un gato, o un gato usa algo | maullido corto (si hay varios, después se pueden sumar) |
| `ronroneo` | Un gato se acuesta (cama, camita, sillones, silla huevito, reposera) | ronroneo de 1-2 s |
| `no_llego` ✱ | No hay camino hasta donde se tocó | "bop" de error suave |
| `usar` ✱ | Dai usa algo que no tiene sonido propio | "pop" de globito |
| `heladera` | Dai abre la heladera | puerta de heladera |
| `inodoro` | Dai usa el inodoro | descarga |
| `ducha` | Dai se ducha | agua de ducha (1-2 s) |
| `lavarropas` | Dai pone el lavarropas | lavarropas arrancando |
| `agua` | Dai usa el lavamanos | canilla |
| `tele` | Dai mira la tele | tele que se prende |
| `dormir` | Dai se acuesta (cama, silla huevito, reposera) | bostezo o "zzz" |
| `comer` | Dai en la mesa o la cocina; un gato en sus platos | "ñam" o cubiertos |
| `pileta` | Dai en la pileta | chapuzón |
| `mate` | Dai en la mesada | pava o sorbo de mate |

## Máquina de monedas

| Archivo | Cuándo suena | Idea |
|---|---|---|
| `maquina_moneda` ✱ | Entra la moneda | moneda en la ranura |
| `maquina_clavito` ✱ | La bolita pega en un clavito (suena seguido) | "tic" metálico muy corto |
| `maquina_premio` ✱ | La bolita cae en un casillero | campana |
| `mueble_nuevo` ✱ | Se muestra el mueble ganado | fanfarria |

## Menú

| Archivo | Cuándo suena | Idea |
|---|---|---|
| `menu_tocar` ✱ | Se toca un nivel o un botón del menú | clic suave |
| `nivel_nuevo` ✱ | Aparece un nivel nuevo desbloqueado | campanitas |

## Música (en bucle)

| Archivo | Dónde |
|---|---|
| `musica_menu` | Menú del juego y elección de personaje |
| `musica_patio` | Niveles 16 a 18 |
| `musica_deposito` | Niveles 19 a 21 |
| `musica_techos` | Niveles 22 a 24 |
| `musica_casa` | Casa |
| `musica_maquina` | Máquina de monedas |
