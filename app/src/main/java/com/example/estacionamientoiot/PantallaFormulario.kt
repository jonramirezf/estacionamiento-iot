package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PantallaFormulario(
    plaza: Plaza?,
    onGuardar: (String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    var codigo by remember { mutableStateOf(plaza?.codigo ?: "") }
    var nivel by remember { mutableStateOf(plaza?.nivel ?: "") }
    var tipo by remember { mutableStateOf(plaza?.tipo ?: "") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Text(
            text = if (plaza == null) "Nueva plaza" else "Editar plaza",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = codigo,
            onValueChange = { codigo = it },
            label = { Text("Código de plaza") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nivel,
            onValueChange = { nivel = it },
            label = { Text("Nivel") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = tipo,
            onValueChange = { tipo = it },
            label = { Text("Tipo (Cubierta o Descubierta)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828))
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onCancelar) {
                Text("Cancelar")
            }

            Button(onClick = {
                if (codigo.isBlank() || nivel.isBlank() || tipo.isBlank()) {
                    error = "Completa todos los campos"
                } else if (
                    !tipo.trim().equals("Cubierta", ignoreCase = true) &&
                    !tipo.trim().equals("Descubierta", ignoreCase = true)
                ) {
                    error = "El tipo debe ser Cubierta o Descubierta"
                } else {
                    onGuardar(codigo.trim(), nivel.trim(), tipo.trim())
                }
            }) {
                Text("Guardar")
            }
        }
    }
}