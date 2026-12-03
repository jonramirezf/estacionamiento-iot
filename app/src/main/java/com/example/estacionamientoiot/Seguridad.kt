package com.example.estacionamientoiot

import android.content.Context
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Calcula el hash SHA-256 de un texto.
fun sha256(texto: String): String {
    val bytes = MessageDigest.getInstance("SHA-256")
        .digest(texto.toByteArray())

    return bytes.joinToString("") { "%02x".format(it) }
}

// Obtiene la fecha y hora actuales.
fun ahora(): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())

// Guarda y recupera los eventos de la aplicacion.
object Bitacora {
    private const val ARCHIVO = "bitacora_iot"
    private const val CLAVE = "eventos"

    fun registrar(context: Context, evento: String) {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val anterior = prefs.getString(CLAVE, "") ?: ""

        prefs.edit().putString(
            CLAVE, anterior + ahora() + " | " + evento + "\n"
        ).apply()
    }

    fun leer(context: Context): List<String> {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val texto = prefs.getString(CLAVE, "") ?: ""

        return texto.lines().filter { it.isNotBlank() }
    }
}