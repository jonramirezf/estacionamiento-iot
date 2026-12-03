package com.example.estacionamientoiot

// Contrato de comunicacion.
interface Conexion {
    fun conectar(): Boolean
    fun enviar(mensaje: String)
    fun recibir(): String?
    fun cerrar()
    fun simularFalla()
    fun simularMensajeCorrupto()
    fun simularOcupacionInvalida()
}

// Simula el funcionamiento del microcontrolador.
class SimuladorConexion : Conexion {

    private var conectado = false
    private var barreraAbierta = false
    private var intentosFallidos = 0

    private val cola = ArrayDeque<String>()

    override fun conectar(): Boolean {

        // Simula intentos de conexion fallidos.
        if (intentosFallidos > 0) {
            intentosFallidos--
            return false
        }

        conectado = true
        return true
    }

    override fun enviar(mensaje: String) {

        if (!conectado) return

        val campos = Protocolo.leer(mensaje)

        if (campos == null) {
            cola.add(Protocolo.armar("ERR", "CHK"))
            return
        }

        when {
            campos == listOf("CMD", "BARRERA", "UP") -> {
                barreraAbierta = true
                cola.add(
                    Protocolo.armar("ACK", "BARRERA", "UP")
                )
            }

            campos == listOf("CMD", "BARRERA", "DOWN") -> {
                barreraAbierta = false
                cola.add(
                    Protocolo.armar("ACK", "BARRERA", "DOWN")
                )
            }

            campos == listOf("GET", "OCC") -> {
                val ocupacion = (0..1).random()

                cola.add(
                    Protocolo.armar("DAT", "OCC", ocupacion.toString())
                )
            }

            else -> {
                cola.add(Protocolo.armar("ERR", "CMD"))
            }
        }
    }

    override fun recibir(): String? {
        return cola.removeFirstOrNull()
    }

    override fun cerrar() {
        conectado = false
        barreraAbierta = false
        cola.clear()
    }

    // Simula una perdida de comunicacion.
    override fun simularFalla() {
        cerrar()
        intentosFallidos = 2
    }

    // Genera un mensaje con checksum incorrecto.
    override fun simularMensajeCorrupto() {
        if (conectado) {
            cola.add("\$DAT,OCC,1*00")
        }
    }

    // Genera una ocupacion fuera del rango permitido.
    override fun simularOcupacionInvalida() {
        if (conectado) {
            cola.add(Protocolo.armar("DAT", "OCC", "5"))
        }
    }
}