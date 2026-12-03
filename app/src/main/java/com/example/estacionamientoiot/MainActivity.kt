package com.example.estacionamientoiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.estacionamientoiot.ui.theme.EstacionamientoIoTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EstacionamientoIoTTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppEstacionamiento()
                }
            }
        }
    }
}

@Composable
fun AppEstacionamiento() {

    val context = LocalContext.current

    val conexion: Conexion = remember {
        SimuladorConexion()
    }

    var pantalla by remember { mutableStateOf("login") }

    val plazas = remember {
        mutableStateListOf<Plaza>().apply {
            addAll(Almacen.cargar(context))
        }
    }

    var siguienteId by remember {
        mutableStateOf((plazas.maxOfOrNull { it.id } ?: 0) + 1)
    }

    var editando by remember {
        mutableStateOf<Plaza?>(null)
    }

    when (pantalla) {

        // Inicio de sesion.
        "login" -> PantallaLogin(
            onLoginOk = {
                pantalla = "inicio"
            }
        )

        // Panel principal de ParkControl.
        "inicio" -> PantallaInicio(
            plazas = plazas,

            onPlazas = {
                pantalla = "lista"
            },

            onControl = {
                pantalla = "control"
            },

            onSalir = {
                conexion.cerrar()
                Bitacora.registrar(context, "Sesion cerrada")
                pantalla = "login"
            }
        )

        // Gestion de plazas.
        "lista" -> PantallaLista(
            plazas = plazas,

            onNuevo = {
                editando = null
                pantalla = "form"
            },

            onEditar = {
                editando = it
                pantalla = "form"
            },

            onEliminar = {
                plazas.remove(it)
                Almacen.guardar(context, plazas)

                Bitacora.registrar(
                    context,
                    "Plaza eliminada: ${it.codigo}"
                )
            },

            onSalir = {
                pantalla = "inicio"
            },

            onControl = {
                pantalla = "control"
            }
        )

        // Control de acceso.
        "control" -> PantallaControl(
            conexion = conexion,

            onVolver = {
                pantalla = "inicio"
            }
        )

        // Formulario de plazas.
        "form" -> PantallaFormulario(
            plaza = editando,

            onGuardar = { codigo, nivel, tipo ->

                val actual = editando

                if (actual == null) {

                    plazas.add(
                        Plaza(siguienteId, codigo, nivel, tipo)
                    )

                    siguienteId++

                    Bitacora.registrar(
                        context,
                        "Plaza creada: $codigo"
                    )

                } else {

                    val i = plazas.indexOfFirst {
                        it.id == actual.id
                    }

                    plazas[i] = actual.copy(
                        codigo = codigo,
                        nivel = nivel,
                        tipo = tipo
                    )

                    Bitacora.registrar(
                        context,
                        "Plaza editada: $codigo"
                    )
                }

                Almacen.guardar(context, plazas)

                pantalla = "lista"
            },

            onCancelar = {
                pantalla = "lista"
            }
        )
    }
}