package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun PantallaLista(
    plazas: List<Plaza>,
    onNuevo: () -> Unit,
    onEditar: (Plaza) -> Unit,
    onEliminar: (Plaza) -> Unit,
    onSalir: () -> Unit,
    onControl: () -> Unit
) {

    var plazaEliminar by remember {
        mutableStateOf<Plaza?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .safeDrawingPadding()
    ) {

        // Encabezado.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onSalir) {
                Text(
                    "←",
                    color = Blanco,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    "Gestión de plazas",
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
                .padding(20.dp)
        ) {

            Text(
                "Espacios de estacionamiento",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "${plazas.size} plazas registradas",
                color = TextoSecundario,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (plazas.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Blanco
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            "P",
                            color = AzulPrincipal,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            "No hay plazas registradas",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            "Registra tu primer espacio.",
                            color = TextoSecundario
                        )
                    }
                }

            } else {

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    items(plazas, key = { it.id }) { plaza ->

                        TarjetaPlaza(
                            plaza = plaza,
                            onEditar = {
                                onEditar(plaza)
                            },
                            onEliminar = {
                                plazaEliminar = plaza
                            }
                        )
                    }
                }
            }
        }

        // Boton inferior.
        Button(
            onClick = onNuevo,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .height(54.dp)
        ) {
            Text(
                "+ Registrar plaza",
                fontSize = 16.sp
            )
        }
    }

    // Confirmacion antes de eliminar.
    plazaEliminar?.let { plaza ->

        AlertDialog(
            onDismissRequest = {
                plazaEliminar = null
            },

            title = {
                Text("Eliminar plaza")
            },

            text = {
                Text(
                    "¿Deseas eliminar la plaza ${plaza.codigo}? " +
                            "Esta acción no se puede deshacer."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        onEliminar(plaza)
                        plazaEliminar = null
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = RojoOcupado
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        plazaEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaPlaza(
    plaza: Plaza,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {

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
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            AzulClaro,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "P",
                        color = AzulPrincipal,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {

                    Text(
                        plaza.codigo,
                        color = TextoPrincipal,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${plaza.nivel} · ${plaza.tipo}",
                        color = TextoSecundario,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Borde)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedButton(
                    onClick = onEditar,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Editar")
                }

                TextButton(
                    onClick = onEliminar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Eliminar",
                        color = RojoOcupado
                    )
                }
            }
        }
    }
}