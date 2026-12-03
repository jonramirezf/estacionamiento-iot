package com.example.estacionamientoiot

import android.content.Context

object Almacen {

    private const val ARCHIVO = "estacionamiento_iot"
    private const val CLAVE = "plazas"

    // Guarda todas las plazas en el telefono.
    fun guardar(context: Context, lista: List<Plaza>) {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        prefs.edit().putString(CLAVE, aTexto(lista)).apply()
    }

    // Recupera las plazas guardadas.
    fun cargar(context: Context): List<Plaza> {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        return deTexto(prefs.getString(CLAVE, "") ?: "")
    }

    // Convierte la lista de plazas en texto.
    fun aTexto(lista: List<Plaza>): String =
        lista.joinToString("\n") { p ->
            "${p.id}|${limpiar(p.codigo)}|${limpiar(p.nivel)}|${limpiar(p.tipo)}"
        }

    // Convierte el texto en una lista de plazas.
    fun deTexto(texto: String): List<Plaza> {
        if (texto.isBlank()) return emptyList()

        return texto.split("\n").map { linea ->
            val p = linea.split("|")
            Plaza(p[0].toInt(), p[1], p[2], p[3])
        }
    }

    // Evita conflictos con los separadores.
    private fun limpiar(t: String): String =
        t.replace("|", "-").replace("\n", " ")
}