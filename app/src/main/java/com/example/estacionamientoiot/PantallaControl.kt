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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PantallaControl(
    conexion: Conexion,
    onVolver: () -> Unit,
    controladorCompartido: ControladorSistema? = null
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val controlador = remember(conexion, controladorCompartido) {

        controladorCompartido ?: ControladorSistema(
            context,
            conexion,
            EstadoSistema()
        )
    }

    val estado = controlador.estado

    var mostrarDiagnostico by remember {
        mutableStateOf(false)
    }

    val disponible = estado.conectado && !estado.procesando

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .statusBarsPadding()
    ) {

        // Encabezado principal.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(20.dp)
        ) {

            Text(
                "Control de acceso",
                color = Blanco,
                fontSize = 23.sp,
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Estado de la conexion.
            TarjetaControl("Estado del sistema") {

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

                if (!estado.conectado) {

                    Text(
                        "Control de acceso no disponible. " +
                                "Barrera cerrada por seguridad.",
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = {

                        if (estado.conectado) {

                            controlador.desconectar()

                        } else {

                            controlador.conectar()
                        }
                    },

                    enabled = !estado.procesando,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text(
                        if (estado.conectado)
                            "Desconectar sistema"
                        else
                            "Conectar sistema"
                    )
                }
            }

            // Control de la barrera.
            TarjetaControl("Barrera de entrada") {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            FondoClaro,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(24.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            if (estado.barreraAbierta)
                                "╱"
                            else
                                "━━━━",

                            fontSize = 46.sp,

                            color = if (estado.barreraAbierta)
                                VerdeDisponible
                            else
                                RojoOcupado
                        )

                        Text(
                            if (estado.barreraAbierta)
                                "ABIERTA"
                            else
                                "CERRADA",

                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal
                        )

                        Text(
                            if (estado.barreraAbierta)
                                "Acceso permitido"
                            else
                                "Acceso restringido",

                            color = TextoSecundario,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        onClick = {

                            scope.launch {

                                controlador.enviarOrden(
                                    "CMD",
                                    "BARRERA",
                                    "UP"
                                )
                            }
                        },

                        enabled = disponible &&
                                !estado.barreraAbierta,

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Text("Abrir barrera")
                    }

                    OutlinedButton(
                        onClick = {

                            scope.launch {

                                controlador.enviarOrden(
                                    "CMD",
                                    "BARRERA",
                                    "DOWN"
                                )
                            }
                        },

                        enabled = disponible &&
                                estado.barreraAbierta,

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Text("Cerrar barrera")
                    }
                }
            }

            // Herramientas de diagnostico.
            TarjetaControl("Diagnóstico técnico") {

                Text(
                    "Herramientas de verificación del sistema.",
                    color = TextoSecundario,
                    fontSize = 13.sp
                )

                OutlinedButton(
                    onClick = {

                        mostrarDiagnostico =
                            !mostrarDiagnostico
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (mostrarDiagnostico)
                            "Ocultar diagnóstico"
                        else
                            "Ver diagnóstico"
                    )
                }

                if (mostrarDiagnostico) {

                    HorizontalDivider(color = Borde)

                    // Gestion de permisos Bluetooth.
                    PermisosBluetooth()

                    HorizontalDivider(color = Borde)

                    Text(
                        "Pruebas de comunicación",
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal,
                        fontSize = 16.sp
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

                    HorizontalDivider(color = Borde)

                    Text(
                        "Último evento",
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Text(
                        estado.ultimaActividad,
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )
                }
            }

            // Actividad durante las operaciones.
            if (estado.procesando) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    estado.ultimaActividad,
                    color = TextoSecundario,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// Tarjeta reutilizable.
@Composable
fun TarjetaControl(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {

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
            modifier = Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                titulo,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            contenido()
        }
    }
}

// Indicador de estado.
@Composable
fun IndicadorEstado(
    texto: String,
    color: Color
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(12.dp)
                .background(
                    color,
                    RoundedCornerShape(50)
                )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            texto,
            color = color,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}