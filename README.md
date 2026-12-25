# Scrabble Pro — Anotador Inteligente de Scrabble en Español

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B%20%7C%20Target%2035-3DDC84?style=flat-square&logo=android&logoColor=white)
![License](https://img.shields.io/badge/Licencia-MIT-F59E0B?style=flat-square)

**Scrabble Pro** es una aplicación nativa para Android desarrollada en **Kotlin** y **Jetpack Compose**, diseñada con una estética minimalista, táctil y moderna inspirada en el tablero clásico de Scrabble en español.

Calcula automáticamente puntuaciones con las **reglas oficiales del Scrabble en español**, incluyendo detección automática de dígrafos (**CH**, **LL**, **RR**), la letra **Ñ**, comodines (`*`), multiplicadores por ficha y palabra, bonificación de **¡Bingo! (+50 pts)**, historial editable y récords en tiempo real.

---

## Descarga Rápida (APK para Android)

Puedes descargar e instalar la versión optimizada (**1.2 MB**) directamente en tu teléfono Android:

- **Descarga directa:** [ScrabblePro-v1.0.0.apk](https://github.com/rotsen93/ScrabblePro/raw/main/releases/ScrabblePro-v1.0.0.apk)
- También disponible en la sección de **[Releases](https://github.com/rotsen93/ScrabblePro/releases/tag/v1.0.0)**.

1. Descarga `ScrabblePro-v1.0.0.apk` en tu dispositivo Android (API 24+).
2. Abre el archivo (si Android lo solicita, permite la instalación desde orígenes desconocidos para tu navegador o gestor de archivos).
3. ¡Listo para jugar!

---

## Características Principales

### 1. Pantalla de Configuración (Setup)
- Alta y eliminación ágil de jugadores (entre **2 y 8 jugadores**) con avatares circulares y orden de turno.
- Validación de nombres vacíos y duplicados.
- Botón **Iniciar Partida** deshabilitado automáticamente hasta que haya al menos **2 jugadores**.

### 2. Pantalla de Juego Activo (Scoreboard)
- **Indicador de Turno Activo:** Banner superior con pulso animado que muestra de quién es el turno actual y un botón **Pasar** para avanzar manualmente al siguiente jugador.
- **Avance Automático de Turno:** Al guardar una nueva jugada, el turno avanza automáticamente al siguiente jugador.
- **Tarjetas de Jugadores:** Muestran inicial en círculo, nombre, cantidad de jugadas, puntaje total animado en grande y accesos táctiles a **+ Añadir Jugada** y **Ver Historial**.
- **Récords de la Partida:** Tarjeta dinámica que actualiza en tiempo real la **Mejor Palabra** y el **Mejor Puntaje** registrado en la partida.
- **Tabla de Valores Oficial (Desplegable):** Referencia rápida de los puntos del Scrabble en español siempre a la mano.
- **Reinicio Seguro:** Botón en la cabecera que solicita confirmación mediante un modal personalizado (sin diálogos nativos genéricos).
- **Persistencia Automática:** La partida en curso se guarda automáticamente en el dispositivo (`SharedPreferences` + JSON) para que nunca pierdas el marcador al cerrar la app.

### 3. Calculadora de Turno Inteligente
- **Entrada Inteligente de Palabra:** Acepta únicamente letras en español (`A–Z`, `Ñ`, normalizando vocales acentuadas) y `*` para comodines, con botón rápido dedicado para insertar `*`.
- **Detección Automática de Dígrafos:** Agrupa automáticamente `CH`, `LL` y `RR` como una sola ficha con su puntaje oficial (`CH = 5`, `LL = 8`, `RR = 8`).
- **Multiplicadores por Letra (Fichas Táctiles):** Al tocar cualquier ficha, cicla suavemente con retroalimentación háptica entre:
  1. **Normal** — Gris cálido (`×1`)
  2. **Doble Letra (DL)** — Azul (`×2`)
  3. **Triple Letra (TL)** — Rojo (`×3`)
  4. **Comodín** — Borde punteado (`0 pts`)
- **Multiplicadores de Palabra:** Botones táctiles para `x1` (Normal), `x2` (Doble) y `x3` (Triple).
- **¡Bingo! (+50 pts):** Botón conmutador para añadir la bonificación oficial de 50 puntos al usar las 7 fichas del atril.
- **Fórmula Oficial en Tiempo Real:** Muestra el desglose matemático al instante:
  $$\text{Total} = \left(\sum \text{Fichas con multiplicador individual}\right) \times \text{Multiplicador de Palabra} + 50\text{ (si hay Bingo)}$$
- **Ajuste Manual:** Campo numérico total editable directamente para ajustes especiales, penalizaciones o bonificaciones personalizadas, con opción rápida de volver al cálculo automático.

### 4. Historial y Edición de Jugadas
- Lista completa de todas las jugadas de cada jugador con número de turno, palabra, etiquetas (`x2`, `x3`, `¡Bingo!`, `Ajuste manual`) y puntos.
- **Editar:** Reabre la calculadora precargando la palabra, multiplicadores por ficha, multiplicador de palabra, estado de Bingo y ajuste manual.
- **Eliminar:** Borra la jugada previa confirmación en un modal personalizado.
- **Recálculo Instantáneo:** Toda edición o eliminación recalcula al instante el puntaje total del jugador y los récords de la partida.

---

## Tabla de Valores Oficial en Español

| Puntos | Fichas |
| :---: | :--- |
| **1 pt** | `A` `E` `O` `I` `S` `N` `L` `R` `U` `T` |
| **2 pts** | `D` `G` |
| **3 pts** | `C` `B` `M` `P` |
| **4 pts** | `H` `F` `V` `Y` |
| **5 pts** | `CH` `Q` |
| **8 pts** | `J` `LL` `Ñ` `RR` `X` |
| **10 pts** | `Z` |
| **0 pts** | `*` (Comodín) |

### Ejemplo de Cálculo
Para la palabra **`QUIJOTE`** con **`J` en Doble Letra (DL)**, **Palabra Doble (`x2`)** y **¡Bingo!**:
- Fichas: `Q(5) + U(1) + I(1) + J(8×2=16) + O(1) + T(1) + E(1) = 26`
- Fórmula: `26 × 2 + 50 (Bingo) = 102 pts`

---

## Sistema de Diseño (UI/UX)

| Elemento | Color | Hex |
| :--- | :--- | :---: |
| Fondo principal (tablero crema) | Crema cálido | `#F8F6F0` |
| Tarjetas y superficies | Blanco puro | `#FFFFFF` |
| Acento principal / madera | Ámbar | `#F59E0B` |
| Texto principal | Piedra oscuro | `#1C1917` |
| Doble Letra (DL) | Azul | `#2563EB` / `#DBEAFE` |
| Triple Letra (TL) | Rojo | `#DC2626` / `#FEE2E2` |
| Comodín | Borde punteado piedra | `#78716C` / `#FAF8F4` |

Todos los cuadros de confirmación (reiniciar partida y eliminar jugada) y hojas modales (calculadora e historial) están construidos como **modales animados personalizados** en Compose, sin diálogos nativos genéricos del sistema.

---

## Arquitectura del Proyecto

La aplicación sigue **MVVM + Flujo Unidireccional de Datos (UDF)** con `StateFlow` y una separación clara entre motor de dominio, persistencia y capa UI:

```text
ScrabblePro/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/scrabblepro/app/
│       │   │   ├── MainActivity.kt                  # Punto de entrada edge-to-edge
│       │   │   ├── model/
│       │   │   │   └── ScrabbleModels.kt            # Modelos serializables del juego
│       │   │   ├── domain/
│       │   │   │   └── SpanishScrabbleEngine.kt     # Motor de dígrafos, puntuación y récords
│       │   │   ├── data/
│       │   │   │   └── MatchStorage.kt              # Persistencia JSON (SharedPreferences)
│       │   │   ├── viewmodel/
│       │   │   │   └── ScrabbleViewModel.kt         # Estado reactivo y flujo de partida
│       │   │   └── ui/
│       │   │       ├── ScrabbleProApp.kt            # Orquestador de pantallas y modales
│       │   │       ├── theme/ScrabbleTheme.kt       # Paleta crema/ámbar/piedra y tipografía
│       │   │       ├── components/ScrabbleComponents.kt # Fichas táctiles y modales propios
│       │   │       └── screens/
│       │   │           ├── SetupScreen.kt           # Configuración de jugadores
│       │   │           ├── ScoreboardScreen.kt      # Marcador activo y récords
│       │   │           ├── TurnCalculatorModal.kt   # Calculadora de turno interactiva
│       │   │           └── PlayerHistoryModal.kt    # Historial y edición de jugadas
│       │   └── res/                                 # Ícono adaptativo vectorial y tema base
│       └── test/java/com/scrabblepro/app/
│           ├── SpanishScrabbleEngineTest.kt         # Pruebas de dígrafos, valores y fórmula
│           └── ScrabbleViewModelTest.kt             # Pruebas de turnos, edición y recálculo
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## Compilación y Pruebas Locales

### Requisitos
- **Android Studio Ladybug** o superior (o línea de comandos con **JDK 17+** y **Android SDK 35**).

### Abrir en Android Studio
1. Clona este repositorio:
   ```bash
   git clone https://github.com/rotsen93/ScrabblePro.git
   ```
2. Abre la carpeta `ScrabblePro` en Android Studio.
3. Espera a que Gradle sincronice y pulsa **Run** en un emulador o dispositivo Android físico (API 24+).

### Línea de Comandos (Gradle Wrapper)
```bash
# Ejecutar todas las pruebas unitarias (11 tests)
./gradlew testDebugUnitTest

# Compilar el APK de depuración
./gradlew assembleDebug

# Compilar el APK optimizado con R8 (~1.2 MB)
./gradlew assembleRelease
```

El APK optimizado quedará en `app/build/outputs/apk/release/app-release.apk`.

---

## Stack Tecnológico
- **Lenguaje:** Kotlin 2.0.21
- **UI:** Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended
- **Estado y Ciclo de Vida:** `ViewModel`, `StateFlow`, `lifecycle-runtime-compose`
- **Serialización y Persistencia:** `kotlinx-serialization-json` + `SharedPreferences`
- **Pruebas:** JUnit 4

---

## Licencia

Distribuido bajo licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más información.
