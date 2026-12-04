package com.example.estacionamientoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    val total = plazas.size
    val disponibles = plazas.count { it.ocupacion == 0 }
    val ocupadas = plazas.count { it.ocupacion == 1 }
    val sinDatos = plazas.count { it.ocupacion == -1 }

    val sinInformacion = total > 0 && sinDatos == total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .statusBarsPadding()
    ) {

        // Encabezado principal.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulOscuro)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(46.dp)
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
                    "Estacionamiento inteligente",
                    color = AzulClaro,
                    fontSize = 12.sp
                )
            }
        }

        // Contenido principal.
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "Panel de control",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            // Estado de la informacion.
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            when {
                                total == 0 -> GrisDesconectado
                                sinInformacion -> GrisDesconectado
                                sinDatos > 0 -> AmbarAlerta
                                else -> VerdeDisponible
                            },
                            RoundedCornerShape(50)
                        )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    when {
                        total == 0 ->
                            "Sin plazas configuradas"

                        sinInformacion ->
                            "Información no disponible"

                        sinDatos > 0 ->
                            "Información parcial"

                        else ->
                            "Información disponible"
                    },
                    color = TextoSecundario,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "Modo demo",
                    color = TextoSecundario,
                    fontSize = 11.sp
                )
            }

            // Indicadores generales.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                IndicadorInicio(
                    titulo = "Capacidad",
                    cantidad = total,
                    color = AzulPrincipal,
                    modifier = Modifier.weight(1f)
                )

                IndicadorInicio(
                    titulo = "Disponibles",
                    cantidad = if (sinInformacion)
                        null
                    else
                        disponibles,
                    color = VerdeDisponible,
                    modifier = Modifier.weight(1f)
                )

                IndicadorInicio(
                    titulo = "Ocupadas",
                    cantidad = if (sinInformacion)
                        null
                    else
                        ocupadas,
                    color = RojoOcupado,
                    modifier = Modifier.weight(1f)
                )
            }

            // Resumen general de ocupacion.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            "Ocupación actual",
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal
                        )

                        Text(
                            if (total > 0 && sinDatos == 0)
                                "${ocupadas * 100 / total}%"
                            else
                                "—",
                            color = AzulPrincipal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    BarraOcupacion(
                        disponibles = disponibles,
                        ocupadas = ocupadas,
                        sinDatos = sinDatos
                    )

                    Text(
                        when {
                            total == 0 ->
                                "No hay espacios configurados"

                            sinInformacion ->
                                "Información no disponible"

                            sinDatos > 0 ->
                                "$sinDatos espacios sin lectura"

                            else ->
                                "$disponibles de $total espacios disponibles"
                        },
                        color = TextoSecundario,
                        fontSize = 12.sp
                    )
                }
            }

            // Informacion meteorologica.
            TarjetaClima()

            // Disponibilidad por niveles.
            Text(
                "Disponibilidad por nivel",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            plazas.groupBy { it.nivel }
                .toSortedMap(
                    compareBy<String> {
                        it.toIntOrNull() ?: Int.MAX_VALUE
                    }.thenBy { it }
                )
                .forEach { (nivel, espacios) ->

                    ResumenNivel(
                        nivel = nivel,
                        plazas = espacios
                    )
                }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// Indicador general.
@Composable
fun IndicadorInicio(
    titulo: String,
    cantidad: Int?,
    color: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 16.dp,
                    horizontal = 4.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                titulo,
                color = TextoSecundario,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                cantidad?.toString() ?: "—",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = if (cantidad == null)
                    GrisDesconectado
                else
                    color
            )
        }
    }
}

// Barra reutilizable de ocupacion.
@Composable
fun BarraOcupacion(
    disponibles: Int,
    ocupadas: Int,
    sinDatos: Int
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .background(Borde)
    ) {

        if (disponibles > 0) {

            Box(
                modifier = Modifier
                    .weight(disponibles.toFloat())
                    .fillMaxHeight()
                    .background(VerdeDisponible)
            )
        }

        if (ocupadas > 0) {

            Box(
                modifier = Modifier
                    .weight(ocupadas.toFloat())
                    .fillMaxHeight()
                    .background(RojoOcupado)
            )
        }

        if (sinDatos > 0) {

            Box(
                modifier = Modifier
                    .weight(sinDatos.toFloat())
                    .fillMaxHeight()
                    .background(GrisDesconectado)
            )
        }
    }
}

// Resumen por nivel.
@Composable
fun ResumenNivel(
    nivel: String,
    plazas: List<Plaza>
) {

    val disponibles = plazas.count { it.ocupacion == 0 }
    val ocupadas = plazas.count { it.ocupacion == 1 }
    val sinDatos = plazas.count { it.ocupacion == -1 }

    val sinInformacion = sinDatos == plazas.size

    val titulo = when (nivel) {

        "-1" -> "Subterráneo"

        "1" -> "Superficie"

        else -> "Estacionamiento"
    }

    val tipo = when {

        plazas.all { it.tipo == "Cubierta" } ->
            "Plazas cubiertas"

        plazas.all { it.tipo == "Descubierta" } ->
            "Plazas descubiertas"

        else ->
            "Plazas mixtas"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        titulo,
                        color = TextoPrincipal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        tipo,
                        color = TextoSecundario,
                        fontSize = 12.sp
                    )
                }

                Text(
                    "Nivel $nivel",
                    color = AzulPrincipal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            BarraOcupacion(
                disponibles = disponibles,
                ocupadas = ocupadas,
                sinDatos = sinDatos
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    if (sinInformacion)
                        "— disponibles"
                    else
                        "$disponibles disponibles",
                    color = if (sinInformacion)
                        GrisDesconectado
                    else
                        VerdeDisponible,
                    fontSize = 12.sp
                )

                Text(
                    if (sinInformacion)
                        "— ocupadas"
                    else
                        "$ocupadas ocupadas",
                    color = if (sinInformacion)
                        GrisDesconectado
                    else
                        RojoOcupado,
                    fontSize = 12.sp
                )
            }

            Text(
                if (sinDatos > 0)
                    "$sinDatos sin información · ${plazas.size} espacios"
                else
                    "${plazas.size} espacios en total",
                color = TextoSecundario,
                fontSize = 11.sp
            )
        }
    }
}

// Componente reutilizado por PantallaMas.
@Composable
fun AccesoInicio(
    simbolo: String,
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        AzulClaro,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    simbolo,
                    color = AzulPrincipal,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    titulo,
                    color = TextoPrincipal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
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
                fontSize = 25.sp
            )
        }
    }
}