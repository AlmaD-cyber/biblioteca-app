package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.plataforma.DocumentoPdf
import com.biblioteca.shared.plataforma.abrirPdf
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.BotonAtras
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

private sealed interface EstadoPdf {
    object Cargando : EstadoPdf
    class Error(val mensaje: String) : EstadoPdf
    class Listo(val documento: DocumentoPdf) : EstadoPdf
}

/** Lector de PDF dentro de la app. Guarda la página en la que vas para "Seguir leyendo". */
@Composable
fun PantallaLector(
    libro: Libro,
    paginaInicial: Int,
    obtenerPdf: suspend (Int) -> ByteArray,
    onProgreso: (pagina: Int, total: Int) -> Unit,
    onVolver: () -> Unit
) {
    var estado by remember { mutableStateOf<EstadoPdf>(EstadoPdf.Cargando) }
    var paginaActual by remember { mutableIntStateOf(paginaInicial) }

    // Descarga el PDF y lo abre
    LaunchedEffect(libro.id) {
        val id = libro.id
        if (id == null) {
            estado = EstadoPdf.Error("Libro no válido")
        } else {
            estado = try {
                val bytes = obtenerPdf(id)
                val documento = withContext(Dispatchers.Default) { abrirPdf(bytes) }
                if (documento != null) EstadoPdf.Listo(documento) else EstadoPdf.Error("No se pudo abrir el PDF")
            } catch (e: ApiException) {
                EstadoPdf.Error(e.message ?: "No se pudo descargar el PDF")
            }
        }
    }

    // Al salir se libera el archivo
    DisposableEffect(Unit) {
        onDispose { (estado as? EstadoPdf.Listo)?.documento?.cerrar() }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BotonAtras(onVolver)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    libro.titulo,
                    color = Texto,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val listo = estado as? EstadoPdf.Listo
                if (listo != null) {
                    Text(
                        "Página ${paginaActual + 1} de ${listo.documento.paginas}",
                        color = TextoSuave,
                        fontSize = 13.sp
                    )
                }
            }
        }

        when (val actual = estado) {
            is EstadoPdf.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Ambar)
            }
            is EstadoPdf.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(actual.mensaje, color = Texto, modifier = Modifier.padding(24.dp))
            }
            is EstadoPdf.Listo -> VisorPdf(
                documento = actual.documento,
                paginaInicial = paginaInicial,
                onPagina = { paginaActual = it },
                onProgreso = onProgreso
            )
        }
    }
}

@Composable
private fun VisorPdf(
    documento: DocumentoPdf,
    paginaInicial: Int,
    onPagina: (Int) -> Unit,
    onProgreso: (Int, Int) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val anchoPx = with(LocalDensity.current) { (maxWidth - 24.dp).roundToPx() }
        val ultima = (documento.paginas - 1).coerceAtLeast(0)
        val estadoLista = rememberLazyListState(initialFirstVisibleItemIndex = paginaInicial.coerceIn(0, ultima))

        // Guarda el progreso un momento después de que el lector deja de moverse
        LaunchedEffect(estadoLista) {
            snapshotFlow { estadoLista.firstVisibleItemIndex }.collectLatest { indice ->
                onPagina(indice)
                delay(1200)
                onProgreso(indice, documento.paginas)
            }
        }
        // ...y también al salir de la pantalla
        DisposableEffect(Unit) {
            onDispose { onProgreso(estadoLista.firstVisibleItemIndex, documento.paginas) }
        }

        LazyColumn(
            state = estadoLista,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(documento.paginas) { indice ->
                PaginaPdf(documento, indice, anchoPx)
            }
        }
    }
}

@Composable
private fun PaginaPdf(documento: DocumentoPdf, indice: Int, anchoPx: Int) {
    val imagen: ImageBitmap? by produceState<ImageBitmap?>(null, documento, indice) {
        value = withContext(Dispatchers.Default) { documento.renderizar(indice, anchoPx) }
    }
    val bitmap = imagen
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Página ${indice + 1}",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.707f).background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Ambar)
        }
    }
}
