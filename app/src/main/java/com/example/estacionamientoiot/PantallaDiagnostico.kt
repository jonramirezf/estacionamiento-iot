package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PantallaDiagnostico(
    controlador: ControladorSistema,
    onVolver: () -> Unit
) {

    val scope = rememberCoroutineScope()

    val estado = controlador.estado

    val disponible =
        estado.conectado && !estado.procesando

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
                onClick = onVolver,
                enabled = !estado.procesando
            ) {

                Text(
                    "←",
                    color = Blanco,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    "Diagnóstico técnico",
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // Informacion de la pantalla.
            Text(
                "Herramientas de verificación",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Text(
                "Pruebas controladas del sistema en modo demostración.",
                fontSize = 13.sp,
                color = TextoSecundario
            )

            // Estado de la conexion.
            TarjetaControl("Estado de comunicación") {

                IndicadorEstado(
                    texto = when (estado.conexion) {

                        EstadoConexion.CONECTADO ->
                            "Sistema operativo"

                        EstadoConexion.DESCONECTADO ->
                            "Sin conexión"

                        EstadoConexion.RECONECTANDO ->
                            "Reconectando..."
                    },
                    color = when (estado.conexion) {

                        EstadoConexion.CONECTADO ->
                            VerdeDisponible

                        EstadoConexion.DESCONECTADO ->
                            RojoOcupado

                        EstadoConexion.RECONECTANDO ->
                            AmbarAlerta
                    }
                )

                Text(
                    if (estado.barreraAbierta)
                        "Barrera abierta"
                    else
                        "Barrera cerrada",
                    color = TextoSecundario,
                    fontSize = 14.sp
                )

                if (estado.procesando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Permisos del sistema Android.
            TarjetaControl("Conectividad") {

                PermisosBluetooth()
            }

            // Pruebas de disponibilidad.
            TarjetaControl("Disponibilidad del sistema") {

                Text(
                    "Verifica el tiempo de espera, los reintentos " +
                            "y el cierre seguro de la barrera.",
                    color = TextoSecundario,
                    fontSize = 13.sp
                )

                OutlinedButton(
                    onClick = {

                        scope.launch {

                            controlador.simularFalla()
                        }
                    },
                    enabled = disponible,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Simular pérdida de conexión")
                }
            }

            // Pruebas del protocolo.
            TarjetaControl("Integridad de mensajes") {

                Text(
                    "Comprueba el rechazo de mensajes corruptos " +
                            "y valores fuera del rango permitido.",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )

                OutlinedButton(
                    onClick = {

                        controlador.simularMensajeCorrupto()
                    },
                    enabled = disponible,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Simular mensaje corrupto")
                }

                OutlinedButton(
                    onClick = {

                        controlador.simularOcupacionInvalida()
                    },
                    enabled = disponible,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Simular ocupación inválida")
                }
            }

            // Resultado de las pruebas.
            TarjetaControl("Último evento") {

                Text(
                    estado.ultimaActividad,
                    color = TextoPrincipal,
                    fontSize = 14.sp
                )

                Text(
                    "El historial de operaciones se conserva " +
                            "en la bitácora del sistema.",
                    color = TextoSecundario,
                    fontSize = 12.sp
                )
            }
        }
    }
}