package com.example.plantillaequipoesports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.plantillaequipoesports.ui.theme.PlantillaEquipoESportsTheme
import kotlinx.serialization.Serializable

// Los dos destinos de la navegación
@Serializable
data object Plantilla : NavKey

@Serializable
data object Alta : NavKey

// Editar lleva dentro el id del jugador que se edita
@Serializable
data class Editar(val id: Int) : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantillaEquipoESportsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Un único ViewModel para las dos pantallas
                    val equipo: EquipoViewModel = viewModel()

                    // La pila de pantallas: empieza solo con la plantilla
                    val backStack = rememberNavBackStack(Plantilla)

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },   // botón Atrás del móvil
                        entryProvider = entryProvider {
                            entry<Plantilla> {
                                PantallaPlantilla(
                                    nombreEquipo = equipo.nombreEquipo,
                                    jugadores = equipo.jugadores,
                                    onAgregar = { backStack.add(Alta) },
                                    onEditar = { jugador -> backStack.add(Editar(jugador.id)) },
                                    onEliminar = { jugador -> equipo.eliminar(jugador) },
                                )
                            }
                            entry<Alta> {
                                PantallaAlta(
                                    onGuardar = { nombre, nickname, rol, edad, nivel ->
                                        // Solo si seguimos en Alta: evita guardar dos veces con un doble toque
                                        if (backStack.lastOrNull() == Alta) {
                                            equipo.agregar(nombre, nickname, rol, edad, nivel)
                                            backStack.removeLastOrNull()   // quita Alta de la pila
                                        }
                                    },
                                    onCancelar = { backStack.removeLastOrNull() },
                                )
                            }
                            entry<Editar> { clave ->
                                // Misma pantalla que el alta, pero con los datos del jugador ya puestos
                                PantallaAlta(
                                    jugador = equipo.jugadores.find { it.id == clave.id },
                                    onGuardar = { nombre, nickname, rol, edad, nivel ->
                                        if (backStack.lastOrNull() == clave) {
                                            equipo.editar(clave.id, nombre, nickname, rol, edad, nivel)
                                            backStack.removeLastOrNull()
                                        }
                                    },
                                    onCancelar = { backStack.removeLastOrNull() },
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
