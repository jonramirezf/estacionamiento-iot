package com.example.estacionamientoiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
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

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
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

    var pantalla by remember {
        mutableStateOf("login")
    }

    val plazas = remember {
        mutableStateListOf<Plaza>().apply {
            addAll(Almacen.cargar(context))
        }
    }

    var siguienteId by remember {
        mutableStateOf(
            (plazas.maxOfOrNull { it.id } ?: 0) + 1
        )
    }

    var editando by remember {
        mutableStateOf<Plaza?>(null)
    }

    // Pantallas con navegacion inferior.
    val pantallasPrincipales = listOf(
        "inicio",
        "mapa",
        "control",
        "mas"
    )

    // Cerrar sesion.
    fun cerrarSesion() {

        conexion.cerrar()

        Bitacora.registrar(
            context,
            "Sesion cerrada"
        )

        pantalla = "login"
    }

    // Control del boton atras de Android.
    BackHandler(
        enabled = pantalla != "login" &&
                pantalla != "inicio"
    ) {

        pantalla = when (pantalla) {
            "form" -> "lista"
            "lista" -> "mas"
            else -> "inicio"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // Contenido principal.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when (pantalla) {

                // Inicio de sesion.
                "login" -> PantallaLogin(
                    onLoginOk = {
                        pantalla = "inicio"
                    }
                )

                // Dashboard.
                "inicio" -> PantallaInicio(
                    plazas = plazas,

                    onPlazas = {
                        pantalla = "lista"
                    },

                    onControl = {
                        pantalla = "control"
                    },

                    onSalir = {
                        cerrarSesion()
                    }
                )

                // Mapa del estacionamiento.
                "mapa" -> PantallaMapa(
                    plazas = plazas
                )

                // Control de acceso.
                "control" -> PantallaControl(
                    conexion = conexion,

                    onVolver = {
                        pantalla = "inicio"
                    }
                )

                // Administracion.
                "mas" -> PantallaMas(

                    onPlazas = {
                        pantalla = "lista"
                    },

                    onSalir = {
                        cerrarSesion()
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

                        Almacen.guardar(
                            context,
                            plazas
                        )

                        Bitacora.registrar(
                            context,
                            "Plaza eliminada: ${it.codigo}"
                        )
                    },

                    onSalir = {
                        pantalla = "mas"
                    },

                    onControl = {
                        pantalla = "control"
                    }
                )

                // Registro y edicion.
                "form" -> PantallaFormulario(

                    plaza = editando,

                    onGuardar = { codigo, nivel, tipo ->

                        val actual = editando

                        if (actual == null) {

                            plazas.add(
                                Plaza(
                                    siguienteId,
                                    codigo,
                                    nivel,
                                    tipo
                                )
                            )

                            siguienteId++

                            Bitacora.registrar(
                                context,
                                "Plaza creada: $codigo"
                            )

                        } else {

                            val indice =
                                plazas.indexOfFirst {
                                    it.id == actual.id
                                }

                            if (indice >= 0) {

                                plazas[indice] =
                                    actual.copy(
                                        codigo = codigo,
                                        nivel = nivel,
                                        tipo = tipo
                                    )

                                Bitacora.registrar(
                                    context,
                                    "Plaza editada: $codigo"
                                )
                            }
                        }

                        Almacen.guardar(
                            context,
                            plazas
                        )

                        pantalla = "lista"
                    },

                    onCancelar = {
                        pantalla = "lista"
                    }
                )
            }
        }

        // Barra de navegacion inferior.
        if (pantalla in pantallasPrincipales) {

            BarraNavegacion(
                pantallaActual = pantalla,

                onNavegar = { destino ->
                    pantalla = destino
                }
            )
        }
    }
}