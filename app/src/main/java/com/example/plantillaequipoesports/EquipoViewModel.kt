package com.example.plantillaequipoesports

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

/**
 * Guarda la plantilla. Un ViewModel sobrevive al giro del móvil,
 * así que la lista no se pierde aunque se vuelva a crear la pantalla.
 * Las dos pantallas usan este mismo ViewModel.
 */
class EquipoViewModel : ViewModel() {

    val nombreEquipo = "TEAM TITANS"

    // Lista observable: cuando cambia, Compose vuelve a pintar el listado y el contador.
    val jugadores = mutableStateListOf(
        Jugador(1, "Alejandro Portillo", "AlexPro", "Atacante", 21, 87, R.drawable.jugador1),
        Jugador(2, "Marta Sanchez Trillo", "MartaGG", "Soporte", 20, 84, R.drawable.jugador3),
        Jugador(3, "Xavi Colom Rives", "ShadowX", "Defensor", 24, 91, R.drawable.jugador2),
        Jugador(4, "Daniel Rodriguez Tovar", "Destroyer", "Atacante", 23, 89, R.drawable.jugador4),
        Jugador(5, "Dorotea Barceló Mir", "Dory", "Atacante", 23, 90, R.drawable.jugador5),
    )

    private var siguienteId = 6

    fun agregar(nombre: String, nickname: String, rol: String, edad: Int, nivel: Int) {
        jugadores.add(
            Jugador(siguienteId, nombre, nickname, rol, edad, nivel, R.drawable.baseline_person_24)
        )
        siguienteId++
    }

    fun editar(id: Int, nombre: String, nickname: String, rol: String, edad: Int, nivel: Int) {
        val indice = jugadores.indexOfFirst { it.id == id }
        if (indice != -1) {
            jugadores[indice] = jugadores[indice].copy(
                nombre = nombre, nickname = nickname, rol = rol, edad = edad, nivel = nivel
            )
        }
    }

    fun eliminar(jugador: Jugador) {
        jugadores.remove(jugador)
    }
}
