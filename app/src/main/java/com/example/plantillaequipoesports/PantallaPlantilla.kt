package com.example.plantillaequipoesports

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plantillaequipoesports.ui.theme.PlantillaEquipoESportsTheme

/**
 * Pantalla 1: la plantilla.
 * No guarda la lista: la recibe, y avisa con lambdas cuando el usuario quiere añadir o eliminar.
 */
@Composable
fun PantallaPlantilla(
    nombreEquipo: String,
    jugadores: List<Jugador>,
    onAgregar: () -> Unit,
    onEditar: (Jugador) -> Unit,
    onEliminar: (Jugador) -> Unit,
) {
    var jugadorAEliminar by remember { mutableStateOf<Jugador?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Red)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            text = nombreEquipo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, bottom = 8.dp),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = 3.sp
        )
        // Contador: se actualiza solo porque la lista es observable
        Text(
            text = "${jugadores.size} integrantes",
            modifier = Modifier.fillMaxWidth(),
            color = Color.Yellow,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onAgregar,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text("Añadir jugador")
        }

        if (jugadores.isEmpty()) {
            // Plantilla vacía: mensaje que invita a crear el primero
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Todavía no hay jugadores.\nPulsa «Añadir jugador» para crear el primero.",
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn {
                items(jugadores, key = { it.id }) { jugador ->
                    TarjetaJugador(
                        jugador,
                        onEditar = { onEditar(jugador) },
                        onEliminar = { jugadorAEliminar = jugador },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 1.5.dp,
                        color = Color.Yellow
                    )
                }
            }
        }
    }

    // Confirmación antes de eliminar (la tenías en la versión anterior)
    val pendiente = jugadorAEliminar
    if (pendiente != null) {
        AlertDialog(
            onDismissRequest = { jugadorAEliminar = null },
            title = { Text("Eliminar jugador") },
            text = { Text("¿Estás seguro de que quieres eliminar a ${pendiente.nickname}?") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar(pendiente)
                    jugadorAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { jugadorAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun TarjetaJugador(jugador: Jugador, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Image(
            painter = painterResource(id = jugador.imagen),
            contentDescription = "Foto de ${jugador.nickname}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(Color.Red),
        )
        Spacer(modifier = Modifier.width(20.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(jugador.nickname, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(jugador.nombre, color = Color.White, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                jugador.rol,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text("${jugador.edad} años", color = Color(0xFF8B949E), fontSize = 20.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                "Nivel: ${jugador.nivel}",
                color = Color(0xFF3FB950),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEditar) { Text("Editar") }
                Button(onClick = onEliminar) { Text("Eliminar") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TarjetaJugadorPreview() {
    PlantillaEquipoESportsTheme {
        Surface(color = Color(0xFF0D1117)) {
            TarjetaJugador(
                jugador = Jugador(1, "Alejandro Portillo", "AlexPro", "Atacante", 21, 87, R.drawable.jugador1),
                onEditar = { },
                onEliminar = { },
            )
        }
    }
}
