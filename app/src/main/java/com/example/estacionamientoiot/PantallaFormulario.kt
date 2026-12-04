package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaFormulario(
    plaza: Plaza?,
    onGuardar: (String, String, String) -> Unit,
    onCancelar: () -> Unit
) {

    var codigo by remember {
        mutableStateOf(plaza?.codigo ?: "")
    }

    var nivel by remember {
        mutableStateOf(plaza?.nivel ?: "")
    }

    var tipo by remember {
        mutableStateOf(plaza?.tipo ?: "")
    }

    var error by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .safeDrawingPadding()
            .imePadding()
    ) {

        // Encabezado.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onCancelar) {
                Text(
                    "←",
                    color = Blanco,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    if (plaza == null)
                        "Registrar plaza"
                    else
                        "Editar plaza",
                    color = Blanco,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "ParkControl",
                    color = AzulClaro,
                    fontSize = 13.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Text(
                "Información de la plaza",
                color = TextoPrincipal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Completa los datos del espacio de estacionamiento.",
                color = TextoSecundario,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        "Código de plaza",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = codigo,
                        onValueChange = {
                            codigo = it
                            error = ""
                        },
                        placeholder = {
                            Text("Ejemplo: A-01")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Nivel o ubicación",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nivel,
                        onValueChange = {
                            nivel = it
                            error = ""
                        },
                        placeholder = {
                            Text("Ejemplo: Piso 1")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Tipo de estacionamiento",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        FilterChip(
                            selected = tipo.equals(
                                "Cubierta",
                                ignoreCase = true
                            ),
                            onClick = {
                                tipo = "Cubierta"
                                error = ""
                            },
                            label = {
                                Text("Cubierta")
                            },
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = tipo.equals(
                                "Descubierta",
                                ignoreCase = true
                            ),
                            onClick = {
                                tipo = "Descubierta"
                                error = ""
                            },
                            label = {
                                Text("Descubierta")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        when {
                            tipo.equals(
                                "Cubierta",
                                ignoreCase = true
                            ) -> "Espacio protegido por un techo."

                            tipo.equals(
                                "Descubierta",
                                ignoreCase = true
                            ) -> "Espacio expuesto a condiciones meteorológicas."

                            else -> "Selecciona un tipo de plaza."
                        },
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )

                    if (error.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            error,
                            color = RojoOcupado,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {

                    if (
                        codigo.isBlank() ||
                        nivel.isBlank() ||
                        tipo.isBlank()
                    ) {

                        error = "Completa todos los campos."

                    } else {

                        val tipoNormalizado =
                            if (tipo.equals(
                                    "Cubierta",
                                    ignoreCase = true
                                )
                            ) {
                                "Cubierta"
                            } else {
                                "Descubierta"
                            }

                        onGuardar(
                            codigo.trim().uppercase(),
                            nivel.trim(),
                            tipoNormalizado
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    if (plaza == null)
                        "Registrar plaza"
                    else
                        "Guardar cambios",
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onCancelar,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Cancelar")
            }
        }
    }
}