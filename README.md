# Team Titans · Plantilla de eSports 2.0 (con navegación)

Aplicación Android para gestionar la plantilla de un equipo de eSports, ahora con **dos pantallas**: la **plantilla** y el **alta de jugador**. Permite **añadir**, **editar** y **eliminar** jugadores, y la lista se actualiza sola en pantalla.

**Módulo:** Programación Multimedia y Dispositivos Móviles (2.º DAM)
**Tecnologías:** Kotlin · Jetpack Compose · Material 3 · **Navigation 3** (`NavDisplay`) · **ViewModel** · Android Studio

---

## Qué hace la app

### Pantalla 1 · Plantilla del equipo
- Nombre del equipo y **número de integrantes** (se actualiza después de cada cambio).
- Una `LazyColumn` con una **tarjeta por jugador**: foto, nickname, nombre, rol, edad y nivel.
- Si la plantilla está **vacía**, un mensaje invita a crear el primer jugador.
- Botón **Añadir jugador**, que abre el formulario.
- En cada tarjeta, **Editar** y **Eliminar** (con diálogo de confirmación).

### Pantalla 2 · Alta de jugador
- El formulario se abre con los **campos vacíos**.
- Si falta un dato obligatorio o es incorrecto, un mensaje en amarillo dice **qué campo** hay que corregir y el formulario **sigue abierto**.
- **Guardar:** si los datos son válidos, añade el jugador **una sola vez** y vuelve al listado actualizado.
- **Cancelar** o **Atrás:** descarta lo escrito y vuelve a la plantilla sin cambiarla.
- **Editar** usa esta misma pantalla, pero con los datos del jugador ya puestos, el título «EDITAR JUGADOR» y el botón «Guardar cambios».

---

## Cómo está montada

| Archivo | Qué hace |
|---|---|
| `Jugador.kt` | La `data class Jugador`: el molde con los datos de un jugador. |
| `EquipoViewModel.kt` | Guarda la **lista** (`mutableStateListOf`) y tiene `agregar()`, `editar()` y `eliminar()`. |
| `MainActivity.kt` | La **única Activity**. Define los destinos (`Plantilla`, `Alta`, `Editar(id)`), la **pila** (`rememberNavBackStack`) y el `NavDisplay`. |
| `PantallaPlantilla.kt` | Pantalla 1 y la `TarjetaJugador`. |
| `PantallaAlta.kt` | Pantalla 2: el formulario con sus validaciones (sirve para alta y para editar). |

### La navegación es una pila
```kotlin
val backStack = rememberNavBackStack(Plantilla)   // empieza solo con la plantilla
backStack.add(Alta)                               // ir al formulario
backStack.removeLastOrNull()                      // volver (Guardar, Cancelar o Atrás)
```
`NavDisplay` enseña siempre la pantalla que está **arriba** de la pila. Al volver, el destino de alta se **quita** de la pila; por eso el listado nunca se duplica.

### Un único ViewModel para las dos pantallas
```kotlin
val equipo: EquipoViewModel = viewModel()
```
Las pantallas **no guardan la lista**: la reciben como parámetro y avisan con **lambdas** (`onAgregar`, `onEditar`, `onEliminar`, `onGuardar`, `onCancelar`). Quien cambia la lista es el ViewModel.

**¿Por qué un ViewModel?** Al girar el móvil, Android vuelve a crear la Activity y todo lo que estaba en `remember` se pierde. El ViewModel **sobrevive al giro**, así que los jugadores se conservan.

### Guardar una sola vez
```kotlin
if (backStack.lastOrNull() == Alta) {
    equipo.agregar(...)
    backStack.removeLastOrNull()
}
```
Si se pulsa Guardar dos veces muy rápido, la segunda vez ya no estamos en Alta y no se añade otra vez.

---

## Pruebas hechas antes de entregar

- ✅ Guardar dos jugadores: aparecen los dos y el contador sube en dos (de 5 a 7).
- ✅ Alta incompleta: sale el mensaje del campo que falta y el formulario sigue abierto. Al corregirlo, se guarda.
- ✅ Cancelar un alta, y repetir con Atrás: la lista conserva los mismos jugadores.
- ✅ Girar el móvil en el listado: se conservan los jugadores. Eliminar uno: el contador baja.
- ✅ Extra: editar un jugador y guardar los cambios.

Probado en un móvil Samsung real.

---

## Lo que he aprendido

### Paréntesis y llaves
- `( )` → **configuración**: cómo es el elemento (`modifier`, colores, `onClick`...).
- `{ }` → **contenido**: qué hay dentro (otros elementos, el texto de un botón).
- Entre paréntesis, coma después de cada cosa (también vale después de la última). Entre llaves, sin comas.

### Crear una variable o usarla
- **Con `val` / `var` delante**, la variable **se crea** en ese momento.
- **Sin `val`**, ya existía y solo se le da un valor nuevo (`error = ""`).
- Una variable vive dentro de las llaves donde se crea (**ámbito**). Las que se crean dentro de un `onClick` solo existen durante ese clic.

### `remember` frente a `rememberSaveable`
| | `remember` | `rememberSaveable` |
|---|---|---|
| Se conserva al redibujar la pantalla | ✅ | ✅ |
| Se conserva al girar el móvil | ❌ | ✅ |

La lista **no** puede ser `rememberSaveable`: por eso ahora vive en el **ViewModel**, que sí sobrevive al giro. Al **cerrar** la app, la lista vuelve a los 5 jugadores iniciales: para guardarla haría falta una base de datos.

### Estado: la pantalla se redibuja sola
Se cambia una variable de estado y Compose redibuja:
- `jugadorAEliminar = null` → no hay diálogo. Con un jugador → sale el diálogo.
- Al añadir o quitar de la **lista observable** del ViewModel, el listado y el contador se actualizan solos.

### Funciones que avisan
Ni la tarjeta ni las pantallas pueden cambiar la lista, porque está en el ViewModel. Reciben **acciones** (lambdas) y solo avisan de que se ha pulsado:
```kotlin
fun TarjetaJugador(jugador: Jugador, onEditar: () -> Unit, onEliminar: () -> Unit)
```
Una acción siempre va entre llaves: `onEliminar = { jugadorAEliminar = jugador }`.

### Validar
- `trim()` quita los espacios del principio y del final.
- `isBlank()` comprueba si un texto está vacío.
- `toIntOrNull()` convierte texto a número, o da `null` si no se puede ("abc").
- Cadena `if / else if / else`: se comprueba en orden y solo se añade en el `else` final. Mejor comprobar los campos en el mismo orden en que salen en pantalla.

### Editar un jugador de la lista
```kotlin
val indice = jugadores.indexOfFirst { it.id == id }   // posición del jugador
jugadores[indice] = jugadores[indice].copy(nombre = ..., nivel = ...)   // copia cambiando solo esos datos
```
`copy` mantiene lo que no se le indica, así que el **id** y la **imagen** se conservan.

### Textos con variables
- `"$edad años"` → una variable sola.
- `"${jugador.edad} años"` → si hay un punto, con llaves.

### Colores
`Color.White`, `Black`, `Red`, `Yellow`, `Green`, `Blue`, `Gray`, `LightGray`, `DarkGray`, `Cyan`, `Magenta`, `Transparent`.
Cualquier otro: `Color(0xFF` + código hexadecimal + `)`, como en Figma.

---

## Atajos de Android Studio

| Atajo | Para qué sirve |
|---|---|
| **Alt + Enter** | Arreglar lo que sale en rojo, sobre todo añadir el import que falta |
| **Code → Reformat Code** (Ctrl + Alt + L) | Ordenar las sangrías para ver qué está dentro de qué |
| **Mayús + F6** | Cambiar un nombre en todos los sitios a la vez |
| **Ctrl + Z** / **Ctrl + Mayús + Z** | Deshacer / rehacer |
| **Escape** | Cerrar una sugerencia o un aviso sin aceptarlo |
| **Ctrl + clic** sobre un nombre | Ir a donde está definido |
| **Ctrl + /** | Comentar o descomentar una línea |
| **Ctrl + P** (dentro de los paréntesis) | Ver los parámetros que acepta una función |
| **Ctrl + Espacio** | Ver las sugerencias de autocompletado |
| **Ctrl + F** | Buscar en el archivo |

**Trucos:**
- Con el cursor justo después de una `{` o un `(`, Android Studio marca su pareja.
- Escribir primero el esqueleto vacío (`Button() { }`, `if () { } else { }`) y rellenarlo después.
- Una variable en **gris** significa que no se usa en ningún sitio.
- Si el emulador se cuelga: *Device Manager → ⋮ → Cold Boot Now* (o probar directamente en el móvil por USB).
- Los archivos **nuevos** no se suben solos a GitHub: en la ventana de Commit hay que marcarlos en *Unversioned Files*.
- Si sale "Module not specified": *Edit Configurations → Module → …app*.

---

## Cómo ejecutarla

1. Clonar el repositorio y abrirlo con Android Studio.
2. Esperar a que termine la sincronización de Gradle (la primera vez descarga Navigation 3 y ViewModel; hace falta internet).
3. Ejecutar con ▶ en un emulador o en un móvil.

---