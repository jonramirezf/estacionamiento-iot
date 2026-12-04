package com.example.estacionamientoiot

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.estacionamientoiot.ui.theme.*

data class OpcionNavegacion(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

@Composable
fun BarraNavegacion(
    pantallaActual: String,
    onNavegar: (String) -> Unit
) {

    val opciones = listOf(
        OpcionNavegacion(
            "inicio",
            "Inicio",
            Icons.Default.Home
        ),

        OpcionNavegacion(
            "mapa",
            "Mapa",
            Icons.Default.Place
        ),

        OpcionNavegacion(
            "control",
            "Acceso",
            Icons.Default.Lock
        ),

        OpcionNavegacion(
            "mas",
            "Más",
            Icons.Default.Menu
        )
    )

    NavigationBar(
        containerColor = Blanco
    ) {

        opciones.forEach { opcion ->

            NavigationBarItem(
                selected = pantallaActual == opcion.ruta,

                onClick = {
                    onNavegar(opcion.ruta)
                },

                icon = {
                    Icon(
                        imageVector = opcion.icono,
                        contentDescription = opcion.titulo
                    )
                },

                label = {
                    Text(opcion.titulo)
                },

                alwaysShowLabel = true,

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AzulPrincipal,
                    selectedTextColor = AzulPrincipal,
                    indicatorColor = AzulClaro,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario
                )
            )
        }
    }
}