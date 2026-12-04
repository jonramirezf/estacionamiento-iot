package com.example.estacionamientoiot

import android.content.Context

object Almacen {

    private const val ARCHIVO = "estacionamiento_iot"
    private const val CLAVE = "plazas"

    // Guarda todas las plazas.
    fun guardar(context: Context, lista: List<Plaza>) {
        val prefs = context.getSharedPreferences(
            ARCHIVO,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(CLAVE, aTexto(lista))
            .apply()
    }

    // Recupera las plazas guardadas.
    fun cargar(context: Context): List<Plaza> {
        val prefs = context.getSharedPreferences(
            ARCHIVO,
            Context.MODE_PRIVATE
        )

        return deTexto(prefs.getString(CLAVE, "") ?: "")
    }

    // Convierte las plazas en texto.
    fun aTexto(lista: List<Plaza>): String =
        lista.joinToString("\n") { p ->
            "${p.id}|${limpiar(p.codigo)}|${limpiar(p.nivel)}|" +
                    "${limpiar(p.tipo)}|${p.ocupacion}"
        }

    // Convierte el texto en una lista de plazas.
    fun deTexto(texto: String): List<Plaza> {

        if (texto.isBlank()) return emptyList()

        return texto.lines().mapNotNull { linea ->

            val p = linea.split("|")

            if (p.size < 4) {
                return@mapNotNull null
            }

            val id = p[0].toIntOrNull()
                ?: return@mapNotNull null

            val ocupacion = p.getOrNull(4)
                ?.toIntOrNull() ?: -1

            Plaza(
                id = id,
                codigo = p[1],
                nivel = p[2],
                tipo = p[3],
                ocupacion = if (ocupacion in -1..1)
                    ocupacion
                else
                    -1
            )
        }
    }

    // Evita conflictos con los separadores.
    private fun limpiar(t: String): String =
        t.replace("|", "-").replace("\n", " ")
}