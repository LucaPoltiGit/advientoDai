# Normas de arquitectura y código

Origen: **[U]** pedido explícito de la persona a cargo · **[P]** propuesta de Claude, se puede cambiar.

## 1. Cada pantalla, en su carpeta [U]

```text
ui/screens/<pantalla>/
├─ <Pantalla>Navigation.kt   instancia el ViewModel, inyecta dependencias y conecta navegación
├─ <Pantalla>Screen.kt       solo visual: recibe estado y callbacks
├─ <Pantalla>ViewModel.kt    lógica de pantalla, solo si hace falta
├─ <Pantalla>UiState.kt      estado inmutable, si hay ViewModel [P]
└─ components/               piezas usadas solo por esta pantalla
```

- **Navigation:** único lugar de la pantalla que conoce `NavController`, `AppContainer` y factories. Recolecta el estado con `collectAsStateWithLifecycle()`. Sin diseño visual.
- **Screen:** no recibe ViewModel, repositorios ni `NavController`. Solo `uiState`, callbacks y `modifier`. Así se puede previsualizar.
- **ViewModel:** expone `StateFlow<UiState>` y funciones de evento (`onCodeSubmitted`). Sin tipos de Compose, `Context` ni textos literales. [P]
- Una pantalla sin lógica no lleva ViewModel. [U]

## 2. Archivos principales separados [U]

```text
MainActivity.kt                    solo setContent
ui/AdvientoRoot.kt                 tema + scaffold + NavHost
ui/navigation/AppRoutes.kt         todas las rutas; ninguna ruta literal fuera de acá
ui/navigation/AppNavHost.kt        el grafo; llama a cada <Pantalla>Navigation
ui/scaffold/AppScaffold.kt         estructura común
ui/scaffold/AppBottomBar.kt        barra inferior
```

Rutas tipadas con `@Serializable` (Navigation Compose). [P]

## 3. Textos [U]

- Textos de interfaz: siempre en `res/values/strings.xml` (`stringResource`, `pluralStringResource`). Incluye `contentDescription` y notificaciones. [P: ese es el archivo elegido]
- Contenido de los 24 días: solo en `assets/calendario.json`. [P]
- El ViewModel emite estados o `@StringRes`; la pantalla resuelve el texto. [P]
- Español rioplatense. Nombres de código en inglés; nombres de carpetas y clases consistentes. [P]

## 4. Tema [U]

- `ui/theme/`: `Color.kt`, `ThemeStyle.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Theme.kt`.
- Colores solo en `Color.kt`, **un único archivo** para toda la app (temas, cajitas, arbolito, easter eggs y juego; por eso puede pasar las 300 líneas); las pantallas usan `MaterialTheme.colorScheme` o colores semánticos del tema. Ningún `Color(0x...)` ni `Color.White`/`Color.Black` fuera de `Color.kt`.
- Tipografías, formas y espaciados repetidos también salen del tema. [P]
- Al diseñar pantallas, usar la skill `frontend-design`. [U]

## 5. Componentes y helpers

- Lo que se repite se componetiza. [U]
- Usado en una pantalla: `screens/<pantalla>/components/`. Usado en dos o más: `ui/components/`. [P]
- Componentes sin estado propio de negocio, con `modifier: Modifier = Modifier` y `@Preview`. [P]
- Funciones puras compartidas (formato de fecha, normalización de códigos): `core/helper/`, con nombres específicos. Nada de `Utils.kt` genérico. [P]
- Constantes compartidas (claves, límites de WhatsApp, cantidad de días): `core/constants/`. [P]

## 6. Capas [P]

- Dependencias: `ui → domain → model`; `data` implementa interfaces de repositorio definidas en `domain`.
- `model` y `domain` son Kotlin puro, sin Android ni Compose.
- Reglas de fechas solo en `domain/time`. La hora entra por `AppClock`; nunca `LocalDate.now()` suelto.
- Inyección manual con `AppContainer`; sin Hilt por ahora.
- Un archivo por clase pública principal. Si pasa las ~300 líneas, evaluar dividirlo.
- Sin `!!`, sin excepciones tragadas en silencio, sin I/O en el hilo principal.
- Versiones solo en `gradle/libs.versions.toml`.

## 7. Verificación [P]

- Reglas de dominio con tests: desbloqueo, códigos, progreso y Modo Tester.
- Antes de dar una etapa por terminada: `./gradlew assembleDebug testDebugUnitTest lintDebug`.
- Accesibilidad: zonas táctiles de 48 dp, `contentDescription` en lo significativo y respeto por animaciones reducidas.
- Commits chicos, por etapa y solo cuando se pidan.
