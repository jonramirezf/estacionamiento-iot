package com.example.estacionamientoiot

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClima {

    // Consulta meteorologica para Santiago de Chile.
    private const val URL_API =
        "https://api.open-meteo.com/v1/forecast" +
                "?latitude=-33.45" +
                "&longitude=-70.66" +
                "&daily=precipitation_probability_max" +
                "&timezone=America%2FSantiago" +
                "&forecast_days=1"

    // Obtener la probabilidad de lluvia.
    suspend fun consultarLluvia(): Int =
        withContext(Dispatchers.IO) {

            val conexion =
                URL(URL_API).openConnection() as HttpURLConnection

            try {

                conexion.requestMethod = "GET"

                // Tiempo maximo de espera.
                conexion.connectTimeout = 5000
                conexion.readTimeout = 5000

                if (conexion.responseCode != 200) {

                    throw Exception(
                        "Servicio meteorológico no disponible"
                    )
                }

                // Leer la respuesta de la API.
                val respuesta = conexion.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                // Procesar la respuesta JSON.
                val json = JSONObject(respuesta)

                val probabilidad = json
                    .getJSONObject("daily")
                    .getJSONArray("precipitation_probability_max")
                    .getInt(0)

                // Validar el porcentaje recibido.
                if (probabilidad !in 0..100) {

                    throw Exception(
                        "Información meteorológica inválida"
                    )
                }

                probabilidad

            } finally {

                conexion.disconnect()
            }
        }
}