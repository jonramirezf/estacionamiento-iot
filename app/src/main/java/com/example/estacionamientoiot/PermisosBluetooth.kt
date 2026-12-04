package com.example.estacionamientoiot

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PermisosBluetooth() {

    val context = LocalContext.current

    // Permisos requeridos desde Android 12.
    val permisos = remember {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )

        } else {

            emptyArray<String>()
        }
    }

    // Comprobar si los permisos estan concedidos.
    fun verificarPermisos(): Boolean {

        return permisos.all { permiso ->

            ContextCompat.checkSelfPermission(
                context,
                permiso
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    var concedidos by remember {

        mutableStateOf(verificarPermisos())
    }

    var mensaje by remember {

        mutableStateOf(
            if (concedidos)
                "Permisos disponibles"
            else
                "Permisos no concedidos"
        )
    }

    // Gestionar la respuesta del usuario.
    val solicitarPermisos =
        rememberLauncherForActivityResult(

            contract = ActivityResultContracts
                .RequestMultiplePermissions()

        ) {

            concedidos = verificarPermisos()

            if (concedidos) {

                mensaje = "Permisos concedidos"

                Bitacora.registrar(
                    context,
                    "Permisos Bluetooth concedidos"
                )

            } else {

                mensaje = "Permisos denegados"

                Bitacora.registrar(
                    context,
                    "Permisos Bluetooth denegados"
                )
            }
        }

    // Interfaz de permisos.
    Column(
        verticalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        Text(
            "Permisos Bluetooth",
            fontSize = 16.sp,
            color = TextoPrincipal
        )

        IndicadorEstado(
            texto = mensaje,
            color = if (concedidos)
                VerdeDisponible
            else
                AmbarAlerta
        )

        Text(
            if (concedidos)
                "Permisos disponibles para una futura conexión física."
            else
                "El modo simulado puede funcionar sin estos permisos.",
            color = TextoSecundario,
            fontSize = 13.sp
        )

        OutlinedButton(
            onClick = {

                concedidos = verificarPermisos()

                if (!concedidos) {

                    solicitarPermisos.launch(permisos)

                } else {

                    mensaje = "Permisos concedidos"
                }
            },

            enabled = !concedidos,

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                if (concedidos)
                    "Permisos concedidos"
                else
                    "Solicitar permisos Bluetooth"
            )
        }

        if (!concedidos) {

            Text(
                "Si Android no vuelve a mostrar la solicitud, " +
                        "puedes habilitar los permisos desde Ajustes.",
                fontSize = 12.sp,
                color = TextoSecundario
            )
        }
    }
}