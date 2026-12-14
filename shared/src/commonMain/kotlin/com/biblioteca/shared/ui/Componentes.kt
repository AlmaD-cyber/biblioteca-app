package com.biblioteca.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro

// ---------- Portada generada (en la etapa 2 se reemplaza por la imagen subida) ----------

private class EstiloPortada(val fondo: Color, val figura: Color, val texto: Color)

private val ESTILOS = listOf(
    EstiloPortada(Color(0xFFB65528), Color(0xFFF8C86A), Color.White),
    EstiloPortada(Color(0xFF5C122D), Color(0xFFE04A6A), Color.White),
    EstiloPortada(Color(0xFF183B6B), Color(0xFF86B6F2), Color.White),
    EstiloPortada(Color(0xFFE2B548), Color(0xFF2F7378), Color(0xFF2B2108)),
    EstiloPortada(Color(0xFF6B4FB5), Color(0xFFFFB3D1), Color.White),
    EstiloPortada(Color(0xFF0E7490), Color(0xFFDCC57D), Color.White),
    EstiloPortada(Color(0xFF1F5C52), Color(0xFF8FE3C4), Color.White),
    EstiloPortada(Color(0xFFE8C8D0), Color(0xFFA85A7C), Color(0xFF3A1428))
)

/** Portada con proporción 2:3. El color y la figura dependen del título. */
@Composable
fun PortadaLibro(
    libro: Libro,
    modifier: Modifier = Modifier,
    tamanoTitulo: TextUnit = 16.sp,
    tamanoAutor: TextUnit = 11.sp
) {
    val h = libro.titulo.hashCode() and 0x7fffffff
    val estilo = ESTILOS[h % ESTILOS.size]
    val forma = (h / ESTILOS.size) % 3

    Box(
        modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(12.dp))
            .background(estilo.fondo)
    ) {
        when (forma) {
            0 -> Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 34.dp)
                    .fillMaxWidth(0.5f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(estilo.figura)
            )
            1 -> Box(
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.42f)
                    .aspectRatio(1f)
                    .rotate(45f)
                    .background(estilo.figura)
            )
            else -> Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 30.dp)
                    .fillMaxWidth(0.45f)
                    .fillMaxHeight(0.32f)
                    .clip(CircleShape)
                    .background(estilo.figura)
            )
        }
        Text(
            libro.titulo,
            color = estilo.texto,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = tamanoTitulo,
            lineHeight = tamanoTitulo * 1.1f,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
        )
        Text(
            libro.autor,
            color = estilo.texto,
            fontSize = tamanoAutor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
        )
    }
}

// ---------- Botones y controles ----------

@Composable
fun BotonAmbar(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Ambar,
            contentColor = TextoSobreAmbar,
            disabledContainerColor = Chip,
            disabledContentColor = TextoSuave
        ),
        modifier = modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Chip, contentColor = Texto),
        modifier = modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
fun BotonAtras(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp).clip(CircleShape).background(Tarjeta)
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Texto)
    }
}

@Composable
fun ChipGenero(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (seleccionado) Ambar else Chip)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(
            texto,
            color = if (seleccionado) TextoSobreAmbar else Texto,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TituloPantalla(texto: String) {
    Text(
        texto,
        color = Texto,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
    )
}

@Composable
fun coloresCampo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Texto,
    unfocusedTextColor = Texto,
    focusedBorderColor = Ambar,
    unfocusedBorderColor = Chip,
    focusedLabelColor = Ambar,
    unfocusedLabelColor = TextoSuave,
    cursorColor = Ambar
)

/** Muestra carga, error con "Reintentar", mensaje de vacío o el contenido. */
@Composable
fun EstadoCarga(
    cargando: Boolean,
    error: String?,
    vacio: Boolean,
    mensajeVacio: String,
    onReintentar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        when {
            cargando && vacio -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Ambar
            )
            error != null -> Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(error, color = Texto)
                BotonAmbar("Reintentar", onReintentar)
            }
            vacio -> Text(
                mensajeVacio,
                color = TextoSuave,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
            )
            else -> contenido()
        }
    }
}
