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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.BotonAtras
import com.biblioteca.shared.ui.BotonSecundario
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave

/** Detalle del libro. El LECTOR ve "Empezar a leer / Mi lista"; el BIBLIOTECARIO ve "Editar / Eliminar". */
@Composable
fun PantallaDetalle(
    libro: Libro,
    todos: List<Libro>,
    esBibliotecario: Boolean,
    onVolver: () -> Unit,
    onLibro: (Int) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var aviso by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }
    val parecidos = todos.filter { it.id != libro.id && it.genero == libro.genero }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        BotonAtras(onVolver)
        Spacer(Modifier.height(16.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PortadaLibro(libro, Modifier.width(200.dp), 28.sp, 14.sp)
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

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (esBibliotecario) {
                BotonAmbar("Editar", onEditar, Modifier.weight(1f))
                BotonSecundario("Eliminar", { confirmar = true }, Modifier.weight(1f))
            } else {
                BotonAmbar("Empezar a leer", { aviso = true }, Modifier.weight(1f))
                BotonSecundario("Mi lista", { aviso = true }, Modifier.weight(1f))
            }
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

    if (aviso) {
        AlertDialog(
            onDismissRequest = { aviso = false },
            containerColor = Tarjeta,
            titleContentColor = Texto,
            textContentColor = TextoSuave,
            title = { Text("Próximamente") },
            text = { Text("Leer el libro y guardarlo en tu lista estarán disponibles en la siguiente etapa.") },
            confirmButton = { TextButton(onClick = { aviso = false }) { Text("Entendido", color = Ambar) } }
        )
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
