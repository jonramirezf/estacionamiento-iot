package com.example.estacionamientoiot

object SimuladorOcupacion {

    // Ocupacion inicial de demostracion.
    fun inicializar(plazas: List<Plaza>): List<Plaza> {

        val ocupadasIniciales = setOf(
            "A-02",
            "A-04",
            "B-01",
            "B-04"
        )

        return plazas.map { plaza ->

            if (plaza.ocupacion == -1) {

                plaza.copy(
                    ocupacion = if (
                        plaza.codigo in ocupadasIniciales
                    ) {
                        1
                    } else {
                        0
                    }
                )

            } else {
                plaza
            }
        }
    }

    // Estado desconocido al perder la conexion.
    fun desconectar(plazas: List<Plaza>): List<Plaza> {

        return plazas.map { plaza ->

            plaza.copy(
                ocupacion = -1
            )
        }
    }
}