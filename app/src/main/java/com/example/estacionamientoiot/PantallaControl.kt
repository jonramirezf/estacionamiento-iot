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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PantallaControl(
    conexion: Conexion,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var conectado by remember { mutableStateOf(false) }
    var ocupado by remember { mutableStateOf(false) }
    var ocupacion by remember { mutableStateOf("Sin datos") }
    var barrera by remember { mutableStateOf("Cerrada") }
    var mensaje by remember { mutableStateOf("") }
    var mostrarDiagnostico by remember { mutableStateOf(false) }

    DisposableEffect(conexion) {
        onDispose {
            conexion.cerrar()
        }
    }

    // Recuperar la conexion.
    suspend fun reconectar() {

        conexion.cerrar()
        conectado = false
        barrera = "Cerrada"
        ocupacion = "Sin datos"

        for (intento in 1..3) {

            mensaje = "Reintento $intento de 3"
            Bitacora.registrar(context, mensaje)

            delay(1500)

            if (conexion.conectar()) {
                conectado = true
                mensaje = "Conexión recuperada"
                Bitacora.registrar(context, mensaje)
                return
            }
        }

        mensaje = "Sin conexión - Modo degradado"
        Bitacora.registrar(context, mensaje)
    }

    // Timeout de tres segundos.
    suspend fun esperarRespuesta(): String? {

        repeat(30) {
            val respuesta = conexion.recibir()

            if (respuesta != null) {
                return respuesta
            }

            delay(100)
        }

        return null
    }

    // Validar las respuestas recibidas.
    fun procesarRespuesta(respuesta: String) {

        val datos = Protocolo.leer(respuesta)

        if (datos == null) {
            mensaje = "Mensaje corrupto rechazado"
            Bitacora.registrar(context, mensaje)
            return
        }

        when (datos) {

            listOf("DAT", "OCC", "0") -> {
                ocupacion = "Libre"
            }

            listOf("DAT", "OCC", "1") -> {
                ocupacion = "Ocupada"
            }

            listOf("ACK", "BARRERA", "UP") -> {
                barrera = "Abierta"
            }

            listOf("ACK", "BARRERA", "DOWN") -> {
                barrera = "Cerrada"
            }

            else -> {
                mensaje = "Respuesta no válida rechazada"
                Bitacora.registrar(context, mensaje)
                return
            }
        }

        mensaje = respuesta
        Bitacora.registrar(context, respuesta)
    }

    // Enviar orden al simulador.
    fun enviarOrden(vararg campos: String) {

        ocupado = true

        scope.launch {

            val orden = Protocolo.armar(*campos)

            conexion.enviar(orden)

            Bitacora.registrar(
                context,
                "Orden enviada: $orden"
            )

            val respuesta = esperarRespuesta()

            if (respuesta == null) {

                conexion.cerrar()
                conectado = false
                barrera = "Cerrada"
                ocupacion = "Sin datos"

                mensaje = "Timeout: sin respuesta"
                Bitacora.registrar(context, mensaje)

                delay(1000)

                reconectar()

            } else {
                procesarRespuesta(respuesta)
            }

            ocupado = false
        }
    }

    // Interfaz visual.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .safeDrawingPadding()
    ) {

        // Encabezado fijo.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = {
                    conexion.cerrar()
                    onVolver()
                },
                enabled = !ocupado
            ) {
                Text(
                    "←",
                    color = Blanco,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    "Control de acceso",
                    color = Blanco,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "ParkControl",
                    color = AzulClaro,
                    fontSize = 13.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Tarjeta de conexion.
            TarjetaControl("Estado del sistema") {

                IndicadorEstado(
                    texto = if (conectado)
                        "Conectado"
                    else
                        "Desconectado",
                    color = if (conectado)
                        VerdeDisponible
                    else
                        RojoOcupado
                )

                if (!conectado) {

                    Text(
                        "Control remoto no disponible",
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )

                    if (ocupado) {
                        Text(
                            "Modo degradado · $mensaje",
                            color = AmbarAlerta,
                            fontSize = 13.sp
                        )
                    }
                }

                Button(
                    onClick = {

                        if (conectado) {

                            conexion.cerrar()
                            conectado = false
                            barrera = "Cerrada"
                            ocupacion = "Sin datos"

                            mensaje = "Conexión cerrada"
                            Bitacora.registrar(context, mensaje)

                        } else {

                            conectado = conexion.conectar()

                            if (conectado) {

                                mensaje = "Conexión establecida"

                                Bitacora.registrar(
                                    context,
                                    mensaje
                                )

                            } else {

                                ocupado = true

                                scope.launch {
                                    reconectar()
                                    ocupado = false
                                }
                            }
                        }
                    },
                    enabled = !ocupado,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (conectado)
                            "Desconectar"
                        else
                            "Conectar sistema"
                    )
                }
            }

            // Tarjeta de disponibilidad.
            TarjetaControl("Disponibilidad") {

                Text(
                    "Sensor de ocupación",
                    color = TextoSecundario,
                    fontSize = 13.sp
                )

                IndicadorEstado(
                    texto = ocupacion,
                    color = when (ocupacion) {
                        "Libre" -> VerdeDisponible
                        "Ocupada" -> RojoOcupado
                        else -> GrisDesconectado
                    }
                )

                Button(
                    onClick = {
                        enviarOrden("GET", "OCC")
                    },
                    enabled = conectado && !ocupado,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar disponibilidad")
                }
            }

            // Tarjeta de barrera.
            TarjetaControl("Barrera de acceso") {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            FondoClaro,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            if (barrera == "Abierta")
                                "╱"
                            else
                                "━━━━",
                            fontSize = 40.sp,
                            color = if (barrera == "Abierta")
                                VerdeDisponible
                            else
                                RojoOcupado
                        )

                        Text(
                            barrera.uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulOscuro
                        )
                    }
                }

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        onClick = {
                            enviarOrden(
                                "CMD", "BARRERA", "UP"
                            )
                        },
                        enabled = conectado && !ocupado,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Abrir")
                    }

                    OutlinedButton(
                        onClick = {
                            enviarOrden(
                                "CMD", "BARRERA", "DOWN"
                            )
                        },
                        enabled = conectado && !ocupado,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cerrar")
                    }
                }
            }

            // Diagnostico desplegable.
            TarjetaControl("Diagnóstico del sistema") {

                Text(
                    "Herramientas de verificación y seguridad.",
                    color = TextoSecundario,
                    fontSize = 13.sp
                )

                OutlinedButton(
                    onClick = {
                        mostrarDiagnostico =
                            !mostrarDiagnostico
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (mostrarDiagnostico)
                            "Ocultar diagnóstico ↑"
                        else
                            "Ver diagnóstico ↓"
                    )
                }

                if (mostrarDiagnostico) {

                    HorizontalDivider()

                    Text(
                        "Último mensaje",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        mensaje.ifEmpty {
                            "Sin mensajes registrados"
                        },
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )

                    OutlinedButton(
                        onClick = {

                            conexion.simularFalla()

                            conectado = false
                            barrera = "Cerrada"
                            ocupacion = "Sin datos"

                            Bitacora.registrar(
                                context,
                                "Falla de conexión simulada"
                            )

                            enviarOrden("GET", "OCC")
                        },
                        enabled = conectado && !ocupado,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simular pérdida de conexión")
                    }

                    OutlinedButton(
                        onClick = {

                            conexion.simularMensajeCorrupto()

                            conexion.recibir()?.let {
                                procesarRespuesta(it)
                            }
                        },
                        enabled = conectado && !ocupado,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simular mensaje corrupto")
                    }

                    OutlinedButton(
                        onClick = {

                            conexion.simularOcupacionInvalida()

                            conexion.recibir()?.let {
                                procesarRespuesta(it)
                            }
                        },
                        enabled = conectado && !ocupado,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simular ocupación inválida")
                    }
                }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                titulo,
                fontSize = 18.sp,
                color = TextoPrincipal,
                fontWeight = FontWeight.Bold
            )

            contenido()
        }
    }
}

// Indicador reutilizable.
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