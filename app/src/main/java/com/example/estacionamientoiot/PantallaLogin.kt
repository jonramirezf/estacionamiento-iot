package com.example.estacionamientoiot

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PantallaLogin(onLoginOk: () -> Unit) {

    val context = LocalContext.current

    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    // Hash de la contraseña de prueba.
    val hashClave = "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Estacionamiento IoT",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Inicia sesión para continuar")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828))

            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (usuario == "admin" && sha256(clave) == hashClave) {
                    error = ""
                    Bitacora.registrar(context, "Inicio de sesión correcto")
                    onLoginOk()
                } else {
                    error = "Usuario o contraseña incorrectos"
                    Bitacora.registrar(context, "Intento de ingreso rechazado")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }
    }
}