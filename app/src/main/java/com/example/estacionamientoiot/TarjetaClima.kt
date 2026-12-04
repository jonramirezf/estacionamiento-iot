package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TarjetaClima() {

    val scope = rememberCoroutineScope()

    var probabilidad by remember {
        mutableStateOf<Int?>(null)
    }

    var cargando by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf(false)
    }

    // Consultar informacion meteorologica.
    suspend fun consultarClima() {

        cargando = true
        error = false

        try {

            probabilidad = ApiClima.consultarLluvia()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            probabilidad = null
            error = true

        } finally {

            cargando = false
        }
    }

    // Consulta inicial.
    LaunchedEffect(Unit) {

        consultarClima()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            // Encabezado y boton de actualizacion.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Pronóstico de hoy",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Text(
                        "Santiago de Chile",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }

                IconButton(
                    onClick = {

                        scope.launch {
                            consultarClima()
                        }
                    },
                    enabled = !cargando
                ) {

                    Text(
                        "↻",
                        fontSize = 28.sp,
                        color = if (cargando)
                            GrisDesconectado
                        else
                            AzulPrincipal
                    )
                }
            }

            when {

                // Consulta en progreso.
                cargando -> {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Consultando clima...",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }

                // Error de conexion.
                error -> {

                    Text(
                        "Información no disponible",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RojoOcupado
                    )

                    Text(
                        "Verifica tu conexión a internet.",
                        fontSize = 12.sp,
                        color = TextoSecundario
                    )
                }

                // Informacion meteorologica valida.
                probabilidad != null -> {

                    val porcentaje = probabilidad ?: 0

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            "$porcentaje%",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulPrincipal
                        )

                        Text(
                            "Probabilidad máxima\n" +
                                    "de precipitación",
                            fontSize = 12.sp,
                            color = TextoSecundario
                        )
                    }

                    if (porcentaje >= 50) {

                        Text(
                            "Precaución: se recomiendan plazas cubiertas.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AmbarAlerta
                        )

                    } else {

                        Text(
                            "Baja probabilidad de precipitación",
                            fontSize = 12.sp,
                            color = VerdeDisponible
                        )
                    }
                }
            }

            Text(
                "Fuente: Open-Meteo",
                fontSize = 10.sp,
                color = TextoSecundario
            )
        }
    }
}