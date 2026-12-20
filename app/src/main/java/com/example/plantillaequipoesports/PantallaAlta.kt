package com.example.plantillaequipoesports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantalla 2: alta de jugador (y también edición, si recibe un jugador).
 * Los campos viven aquí: al salir de la pantalla se descartan solos,
 * y al volver a entrar el formulario aparece vacío.
 */
@Composable
fun PantallaAlta(
    jugador: Jugador? = null,   // null = alta nueva; con jugador = editar
    onGuardar: (nombre: String, nickname: String, rol: String, edad: Int, nivel: Int) -> Unit,
    onCancelar: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(jugador?.nombre ?: "") }
    var nickname by rememberSaveable { mutableStateOf(jugador?.nickname ?: "") }
    var rol by rememberSaveable { mutableStateOf(jugador?.rol ?: "") }
    var edadTexto by rememberSaveable { mutableStateOf(jugador?.edad?.toString() ?: "") }
    var nivelTexto by rememberSaveable { mutableStateOf(jugador?.nivel?.toString() ?: "") }
    var error by rememberSaveable { mutableStateOf("") }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.Yellow,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.Yellow,
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.Yellow,
        cursorColor = Color.Black,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Red)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (jugador == null) "NUEVO JUGADOR" else "EDITAR JUGADOR",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, bottom = 24.dp),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = 3.sp
        )

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(), colors = coloresCampo)
        OutlinedTextField(nickname, { nickname = it }, label = { Text("Apodo") },
            modifier = Modifier.fillMaxWidth(), colors = coloresCampo)
        OutlinedTextField(rol, { rol = it }, label = { Text("Rol") },
            modifier = Modifier.fillMaxWidth(), colors = coloresCampo)
        OutlinedTextField(edadTexto, { edadTexto = it }, label = { Text("Edad") },
            modifier = Modifier.fillMaxWidth(), colors = coloresCampo,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(nivelTexto, { nivelTexto = it }, label = { Text("Nivel") },
            modifier = Modifier.fillMaxWidth(), colors = coloresCampo,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

        // Mensaje que dice qué campo hay que corregir
        if (error.isNotEmpty()) {
            Text(error, color = Color.Yellow, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Button(onClick = {
                // Las mismas reglas de validación que tenías
                val nombreLimpio = nombre.trim()
                val edad = edadTexto.toIntOrNull()
                val nivel = nivelTexto.toIntOrNull()
                error = when {
                    nombreLimpio.isBlank() -> "Escribe el nombre."
                    nickname.isBlank() -> "Escribe tu apodo."
                    rol.isBlank() -> "Escribe tu rol en el equipo."
                    edad == null -> "Escribe una edad numérica entera."
                    edad !in 1..99 -> "La edad debe estar entre 1 y 99."
                    nivel == null -> "Escribe tu nivel."
                    else -> ""
                }
                // Si no hay error, se guarda y se vuelve (el formulario sigue abierto si lo hay)
                if (error.isEmpty() && edad != null && nivel != null) {
                    onGuardar(nombreLimpio, nickname.trim(), rol.trim(), edad, nivel)
                }
            }) { Text(if (jugador == null) "Guardar" else "Guardar cambios") }

            Button(onClick = onCancelar) { Text("Cancelar") }
        }
    }
}
