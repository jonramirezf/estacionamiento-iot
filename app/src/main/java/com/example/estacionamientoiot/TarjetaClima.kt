package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

    // Consultar la API meteorologica.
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

    // Consultar al ingresar a la pantalla.
    LaunchedEffect(Unit) {

        consultarClima()
    }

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
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Pronóstico de hoy",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Text(
                text = "Santiago de Chile",
                fontSize = 13.sp,
                color = TextoSecundario
            )

            when {

                // Consulta en progreso.
                cargando -> {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Consultando información meteorológica...",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )
                }

                // Error de conexion.
                error -> {

                    Text(
                        "Información no disponible",
                        color = RojoOcupado,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "No fue posible consultar el clima. " +
                                "Verifica tu conexión a internet.",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )
                }

                // Respuesta valida de la API.
                probabilidad != null -> {

                    val porcentaje = probabilidad ?: 0

                    Text(
                        text = "$porcentaje%",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulPrincipal
                    )

                    Text(
                        "Probabilidad máxima de precipitación",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )

                    HorizontalDivider(
                        color = Borde
                    )

                    if (porcentaje >= 50) {

                        Text(
                            "Precaución por posibles precipitaciones",
                            color = AmbarAlerta,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Se recomienda utilizar plazas cubiertas.",
                            color = TextoSecundario,
                            fontSize = 13.sp
                        )

                    } else {

                        Text(
                            "Baja probabilidad de precipitación " +
                                    "según el umbral de aviso.",
                            color = VerdeDisponible,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {

                    scope.launch {

                        consultarClima()
                    }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    if (cargando)
                        "Consultando..."
                    else
                        "Actualizar clima"
                )
            }

            Text(
                "Fuente: Open-Meteo",
                fontSize = 11.sp,
                color = TextoSecundario
            )
        }
    }
}