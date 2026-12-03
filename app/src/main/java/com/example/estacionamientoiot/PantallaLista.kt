package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaLista(
    plazas: List<Plaza>,
    onNuevo: () -> Unit,
    onEditar: (Plaza) -> Unit,
    onEliminar: (Plaza) -> Unit,
    onSalir: () -> Unit,
    onControl: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Mis plazas",
                    style = MaterialTheme.typography.headlineMedium
                )

                TextButton(onClick = onSalir) {
                    Text("Salir")
                }
            }

            // Boton para acceder al control IoT.
            Button(
                onClick = onControl,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Control IoT")
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (plazas.isEmpty()) {
                Text("No hay plazas. Presiona + para agregar una.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(plazas) { plaza ->
                        TarjetaPlaza(
                            plaza,
                            onEditar = { onEditar(plaza) },
                            onEliminar = { onEliminar(plaza) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPlaza(
    plaza: Plaza,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    plaza.codigo,
                    style = MaterialTheme.typography.titleMedium
                )

                Text("${plaza.nivel} · ${plaza.tipo}")
            }

            TextButton(onClick = onEditar) {
                Text("Editar")
            }

            TextButton(onClick = onEliminar) {
                Text("Eliminar")
            }
        }
    }
}