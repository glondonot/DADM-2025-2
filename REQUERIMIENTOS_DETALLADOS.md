# Requerimientos Detallados - Tic-Tac-Toe para Android

## Resumen General del Proyecto

Este proyecto consiste en desarrollar una aplicación de Tic-Tac-Toe (Gato/Tres en línea) para Android a través de 4 retos progresivos. El objetivo principal es portar un juego de consola a Android manteniendo la UI y la lógica desacopladas, implementando una arquitectura limpia donde `AndroidTicTacToeActivity` maneja la interfaz y `TicTacToeGame` contiene la lógica del juego.

---

## 🎯 RETO 3: Base Funcional con Botones

### Objetivos
Crear la base funcional del juego con interfaz de botones y lógica separada.

### Componentes Principales

#### 1. Estructura del Proyecto
- **Clases principales:**
  - `AndroidTicTacToeActivity`: Maneja la UI y eventos
  - `TicTacToeGame`: Contiene toda la lógica del juego
- **Constantes requeridas:**
  - `HUMAN_PLAYER`: Jugador humano (X)
  - `COMPUTER_PLAYER`: CPU (O) 
  - `OPEN_SPOT`: Celda vacía

#### 2. Lógica del Juego (TicTacToeGame)
**Métodos públicos obligatorios:**
- `clearBoard()`: Limpia el tablero para nueva partida
- `setMove(int position, char player)`: Coloca jugada en posición específica
- `getComputerMove()`: Calcula la jugada de la CPU
- `checkForWinner()`: Verifica ganador o empate

**Algoritmo de IA Simple:**
1. **Ganar**: Si puede ganar en un movimiento, lo hace
2. **Bloquear**: Si el humano puede ganar, lo bloquea
3. **Aleatorio**: Si no hay amenazas, juega aleatoriamente

#### 3. Interfaz de Usuario
**Layout (res/layout/main.xml):**
- `TableLayout` con 3 filas de `TableRow`
- 9 `Button` elementos (IDs: one, two, three... nine)
- `TextView` para mostrar estado del juego
- Diseño 3×3 visible en Graphical Layout

**Vinculación UI ↔ Lógica:**
- Array `mBoardButtons[]` con referencias a los 9 botones
- `mInfoTextView` para mensajes de estado
- `OnClickListener` para cada celda

#### 4. Flujo de Juego
1. Jugador humano hace clic en celda vacía
2. Se coloca X y se verifica ganador
3. CPU calcula su jugada y coloca O
4. Se verifica ganador nuevamente
5. Se actualiza mensaje de estado

#### 5. Control de Partida
- Variable `mGameOver` previene jugadas tras finalizar
- Menú "New Game" (provisional en código)
- `startNewGame()` reinicia modelo y UI

#### 6. Externalización de Strings
- Todos los textos de turno/resultado en `res/values/strings.xml`
- Sin literales duros en código Java/Kotlin

#### 7. Funciones Extra (Opcionales)
- Alternar quién comienza la partida
- Contadores de victorias (Human/Android/Ties)
- Layout con `RelativeLayout` para marcadores

---

## 🎯 RETO 4: Menús y Diálogos

### Objetivos
Implementar sistema de menús XML y diálogos interactivos para mejorar la experiencia de usuario.

#### 1. Menú Principal (res/menu/options_menu.xml)
**Items obligatorios:**
- `new_game`: Nueva partida
- `ai_difficulty`: Configurar dificultad de IA
- `quit`: Salir de la aplicación
- **Incluir iconos apropiados** para cada opción

#### 2. Diálogo de Dificultad
**Implementación con AlertDialog:**
- `showDialog(DIALOG_DIFFICULTY_ID)`
- Radio buttons con opciones:
  - **Easy**: IA básica
  - **Harder**: IA intermedia  
  - **Expert**: IA avanzada
- Conectar selección con `mGame.setDifficultyLevel()`
- Mostrar `Toast` confirmando cambio

**Comportamiento de IA por Nivel:**
- **Easy**: Más jugadas aleatorias
- **Harder**: Balance entre estrategia y aleatoriedad
- **Expert**: Siempre juega óptimamente

#### 3. Confirmación de Salida
- `AlertDialog` con botones Yes/No
- "Yes" ejecuta `finish()` para cerrar Activity
- "No" cancela la acción

#### 4. Función Extra: Diálogo About
- Layout personalizado `about_dialog.xml`
- Información del autor
- Icono de la aplicación
- Usar `LayoutInflater` en AlertDialog

---

## 🎯 RETO 5: Gráficos Personalizados y Sonido

### Objetivos
Reemplazar botones con gráficos personalizados y agregar efectos de sonido.

#### 1. BoardView (Custom View)
**Características:**
- Extiende `View`
- Constante `GRID_WIDTH` para dimensiones
- `Bitmap` para imágenes X y O
- `Paint` con anti-aliasing

**Métodos principales:**
- `initialize()`: Carga bitmaps
- `onDraw(Canvas)`: Dibuja grilla y piezas
- `setGame(TicTacToeGame)`: Vincula con lógica

#### 2. Sistema de Dibujo
**Dibujo de Grilla:**
- Calcular `cellWidth` y `cellHeight` dinámicamente
- Dibujar líneas de separación centradas
- Grilla 3×3 visible y proporcional

**Dibujo de Piezas:**
- Iterar posiciones 0-8
- Calcular `Rect(left, top, right, bottom)` por celda
- `drawBitmap()` según ocupante de la celda
- Escalado automático de bitmaps

#### 3. Detección de Input Táctil
**OnTouchListener:**
- Mapear coordenadas (x,y) → (row,col) → position
- Llamar `setMove()` en posición válida
- Prevenir jugadas si `mGameOver = true`
- `invalidate()` para redibujar BoardView

#### 4. Sistema de Sonido
**MediaPlayer Setup:**
- Carpeta `raw/` con archivos MP3
- Sonidos diferenciados para jugador humano y CPU
- Crear MediaPlayer en `onResume()`
- `release()` en `onPause()` para evitar memory leaks

**Reproducción:**
- Reproducir sonido apropiado en `setMove()`
- Gestionar ciclo de vida correctamente

#### 5. Función Extra: Delay de CPU
- `Handler.postDelayed()` con retraso de ~1 segundo
- Permitir visualizar mensaje "Android's turn"
- Sonidos secuenciados sin bloquear UI
- Mejor experiencia de usuario

#### 6. Integración con Layout
- Reemplazar `TableLayout` por `<BoardView>`
- ID: `@+id/board`
- `mBoardView.setGame(mGame)` en Activity
- `mBoardView.invalidate()` en `startNewGame()`

---

## 🎯 RETO 6: Orientación y Persistencia

### Objetivos
Soporte completo para cambios de orientación y persistencia de datos.

#### 1. Layouts por Orientación
**Portrait (res/layout/main.xml):**
- Layout vertical estándar
- Board centrado

**Landscape (res/layout-land/main.xml):**
- Board más pequeño a la izquierda
- TextViews de información a la derecha
- Posible uso de `RelativeLayout`
- Optimización de espacio horizontal

**Tema:**
- `Theme.NoTitleBar` para maximizar espacio

#### 2. Persistencia en Rotación
**onSaveInstanceState(Bundle):**
- Estado del tablero: `char[]` con `mGame.getBoardState()`
- `mGameOver`: Estado de fin de partida
- Texto de información actual
- Marcadores (Human/CPU/Ties)
- Turno actual o `mGoFirst`

**Restauración:**
- `onCreate()` cuando `savedInstanceState != null`
- O usar `onRestoreInstanceState()`
- Método `setBoardState(char[])` en TicTacToeGame

#### 3. Persistencia Entre Ejecuciones
**SharedPreferences:**
- Nombre: `"ttt_prefs"`
- Modo: `MODE_PRIVATE`
- Guardar en `onStop()`: marcadores de victorias
- Restaurar en `onCreate()`: cargar puntajes guardados

**Menú Reset Scores:**
- Nueva opción en menú
- Poner contadores en 0
- Limpiar SharedPreferences

#### 4. Manejo de Condiciones de Carrera
**Problema:** Rotación durante turno de CPU
- Handler de instancia anterior puede ejecutar en Activity destruida
- **Solución:** Al recrear Activity, si es turno de CPU, programar nuevo `postDelayed()`
- Evitar crashes por referencias inválidas

#### 5. Función Extra: Persistir Dificultad
- Mapear enum de dificultad a int
- Guardar/restaurar en SharedPreferences
- Mantener configuración entre sesiones

---

## 📋 Plan de Implementación Sugerido

### Fase 1 - Reto 3 (Base Funcional)
1. ✅ **Estructura**: Crear clases y constantes
2. ✅ **Lógica**: Portar algoritmos de consola
3. ✅ **UI**: Layout con TableLayout y botones
4. ✅ **Vinculación**: Conectar UI con lógica
5. ✅ **Control**: Implementar mGameOver
6. ✅ **Menú**: New Game provisional
7. ✅ **Strings**: Externalizar a strings.xml
8. 🔲 **Extra**: Contadores y alternancia

### Fase 2 - Reto 4 (Menús y Diálogos)
1. 🔲 **Menú XML**: options_menu.xml con iconos
2. 🔲 **Dificultad**: AlertDialog con radio buttons
3. 🔲 **Quit**: Confirmación de salida
4. 🔲 **Extra**: Diálogo About

### Fase 3 - Reto 5 (Gráficos y Sonido)
1. 🔲 **BoardView**: Custom View básico
2. 🔲 **Dibujo**: Grilla y bitmaps
3. 🔲 **Touch**: Detección táctil
4. 🔲 **Sonido**: MediaPlayer y recursos
5. 🔲 **Extra**: Delay de CPU

### Fase 4 - Reto 6 (Orientación y Persistencia)
1. 🔲 **Layouts**: Portrait y landscape
2. 🔲 **Rotación**: Save/restore state
3. 🔲 **SharedPrefs**: Persistencia entre ejecuciones
4. 🔲 **Race condition**: Manejo de Handler
5. 🔲 **Extra**: Persistir dificultad

---

## 🏆 Criterios de Evaluación

### Reto 3
- ✅ Compila sin errores
- ✅ TicTacToeGame tiene constantes requeridas
- ✅ Métodos públicos funcionan correctamente
- ✅ Layout 3×3 se previsualiza correctamente
- ✅ UI conectada con lógica
- ✅ Bloqueos funcionan tras fin de partida
- ✅ Menú reinicia partida
- ✅ Sin strings literales en código

### Reto 4
- 🔲 Menú XML se infla con iconos visibles
- 🔲 IA cambia comportamiento según dificultad
- 🔲 Confirmación cierra Activity correctamente
- 🔲 Diálogo About con información completa

### Reto 5
- 🔲 Bitmaps cargan sin crashes
- 🔲 Grilla visible y centrada
- 🔲 X/O aparecen en celdas correctas
- 🔲 Juego funciona con vista personalizada
- 🔲 Touch coloca X, CPU responde
- 🔲 Sonidos correctos, sin memory leaks
- 🔲 UI no se bloquea, mensajes claros

### Reto 6
- 🔲 Landscape: todo visible sin deformación
- 🔲 Rotación: partida continúa sin jugadas extra
- 🔲 Puntajes se conservan entre ejecuciones
- 🔲 Reset limpia contadores
- 🔲 No crashes en condiciones de carrera
- 🔲 Dificultad persiste entre sesiones

---

## 🛠 Tecnologías y Conceptos Clave

### Android Framework
- Activities y lifecycle
- Layouts (TableLayout, RelativeLayout)
- Views y Custom Views
- Canvas y drawing operations
- Touch event handling
- Menu system
- Dialogs (AlertDialog)

### Persistencia
- Bundle (savedInstanceState)
- SharedPreferences
- Resource management

### Multimedia
- MediaPlayer
- Audio resource management
- Raw resources

### UI/UX
- Orientation support
- Theme customization
- String externalization
- Icon integration

### Arquitectura
- Separation of concerns (UI vs Logic)
- Event handling
- State management
- Resource lifecycle