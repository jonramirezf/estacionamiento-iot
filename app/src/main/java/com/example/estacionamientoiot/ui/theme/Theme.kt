package com.example.estacionamientoiot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Tema visual de ParkControl.
private val ColoresParkControl = lightColorScheme(

    // Colores principales.
    primary = AzulPrincipal,
    onPrimary = Blanco,

    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulOscuro,

    secondary = AzulOscuro,
    onSecondary = Blanco,

    // Fondos y tarjetas.
    background = FondoClaro,
    onBackground = TextoPrincipal,

    surface = Blanco,
    onSurface = TextoPrincipal,

    surfaceVariant = FondoClaro,
    onSurfaceVariant = TextoSecundario,

    // Errores y bordes.
    error = RojoOcupado,
    onError = Blanco,

    outline = Borde
)

@Composable
fun EstacionamientoIoTTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColoresParkControl,
        typography = Typography,
        content = content
    )
}