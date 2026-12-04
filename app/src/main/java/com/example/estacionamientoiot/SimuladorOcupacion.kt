package com.example.estacionamientoiot

import kotlin.random.Random

object SimuladorOcupacion {

    // Genera la primera lectura de ocupacion.
    fun inicializar(plazas: List<Plaza>): List<Plaza> {

        return plazas.map { plaza ->

            plaza.copy(
                ocupacion = if (plaza.ocupacion == -1) {
                    Random.nextInt(0, 2)
                } else {
                    plaza.ocupacion
                }
            )
        }
    }

    // Simula la llegada o salida de un vehiculo.
    fun actualizar(plazas: List<Plaza>): List<Plaza> {

        if (plazas.isEmpty()) {
            return plazas
        }

        val plazaSeleccionada = plazas.random()

        return plazas.map { plaza ->

            if (plaza.id == plazaSeleccionada.id) {

                plaza.copy(
                    ocupacion = when (plaza.ocupacion) {
                        0 -> 1
                        1 -> 0
                        else -> Random.nextInt(0, 2)
                    }
                )

            } else {
                plaza
            }
        }
    }
}