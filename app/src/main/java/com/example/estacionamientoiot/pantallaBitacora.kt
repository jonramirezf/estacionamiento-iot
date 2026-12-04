package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaBitacora(
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    // Cargar los eventos mas recientes primero.
    var eventos by remember {

        mutableStateOf(
            Bitacora.leer(context).reversed()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .statusBarsPadding()
    ) {

        // Encabezado principal.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onVolver
            ) {

                Text(
                    "←",
                    color = Blanco,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    "Bitácora de eventos",
                    color = Blanco,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "ParkControl",
                    color = AzulClaro,
                    fontSize = 12.sp
                )
            }
        }

        // Resumen de registros.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    "Historial del sistema",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )

                Text(
                    "${eventos.size} eventos registrados",
                    fontSize = 12.sp,
                    color = TextoSecundario
                )
            }

            IconButton(
                onClick = {

                    eventos = Bitacora
                        .leer(context)
                        .reversed()
                }
            ) {

                Text(
                    "↻",
                    color = AzulPrincipal,
                    fontSize = 28.sp
                )
            }
        }

        if (eventos.isEmpty()) {

            // Estado sin registros.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    "No hay eventos registrados",
                    color = TextoSecundario,
                    fontSize = 14.sp
                )
            }

        } else {

            // Listado de eventos.
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                items(eventos) { evento ->

                    TarjetaEvento(evento)
                }
            }
        }
    }
}

// Representacion individual de un evento.
@Composable
fun TarjetaEvento(evento: String) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        AzulPrincipal,
                        RoundedCornerShape(50)
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = evento,
                color = TextoPrincipal,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}