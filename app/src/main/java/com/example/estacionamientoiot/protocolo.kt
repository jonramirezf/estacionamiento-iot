package com.example.estacionamientoiot

// Formato de mensaje: $TIPO,campo1,campo2*CC
object Protocolo {

    // Calcula el checksum mediante XOR.
    fun checksum(cuerpo: String): String {
        var x = 0

        for (c in cuerpo) {
            x = x xor c.code
        }

        return "%02X".format(x)
    }

    // Construye un mensaje listo para enviar.
    fun armar(vararg campos: String): String {
        val cuerpo = campos.joinToString(",")

        return "\$" + cuerpo + "*" + checksum(cuerpo)
    }

    // Verifica y lee un mensaje recibido.
    fun leer(mensaje: String): List<String>? {
        val m = mensaje.trim()
        val fin = m.indexOf('*')

        if (!m.startsWith("\$") || fin < 0) {
            return null
        }

        val cuerpo = m.substring(1, fin)
        val chk = m.substring(fin + 1)

        if (chk.length != 2 || chk != checksum(cuerpo)) {
            return null
        }

        return cuerpo.split(",")
    }
}