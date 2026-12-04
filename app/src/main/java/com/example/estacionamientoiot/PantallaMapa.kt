package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaMapa(
    plazas: List<Plaza>,
    conectado: Boolean = false,
    procesando: Boolean = false,
    onConsultar: (Plaza) -> Unit = {}
) {

    val disponibles = plazas.count { it.ocupacion == 0 }
    val ocupadas = plazas.count { it.ocupacion == 1 }
    val sinDatos = plazas.count { it.ocupacion == -1 }

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    var plazaSeleccionadaId by remember {
        mutableStateOf<Int?>(null)
    }

    val plazaSeleccionada = plazas.firstOrNull {
        it.id == plazaSeleccionadaId
    }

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

            Text(
                "ParkControl",
                color = AzulClaro,
                fontSize = 13.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Resumen general.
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
                        .padding(14.dp),
                    horizontalArrangement =
                        Arrangement.SpaceEvenly
                ) {

                    ResumenMapa(
                        disponibles,
                        "Disponibles",
                        VerdeDisponible
                    )

                    ResumenMapa(
                        ocupadas,
                        "Ocupadas",
                        RojoOcupado
                    )

                    ResumenMapa(
                        sinDatos,
                        "Sin información",
                        TextoSecundario
                    )
                }
            }

            // Mapa visual.
            MapaEstacionamiento(plazas)

            // Consulta de una plaza.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "Consultar disponibilidad",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Text(
                        "Selecciona un espacio de estacionamiento.",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        OutlinedButton(
                            onClick = {
                                menuAbierto = true
                            },
                            enabled = plazas.isNotEmpty() &&
                                    !procesando,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Text(
                                plazaSeleccionada?.codigo
                                    ?: "Seleccionar plaza"
                            )

                            Spacer(
                                modifier = Modifier.weight(1f)
                            )

                            Text("▼")
                        }

                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = {
                                menuAbierto = false
                            }
                        ) {

                            plazas.sortedBy { it.codigo }
                                .forEach { plaza ->

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${plaza.codigo} · " +
                                                        "Nivel ${plaza.nivel}"
                                            )
                                        },
                                        onClick = {

                                            plazaSeleccionadaId =
                                                plaza.id

                                            menuAbierto = false
                                        }
                                    )
                                }
                        }
                    }

                    // Estado de la plaza seleccionada.
                    plazaSeleccionada?.let { plaza ->

                        IndicadorEstado(
                            texto = when (plaza.ocupacion) {
                                0 -> "Disponible"
                                1 -> "Ocupada"
                                else -> "Sin información"
                            },
                            color = when (plaza.ocupacion) {
                                0 -> VerdeDisponible
                                1 -> RojoOcupado
                                else -> GrisDesconectado
                            }
                        )
                    }

                    Button(
                        onClick = {

                            plazaSeleccionada?.let {
                                onConsultar(it)
                            }
                        },
                        enabled = conectado &&
                                !procesando &&
                                plazaSeleccionada != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Text(
                            if (procesando)
                                "Consultando..."
                            else
                                "Actualizar disponibilidad"
                        )
                    }

                    if (!conectado) {

                        Text(
                            "Sistema sin conexión",
                            color = RojoOcupado,
                            fontSize = 13.sp
                        )
                    }

                    if (procesando) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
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
            fontSize = 11.sp
        )
    }
}