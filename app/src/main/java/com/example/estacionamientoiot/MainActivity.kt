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
import kotlinx.coroutines.launch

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
    val scope = rememberCoroutineScope()

    val conexion: Conexion = remember {
        SimuladorConexion()
    }

    val estado = remember {
        EstadoSistema()
    }

    val controlador = remember {
        ControladorSistema(
            context,
            conexion,
            estado
        )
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

    val pantallasPrincipales = listOf(
        "inicio",
        "mapa",
        "control",
        "mas"
    )

    // Actualizar y guardar las plazas.
    fun actualizarPlazas(nuevas: List<Plaza>) {

        plazas.clear()
        plazas.addAll(nuevas)

        Almacen.guardar(context, plazas)
    }

    // Actualizar el estado al conectar o desconectar.
    LaunchedEffect(estado.conexion) {

        if (estado.conectado) {

            actualizarPlazas(
                SimuladorOcupacion.inicializar(
                    plazas.toList()
                )
            )

        } else {

            actualizarPlazas(
                SimuladorOcupacion.desconectar(
                    plazas.toList()
                )
            )
        }
    }

    // Consultar la ocupacion de una plaza.
    fun consultarPlaza(plaza: Plaza) {

        if (!estado.conectado || estado.procesando) {
            return
        }

        scope.launch {

            val respuesta = controlador.enviarOrden(
                "GET",
                "OCC"
            )

            val ocupacion = when (respuesta) {

                listOf("DAT", "OCC", "0") -> 0

                listOf("DAT", "OCC", "1") -> 1

                else -> return@launch
            }

            val indice = plazas.indexOfFirst {
                it.id == plaza.id
            }

            if (indice >= 0 && estado.conectado) {

                plazas[indice] = plazas[indice].copy(
                    ocupacion = ocupacion
                )

                Almacen.guardar(context, plazas)

                val descripcion = if (ocupacion == 0)
                    "Disponible"
                else
                    "Ocupada"

                Bitacora.registrar(
                    context,
                    "Plaza ${plaza.codigo}: $descripcion"
                )
            }
        }
    }

    // Cerrar la conexion al destruir la interfaz.
    DisposableEffect(controlador) {

        onDispose {
            controlador.desconectar()
        }
    }

    // Cerrar la sesion del administrador.
    fun cerrarSesion() {

        controlador.desconectar()

        Bitacora.registrar(
            context,
            "Sesión cerrada"
        )

        pantalla = "login"
    }

    // Navegacion hacia atras.
    BackHandler(
        enabled = pantalla != "login" &&
                pantalla != "inicio"
    ) {

        if (!estado.procesando) {

            pantalla = when (pantalla) {

                "form" -> "lista"

                "lista" -> "mas"

                "bitacora" -> "mas"

                "diagnostico" -> "mas"

                else -> "inicio"
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when (pantalla) {

                // Login.
                "login" -> PantallaLogin(

                    onLoginOk = {

                        controlador.conectar()

                        pantalla = "inicio"
                    }
                )

                // Panel principal.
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

                // Mapa de estacionamientos.
                "mapa" -> PantallaMapa(

                    plazas = plazas,

                    conectado = estado.conectado,

                    procesando = estado.procesando,

                    onConsultar = { plaza ->
                        consultarPlaza(plaza)
                    }
                )

                // Control de acceso.
                "control" -> PantallaControl(

                    conexion = conexion,

                    controladorCompartido = controlador,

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
                    },

                    onBitacora = {
                        pantalla = "bitacora"
                    },

                    onDiagnostico = {
                        pantalla = "diagnostico"
                    }
                )

                // Historial de eventos.
                "bitacora" -> PantallaBitacora(

                    onVolver = {
                        pantalla = "mas"
                    }
                )

                // Herramientas de diagnostico.
                "diagnostico" -> PantallaDiagnostico(

                    controlador = controlador,

                    onVolver = {

                        if (!estado.procesando) {
                            pantalla = "mas"
                        }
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

                    onEliminar = { plaza ->

                        plazas.removeAll {
                            it.id == plaza.id
                        }

                        Almacen.guardar(
                            context,
                            plazas
                        )

                        Bitacora.registrar(
                            context,
                            "Plaza eliminada: ${plaza.codigo}"
                        )
                    },

                    onSalir = {
                        pantalla = "mas"
                    },

                    onControl = {
                        pantalla = "control"
                    }
                )

                // Registro y edicion de plazas.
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
                                    plazas[indice].copy(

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

        // Navegacion inferior.
        if (pantalla in pantallasPrincipales) {

            BarraNavegacion(

                pantallaActual = pantalla,

                onNavegar = { destino ->

                    if (!estado.procesando) {

                        pantalla = destino
                    }
                }
            )
        }
    }
}