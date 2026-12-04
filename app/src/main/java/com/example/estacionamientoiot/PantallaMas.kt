package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaMas(
    onPlazas: () -> Unit,
    onSalir: () -> Unit,
    onBitacora: () -> Unit = {},
    onDiagnostico: () -> Unit = {}
) {

    var confirmarSalida by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .statusBarsPadding()
    ) {

        // Encabezado.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(20.dp)
        ) {

            Text(
                "Administración",
                color = Blanco,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "ParkControl",
                color = AzulClaro,
                fontSize = 13.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Perfil del administrador.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {

                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                AzulClaro,
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Administrador",
                            tint = AzulPrincipal,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {

                        Text(
                            "Administrador",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal
                        )

                        Text(
                            "Sesión activa",
                            color = VerdeDisponible,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Opciones de administracion.
            Text(
                "Gestión del sistema",
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                fontSize = 18.sp
            )

            // Administrar plazas.
            AccesoInicio(
                simbolo = "P",
                titulo = "Gestionar plazas",
                descripcion = "Registrar, editar y eliminar espacios.",
                onClick = onPlazas
            )

            // Historial de eventos.
            AccesoInicio(
                simbolo = "B",
                titulo = "Bitácora de eventos",
                descripcion = "Historial de operaciones y seguridad.",
                onClick = onBitacora
            )

            // Herramientas de diagnostico.
            AccesoInicio(
                simbolo = "D",
                titulo = "Diagnóstico técnico",
                descripcion = "Conectividad y pruebas del sistema.",
                onClick = onDiagnostico
            )

            // Informacion general.
            Text(
                "Información del sistema",
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal,
                fontSize = 18.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = AzulPrincipal
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            "Acerca de ParkControl",
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal
                        )
                    }

                    HorizontalDivider(color = Borde)

                    DatoSistema(
                        etiqueta = "Versión",
                        valor = "1.0"
                    )

                    DatoSistema(
                        etiqueta = "Entorno",
                        valor = "Demostración"
                    )

                    DatoSistema(
                        etiqueta = "Conexión",
                        valor = "Simulada"
                    )

                    DatoSistema(
                        etiqueta = "Almacenamiento",
                        valor = "Local"
                    )
                }
            }

            // Cerrar sesion.
            OutlinedButton(
                onClick = {
                    confirmarSalida = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    "Cerrar sesión",
                    color = RojoOcupado,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                "ParkControl · Estacionamiento inteligente",
                fontSize = 12.sp,
                color = TextoSecundario,
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )
        }
    }

    // Confirmacion de cierre de sesion.
    if (confirmarSalida) {

        AlertDialog(
            onDismissRequest = {
                confirmarSalida = false
            },

            title = {
                Text("Cerrar sesión")
            },

            text = {
                Text("¿Deseas salir de ParkControl?")
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                        onSalir()
                    }
                ) {

                    Text(
                        "Cerrar sesión",
                        color = RojoOcupado
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// Componente reutilizable de informacion.
@Composable
fun DatoSistema(
    etiqueta: String,
    valor: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            etiqueta,
            color = TextoSecundario,
            fontSize = 13.sp
        )

        Text(
            valor,
            color = TextoPrincipal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}