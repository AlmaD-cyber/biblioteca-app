package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.model.Progreso
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.BarraProgreso
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.BotonAtras
import com.biblioteca.shared.ui.BotonSecundario
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave

/**
 * Detalle del libro.
 * LECTOR: "Empezar a leer", "Mi lista" y corazón de favorito.
 * BIBLIOTECARIO: "Editar" y "Eliminar".
 */
@Composable
fun PantallaDetalle(
    libro: Libro,
    todos: List<Libro>,
    esBibliotecario: Boolean,
    enLista: Boolean,
    esFavorito: Boolean,
    progreso: Progreso?,
    onVolver: () -> Unit,
    onLibro: (Int) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onLeer: () -> Unit,
    onAlternarLista: () -> Unit,
    onAlternarFavorito: () -> Unit
) {
    var confirmar by remember { mutableStateOf(false) }
    val parecidos = todos.filter { it.id != libro.id && it.genero == libro.genero }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BotonAtras(onVolver)
            if (!esBibliotecario) {
                IconButton(
                    onClick = onAlternarFavorito,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Tarjeta)
                ) {
                    Icon(
                        if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = if (esFavorito) Ambar else Texto
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PortadaLibro(libro, Modifier.width(200.dp))
        }
        Spacer(Modifier.height(20.dp))

        Text(
            libro.titulo,
            color = Texto,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            buildString {
                append(libro.autor)
                libro.anio?.let { append(", $it") }
                append(" · ")
                append(libro.genero)
            },
            color = TextoSuave,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(16.dp))

        if (esBibliotecario) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonAmbar("Editar", onEditar, Modifier.weight(1f))
                BotonSecundario("Eliminar", { confirmar = true }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                (if (libro.tienePortada) "Portada ✓" else "Sin portada") + "  ·  " +
                    (if (libro.tienePdf) "PDF ✓" else "Sin PDF"),
                color = TextoSuave,
                fontSize = 13.sp
            )
        } else {
            val textoLeer = when {
                !libro.tienePdf -> "PDF no disponible"
                progreso != null -> "Continuar leyendo"
                else -> "Empezar a leer"
            }
            BotonAmbar(textoLeer, onLeer, enabled = libro.tienePdf)
            if (progreso != null && libro.tienePdf) {
                Spacer(Modifier.height(8.dp))
                BarraProgreso((progreso.pagina + 1f) / progreso.total.coerceAtLeast(1))
                Text(
                    "Página ${progreso.pagina + 1} de ${progreso.total}",
                    color = TextoSuave,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            BotonSecundario(if (enLista) "En mi lista ✓" else "Añadir a mi lista", onAlternarLista)
        }

        Spacer(Modifier.height(24.dp))
        Text("Sinopsis", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            libro.sinopsis.ifBlank { "Este libro todavía no tiene sinopsis." },
            color = TextoSuave,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )

        if (parecidos.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text("Te puede gustar", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(parecidos) { otro ->
                    PortadaLibro(otro, Modifier.width(112.dp).clickable { otro.id?.let(onLibro) })
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            containerColor = Tarjeta,
            titleContentColor = Texto,
            textContentColor = TextoSuave,
            title = { Text("Eliminar libro") },
            text = { Text("¿Seguro que quieres eliminar \"${libro.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = { confirmar = false; onEliminar() }) { Text("Eliminar", color = Ambar) }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) { Text("Cancelar", color = TextoSuave) }
            }
        )
    }
}
