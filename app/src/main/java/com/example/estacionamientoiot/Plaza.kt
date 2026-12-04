package com.example.estacionamientoiot

data class Plaza(
    val id: Int,
    val codigo: String,
    val nivel: String,
    val tipo: String,
    val ocupacion: Int = -1
)