package com.example.estacionamientoiot

import android.content.Context
import kotlinx.coroutines.delay

class ControladorSistema(
    private val context: Context,
    private val conexion: Conexion,
    val estado: EstadoSistema
) {

    // Establecer conexion.
    fun conectar(): Boolean {

        val resultado = conexion.conectar()

        if (resultado) {
            estado.conectar()
            registrar("Conexión establecida")
        } else {
            estado.desconectar()
            registrar("No fue posible establecer conexión")
        }

        return resultado
    }

    // Cerrar conexion de forma segura.
    fun desconectar() {

        conexion.cerrar()
        estado.desconectar()

        registrar("Conexión cerrada")
    }

    // Recuperar conexion automaticamente.
    private suspend fun reconectar(): Boolean {

        conexion.cerrar()
        estado.reconectando()

        for (intento in 1..3) {

            registrar("Reintento $intento de 3")

            delay(1500)

            if (conexion.conectar()) {

                estado.conectar()
                registrar("Conexión recuperada")

                return true
            }
        }

        estado.desconectar()
        registrar("Conexión no disponible")

        return false
    }

    // Esperar una respuesta durante tres segundos.
    private suspend fun esperarRespuesta(): String? {

        repeat(30) {

            val respuesta = conexion.recibir()

            if (respuesta != null) {
                return respuesta
            }

            delay(100)
        }

        return null
    }

    // Validar mensajes recibidos.
    private fun validarRespuesta(
        respuesta: String
    ): List<String>? {

        val datos = Protocolo.leer(respuesta)

        if (datos == null) {

            registrar("Mensaje corrupto rechazado")

            return null
        }

        when (datos) {

            listOf("DAT", "OCC", "0"),
            listOf("DAT", "OCC", "1"),
            listOf("ACK", "BARRERA", "UP"),
            listOf("ACK", "BARRERA", "DOWN") -> {
                return datos
            }

            else -> {

                registrar("Respuesta no válida rechazada")

                return null
            }
        }
    }

    // Enviar una orden al estacionamiento.
    suspend fun enviarOrden(
        vararg campos: String
    ): List<String>? {

        if (!estado.conectado || estado.procesando) {
            return null
        }

        estado.procesando = true

        try {

            val orden = Protocolo.armar(*campos)

            conexion.enviar(orden)

            registrar("Orden enviada: $orden")

            val respuesta = esperarRespuesta()

            if (respuesta == null) {

                registrar("Timeout de comunicación")

                reconectar()

                return null
            }

            val datos = validarRespuesta(respuesta)
                ?: return null

            val respuestaEsperada = when (campos.toList()) {

                listOf("GET", "OCC") ->
                    datos == listOf("DAT", "OCC", "0") ||
                            datos == listOf("DAT", "OCC", "1")

                listOf("CMD", "BARRERA", "UP") ->
                    datos == listOf("ACK", "BARRERA", "UP")

                listOf("CMD", "BARRERA", "DOWN") ->
                    datos == listOf("ACK", "BARRERA", "DOWN")

                else -> false
            }

            if (!respuestaEsperada) {

                registrar("Respuesta inesperada rechazada")

                return null
            }

            when (datos) {

                listOf("ACK", "BARRERA", "UP") ->
                    estado.barreraAbierta = true

                listOf("ACK", "BARRERA", "DOWN") ->
                    estado.barreraAbierta = false
            }

            registrar("Respuesta recibida: $respuesta")

            return datos

        } finally {

            estado.procesando = false
        }
    }

    // Prueba de perdida de conexion.
    suspend fun simularFalla() {

        if (!estado.conectado || estado.procesando) {
            return
        }

        estado.procesando = true

        try {

            conexion.simularFalla()

            estado.reconectando()

            registrar("Pérdida de conexión simulada")

            val respuesta = esperarRespuesta()

            if (respuesta == null) {

                registrar("Timeout de comunicación")
            }

            reconectar()

        } finally {

            estado.procesando = false
        }
    }

    // Prueba de mensaje corrupto.
    fun simularMensajeCorrupto() {

        if (!estado.conectado || estado.procesando) {
            return
        }

        conexion.simularMensajeCorrupto()

        conexion.recibir()?.let { respuesta ->
            validarRespuesta(respuesta)
        }
    }

    // Prueba de ocupacion fuera del rango permitido.
    fun simularOcupacionInvalida() {

        if (!estado.conectado || estado.procesando) {
            return
        }

        conexion.simularOcupacionInvalida()

        conexion.recibir()?.let { respuesta ->
            validarRespuesta(respuesta)
        }
    }

    // Registro de actividad.
    private fun registrar(evento: String) {

        estado.ultimaActividad = evento

        Bitacora.registrar(context, evento)
    }
}