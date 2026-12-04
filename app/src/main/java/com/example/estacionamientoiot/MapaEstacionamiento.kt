package com.example.estacionamientoiot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun MapaEstacionamiento(plazas: List<Plaza>) {

    val niveles = plazas.groupBy { it.nivel }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        niveles.toSortedMap(
            compareBy<String> {
                it.toIntOrNull() ?: Int.MAX_VALUE
            }.thenBy { it }
        ).forEach { (nivel, espacios) ->

            MapaNivel(
                nivel = nivel,
                plazas = espacios
            )
        }

        if (plazas.isEmpty()) {
            Text(
                "No hay espacios disponibles para visualizar.",
                color = TextoSecundario
            )
        }

        // Leyenda de colores.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            LeyendaMapa("Libre", VerdeDisponible)
            LeyendaMapa("Ocupado", RojoOcupado)
            LeyendaMapa("Sin datos", GrisDesconectado)
        }
    }
}

@Composable
fun MapaNivel(
    nivel: String,
    plazas: List<Plaza>
) {

    val libres = plazas.count { it.ocupacion == 0 }
    val ocupadas = plazas.count { it.ocupacion == 1 }
    val sinDatos = plazas.count { it.ocupacion == -1 }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = when (nivel) {
                    "-1" -> "Nivel -1 · Subterráneo"
                    "1" -> "Nivel 1 · Superficie"
                    else -> "Nivel $nivel"
                },
                color = TextoPrincipal,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = when {
                    plazas.all {
                        it.tipo.equals(
                            "Cubierta",
                            ignoreCase = true
                        )
                    } -> "Estacionamiento cubierto"

                    plazas.all {
                        it.tipo.equals(
                            "Descubierta",
                            ignoreCase = true
                        )
                    } -> "Estacionamiento al aire libre"

                    else -> "Estacionamiento mixto"
                },
                color = TextoSecundario,
                fontSize = 13.sp
            )

            // Distribucion visual de las plazas.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AzulOscuro,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                plazas.sortedBy { it.codigo }
                    .chunked(5)
                    .forEach { fila ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(5.dp)
                        ) {

                            fila.forEach { plaza ->

                                EspacioEstacionamiento(
                                    plaza = plaza,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            repeat(5 - fila.size) {
                                Spacer(
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                HorizontalDivider(
                    color = Color(0xFF64748B)
                )

                Text(
                    "← Zona de circulación →",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }

            Text(
                "$libres libres · $ocupadas ocupadas",
                color = TextoPrincipal,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            if (sinDatos > 0) {
                Text(
                    "$sinDatos espacios sin lectura",
                    color = TextoSecundario,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun EspacioEstacionamiento(
    plaza: Plaza,
    modifier: Modifier = Modifier
) {

    val colorEstado = when (plaza.ocupacion) {
        0 -> VerdeDisponible
        1 -> RojoOcupado
        else -> GrisDesconectado
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .background(
                    colorEstado.copy(alpha = 0.15f),
                    RoundedCornerShape(6.dp)
                )
                .border(
                    1.dp,
                    colorEstado,
                    RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            when (plaza.ocupacion) {

                1 -> VehiculoMapa()

                0 -> Text(
                    "P",
                    color = VerdeDisponible,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                else -> Text(
                    "—",
                    color = GrisDesconectado,
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            plaza.codigo,
            color = Blanco,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun VehiculoMapa() {

    Canvas(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(62.dp)
    ) {

        val ancho = size.width
        val alto = size.height

        // Ruedas.
        listOf(0.20f, 0.70f).forEach { posicion ->

            drawRoundRect(
                color = Color(0xFF020617),
                topLeft = Offset(
                    ancho * 0.03f,
                    alto * posicion
                ),
                size = Size(
                    ancho * 0.18f,
                    alto * 0.18f
                ),
                cornerRadius = CornerRadius(3.dp.toPx())
            )

            drawRoundRect(
                color = Color(0xFF020617),
                topLeft = Offset(
                    ancho * 0.79f,
                    alto * posicion
                ),
                size = Size(
                    ancho * 0.18f,
                    alto * 0.18f
                ),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
        }

        // Carroceria.
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(
                ancho * 0.13f,
                alto * 0.04f
            ),
            size = Size(
                ancho * 0.74f,
                alto * 0.92f
            ),
            cornerRadius = CornerRadius(8.dp.toPx())
        )

        // Parabrisas delantero.
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(
                ancho * 0.23f,
                alto * 0.19f
            ),
            size = Size(
                ancho * 0.54f,
                alto * 0.19f
            ),
            cornerRadius = CornerRadius(3.dp.toPx())
        )

        // Techo.
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(
                ancho * 0.23f,
                alto * 0.40f
            ),
            size = Size(
                ancho * 0.54f,
                alto * 0.27f
            ),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        // Ventana trasera.
        drawRoundRect(
            color = Color(0xFF475569),
            topLeft = Offset(
                ancho * 0.23f,
                alto * 0.70f
            ),
            size = Size(
                ancho * 0.54f,
                alto * 0.15f
            ),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
    }
}

@Composable
fun LeyendaMapa(
    texto: String,
    color: Color
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color,
                    RoundedCornerShape(50)
                )
        )

        Text(
            texto,
            color = TextoSecundario,
            fontSize = 12.sp
        )
    }
}