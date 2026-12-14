package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.GENEROS
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.plataforma.decodificarImagen
import com.biblioteca.shared.plataforma.prepararImagenParaSubir
import com.biblioteca.shared.plataforma.rememberSelectorArchivo
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.BotonAtras
import com.biblioteca.shared.ui.BotonSecundario
import com.biblioteca.shared.ui.ChipGenero
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.coloresCampo

private const val MAX_PDF_BYTES = 10 * 1024 * 1024

/** Crear (libro == null) o editar un libro, con portada y PDF. Solo lo usa el BIBLIOTECARIO. */
@Composable
fun PantallaFormulario(
    libro: Libro?,
    guardando: Boolean,
    errorGuardar: String?,
    onGuardar: (Libro, ByteArray?, ByteArray?) -> Unit,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf(libro?.titulo ?: "") }
    var autor by remember { mutableStateOf(libro?.autor ?: "") }
    var anio by remember { mutableStateOf(libro?.anio?.toString() ?: "") }
    var genero by remember { mutableStateOf(libro?.genero ?: GENEROS.first()) }
    var sinopsis by remember { mutableStateOf(libro?.sinopsis ?: "") }

    // Archivos nuevos elegidos (null = no cambiar)
    var portadaNueva by remember { mutableStateOf<ByteArray?>(null) }
    var pdfNuevo by remember { mutableStateOf<ByteArray?>(null) }
    var pdfNombre by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }

    val elegirPortada = rememberSelectorArchivo("image/*") { archivo ->
        if (archivo != null) {
            val listo = prepararImagenParaSubir(archivo.bytes)
            if (listo == null) {
                aviso = "No se pudo leer esa imagen"
            } else {
                portadaNueva = listo
                aviso = null
            }
        }
    }
    val elegirPdf = rememberSelectorArchivo("application/pdf") { archivo ->
        if (archivo != null) {
            if (archivo.bytes.size > MAX_PDF_BYTES) {
                aviso = "El PDF supera los 10 MB"
            } else {
                pdfNuevo = archivo.bytes
                pdfNombre = archivo.nombre
                aviso = null
            }
        }
    }

    val vistaPrevia = remember(portadaNueva) { portadaNueva?.let { decodificarImagen(it) } }
    val valido = titulo.isNotBlank() && autor.isNotBlank() && sinopsis.length <= 1000

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BotonAtras(onVolver)
            Spacer(Modifier.width(12.dp))
            Text(
                if (libro == null) "Nuevo libro" else "Editar libro",
                color = Texto,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        }

        // ----- Portada -----
        Text("Portada", color = Texto, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(110.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Tarjeta),
                contentAlignment = Alignment.Center
            ) {
                when {
                    vistaPrevia != null -> Image(
                        bitmap = vistaPrevia,
                        contentDescription = "Vista previa de la portada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    libro != null && libro.tienePortada -> PortadaLibro(libro, Modifier.fillMaxSize())
                    else -> Text("Sin portada", color = TextoSuave, fontSize = 13.sp)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BotonSecundario(
                    if (vistaPrevia != null || (libro?.tienePortada == true)) "Cambiar portada" else "Elegir portada",
                    elegirPortada
                )
                Text(
                    "Se recorta y ajusta sola al mismo tamaño que las demás.",
                    color = TextoSuave,
                    fontSize = 12.sp
                )
            }
        }

        // ----- PDF -----
        Text("Libro en PDF", color = Texto, fontWeight = FontWeight.SemiBold)
        BotonSecundario(
            if (pdfNuevo != null || (libro?.tienePdf == true)) "Cambiar PDF" else "Elegir PDF",
            elegirPdf
        )
        Text(
            when {
                pdfNuevo != null -> "Nuevo: $pdfNombre (${(pdfNuevo?.size ?: 0) / 1024} KB)"
                libro?.tienePdf == true -> "Este libro ya tiene un PDF guardado."
                else -> "Todavía no hay PDF. Máximo 10 MB."
            },
            color = TextoSuave,
            fontSize = 13.sp
        )

        // ----- Datos -----
        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it.take(150) },
            label = { Text("Título") },
            singleLine = true,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = autor,
            onValueChange = { autor = it.take(100) },
            label = { Text("Autor") },
            singleLine = true,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = anio,
            onValueChange = { anio = it.filter(Char::isDigit).take(4) },
            label = { Text("Año de publicación") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Género", color = Texto, fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GENEROS.forEach { g -> ChipGenero(g, g == genero) { genero = g } }
        }

        OutlinedTextField(
            value = sinopsis,
            onValueChange = { sinopsis = it.take(1000) },
            label = { Text("Sinopsis") },
            minLines = 4,
            maxLines = 8,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        Text("${sinopsis.length}/1000", color = TextoSuave, fontSize = 12.sp)

        val mensajeError = errorGuardar ?: aviso
        if (mensajeError != null) {
            Text(mensajeError, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(4.dp))
        BotonAmbar(
            texto = if (guardando) "Guardando..." else "Guardar",
            onClick = {
                onGuardar(
                    Libro(
                        id = libro?.id,
                        titulo = titulo.trim(),
                        autor = autor.trim(),
                        genero = genero,
                        anio = anio.toIntOrNull(),
                        sinopsis = sinopsis.trim()
                    ),
                    portadaNueva,
                    pdfNuevo
                )
            },
            enabled = valido && !guardando
        )
        Spacer(Modifier.height(24.dp))
    }
}
