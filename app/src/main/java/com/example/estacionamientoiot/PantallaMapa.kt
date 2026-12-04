package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaMapa(plazas: List<Plaza>) {

    val disponibles = plazas.count { it.ocupacion == 0 }
    val ocupadas = plazas.count { it.ocupacion == 1 }
    val sinDatos = plazas.count { it.ocupacion == -1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .statusBarsPadding()
    ) {

        // Encabezado.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(20.dp)
        ) {

            Text(
                "Mapa del estacionamiento",
                color = Blanco,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "ParkControl",
                color = AzulClaro,
                fontSize = 13.sp
            )
        }

        // Contenido principal.
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Resumen de disponibilidad.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement =
                        Arrangement.SpaceEvenly
                ) {

                    ResumenMapa(
                        cantidad = disponibles,
                        titulo = "Disponibles",
                        color = VerdeDisponible
                    )

                    ResumenMapa(
                        cantidad = ocupadas,
                        titulo = "Ocupadas",
                        color = RojoOcupado
                    )

                    ResumenMapa(
                        cantidad = sinDatos,
                        titulo = "Sin datos",
                        color = TextoSecundario
                    )
                }
            }

            Text(
                "Monitoreo simulado",
                color = TextoSecundario,
                fontSize = 12.sp
            )

            // Mapa de los estacionamientos.
            MapaEstacionamiento(plazas)
        }
    }
}

@Composable
fun ResumenMapa(
    cantidad: Int,
    titulo: String,
    color: Color
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            cantidad.toString(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            titulo,
            color = TextoSecundario,
            fontSize = 12.sp
        )
    }
}