package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.estacionamientoiot.ui.theme.*

@Composable
fun PantallaInicio(
    plazas: List<Plaza>,
    onPlazas: () -> Unit,
    onControl: () -> Unit,
    onSalir: () -> Unit
) {

    val cubiertas = plazas.count {
        it.tipo.equals("Cubierta", ignoreCase = true)
    }

    val descubiertas = plazas.count {
        it.tipo.equals("Descubierta", ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {

        // Encabezado principal.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(24.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            AzulPrincipal,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "P",
                        color = Blanco,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        "ParkControl",
                        color = Blanco,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Panel de administración",
                        color = AzulClaro,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "Bienvenido, administrador",
                color = Blanco,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Gestiona tu estacionamiento desde un solo lugar.",
                color = AzulClaro,
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                "Resumen general",
                color = TextoPrincipal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Total de plazas registradas.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AzulPrincipal
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        "Total de plazas registradas",
                        color = Blanco,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        plazas.size.toString(),
                        color = Blanco,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                TarjetaResumen(
                    titulo = "Cubiertas",
                    cantidad = cubiertas,
                    modifier = Modifier.weight(1f)
                )

                TarjetaResumen(
                    titulo = "Descubiertas",
                    cantidad = descubiertas,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "Operaciones",
                color = TextoPrincipal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            OpcionInicio(
                titulo = "Gestión de plazas",
                descripcion = "Administra los espacios de estacionamiento",
                identificador = "01",
                onClick = onPlazas
            )

            Spacer(modifier = Modifier.height(12.dp))

            OpcionInicio(
                titulo = "Control de acceso",
                descripcion = "Controla la barrera y consulta la ocupación",
                identificador = "02",
                onClick = onControl
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedButton(
                onClick = onSalir,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Cerrar sesión")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "ParkControl · Sistema de gestión v1.0",
                color = TextoSecundario,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun TarjetaResumen(
    titulo: String,
    cantidad: Int,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                titulo,
                color = TextoSecundario,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                cantidad.toString(),
                color = AzulOscuro,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OpcionInicio(
    titulo: String,
    descripcion: String,
    identificador: String,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Borde, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        AzulClaro,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    identificador,
                    color = AzulPrincipal,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    titulo,
                    color = TextoPrincipal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    descripcion,
                    color = TextoSecundario,
                    fontSize = 12.sp
                )
            }

            Text(
                "›",
                color = AzulPrincipal,
                fontSize = 26.sp
            )
        }
    }
}