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

@Composable
fun PantallaControl(
    conexion: Conexion,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    var conectado by remember { mutableStateOf(false) }
    var ocupacion by remember { mutableStateOf("Sin datos") }
    var barrera by remember { mutableStateOf("Cerrada") }
    var mensaje by remember { mutableStateOf("") }

    // Envia una orden y procesa la respuesta.
    fun enviarOrden(vararg campos: String) {

        conexion.enviar(Protocolo.armar(*campos))

        val respuesta = conexion.recibir()

        if (respuesta == null) {
            mensaje = "Sin respuesta"
            return
        }

        val datos = Protocolo.leer(respuesta)

        if (datos == null) {
            mensaje = "Mensaje corrupto"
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
                mensaje = "Respuesta no valida"
                Bitacora.registrar(context, mensaje)
                return
            }
        }

        mensaje = respuesta
        Bitacora.registrar(context, respuesta)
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

        Button(
            onClick = {
                conectado = conexion.conectar()

                if (conectado) {
                    mensaje = "Conexion establecida"
                    Bitacora.registrar(context, mensaje)
                }
            },
            enabled = !conectado,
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
            enabled = conectado,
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
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Subir barrera")
        }

        Button(
            onClick = {
                enviarOrden("CMD", "BARRERA", "DOWN")
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Bajar barrera")
        }

        HorizontalDivider()

        Text("Ultimo mensaje: $mensaje")

        OutlinedButton(
            onClick = {
                conexion.cerrar()
                conectado = false
                barrera = "Cerrada"
                ocupacion = "Sin datos"
                mensaje = "Conexion cerrada"

                Bitacora.registrar(context, mensaje)
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Desconectar")
        }

        OutlinedButton(
            onClick = {
                conexion.cerrar()
                onVolver()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}