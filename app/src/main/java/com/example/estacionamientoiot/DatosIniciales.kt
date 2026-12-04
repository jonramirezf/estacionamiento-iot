package com.example.estacionamientoiot

object DatosIniciales {

    fun crearPlazas(): List<Plaza> {

        return listOf(

            // Estacionamiento subterraneo.
            Plaza(1, "A-01", "-1", "Cubierta"),
            Plaza(2, "A-02", "-1", "Cubierta"),
            Plaza(3, "A-03", "-1", "Cubierta"),
            Plaza(4, "A-04", "-1", "Cubierta"),
            Plaza(5, "A-05", "-1", "Cubierta"),

            // Estacionamiento al aire libre.
            Plaza(6, "B-01", "1", "Descubierta"),
            Plaza(7, "B-02", "1", "Descubierta"),
            Plaza(8, "B-03", "1", "Descubierta"),
            Plaza(9, "B-04", "1", "Descubierta"),
            Plaza(10, "B-05", "1", "Descubierta")
        )
    }
}