package com.example.plantillaequipoesports

import androidx.annotation.DrawableRes

data class Jugador(
    val id: Int,
    val nombre: String,
    val nickname: String,
    val rol: String,
    val edad: Int,
    val nivel: Int,
    @DrawableRes val imagen: Int,
)
