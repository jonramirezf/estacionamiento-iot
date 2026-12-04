package com.example.estacionamientoiot

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class EstadoConexion {
    DESCONECTADO,
    CONECTADO,
    RECONECTANDO
}

class EstadoSistema {

    var conexion by mutableStateOf(
        EstadoConexion.DESCONECTADO
    )

    var barreraAbierta by mutableStateOf(false)

    var procesando by mutableStateOf(false)

    var ultimaActividad by mutableStateOf(
        "Sistema sin conexión"
    )

    val conectado: Boolean
        get() = conexion == EstadoConexion.CONECTADO

    fun conectar() {

        conexion = EstadoConexion.CONECTADO

        ultimaActividad = "Conexión establecida"
    }

    fun desconectar() {

        conexion = EstadoConexion.DESCONECTADO

        barreraAbierta = false

        ultimaActividad = "Sistema sin conexión"
    }

    fun reconectando() {

        conexion = EstadoConexion.RECONECTANDO

        barreraAbierta = false

        ultimaActividad = "Restableciendo conexión"
    }
}