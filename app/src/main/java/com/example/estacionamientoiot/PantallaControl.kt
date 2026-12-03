package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    // Cierra la conexion al abandonar la pantalla.
    DisposableEffect(conexion) {
        onDispose {
            conexion.cerrar()
        }
    }

    // Intenta recuperar la conexion hasta tres veces.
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
                mensaje = "Conexion recuperada"
                Bitacora.registrar(context, mensaje)
                return
            }
        }

        mensaje = "Sin conexion - Modo degradado"
        Bitacora.registrar(context, mensaje)
    }

    // Espera una respuesta durante un maximo de 3 segundos.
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

    // Valida e interpreta los mensajes recibidos.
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
                mensaje = "Respuesta no valida rechazada"
                Bitacora.registrar(context, mensaje)
                return
            }
        }

        mensaje = respuesta
        Bitacora.registrar(context, respuesta)
    }

    // Envia una orden y espera su respuesta.
    fun enviarOrden(vararg campos: String) {

        ocupado = true

        scope.launch {

            val orden = Protocolo.armar(*campos)

            conexion.enviar(orden)
            Bitacora.registrar(context, "Orden enviada: $orden")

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Control IoT",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            if (conectado) "Conectado" else "Sin conexion",
            color = if (conectado)
                Color(0xFF2E7D32)
            else
                Color(0xFFC62828)
        )

        if (!conectado) {
            Text("Modo degradado: control IoT no disponible")
        }

        Button(
            onClick = {
                conectado = conexion.conectar()

                if (conectado) {
                    mensaje = "Conexion establecida"
                    Bitacora.registrar(context, mensaje)
                } else {
                    ocupado = true

                    scope.launch {
                        reconectar()
                        ocupado = false
                    }
                }
            },
            enabled = !conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Conectar")
        }

        HorizontalDivider()

        Text("Estado de la plaza: $ocupacion")

        Button(
            onClick = {
                enviarOrden("GET", "OCC")
            },
            enabled = conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Consultar ocupacion")
        }

        HorizontalDivider()

        Text("Estado de la barrera: $barrera")

        Button(
            onClick = {
                enviarOrden("CMD", "BARRERA", "UP")
            },
            enabled = conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Subir barrera")
        }

        Button(
            onClick = {
                enviarOrden("CMD", "BARRERA", "DOWN")
            },
            enabled = conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Bajar barrera")
        }

        HorizontalDivider()

        Text("Ultimo mensaje: $mensaje")

        HorizontalDivider()

        Text(
            "Pruebas de seguridad",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedButton(
            onClick = {
                conexion.simularFalla()
                conectado = false
                barrera = "Cerrada"
                ocupacion = "Sin datos"

                Bitacora.registrar(context, "Falla de conexion simulada")

                enviarOrden("GET", "OCC")
            },
            enabled = conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simular falla de conexion")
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
            Text("Simular ocupacion invalida")
        }

        HorizontalDivider()

        OutlinedButton(
            onClick = {
                conexion.cerrar()
                conectado = false
                barrera = "Cerrada"
                ocupacion = "Sin datos"
                mensaje = "Conexion cerrada"

                Bitacora.registrar(context, mensaje)
            },
            enabled = conectado && !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Desconectar")
        }

        OutlinedButton(
            onClick = {
                conexion.cerrar()
                onVolver()
            },
            enabled = !ocupado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}