package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.EstadoCarga
import com.biblioteca.shared.ui.LibrosViewModel
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSobreAmbar
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.TituloPantalla

/** Pantalla principal del BIBLIOTECARIO: gestiona el catálogo (ver, editar, eliminar, agregar). */
@Composable
fun PantallaCatalogo(
    vm: LibrosViewModel,
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Int) -> Unit
) {
    var aEliminar by remember { mutableStateOf<Libro?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            TituloPantalla("Catálogo")
            Text("${vm.libros.size} libros", color = TextoSuave, modifier = Modifier.padding(bottom = 8.dp))

            EstadoCarga(
                cargando = vm.cargando,
                error = vm.error,
                vacio = vm.libros.isEmpty(),
                mensajeVacio = "No hay libros. Agrega el primero con el botón +",
                onReintentar = { vm.cargar() }
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vm.libros) { libro ->
                        FilaLibro(
                            libro = libro,
                            onAbrir = { libro.id?.let(onDetalle) },
                            onEditar = { libro.id?.let(onEditar) },
                            onEliminar = { aEliminar = libro }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onNuevo,
            containerColor = Ambar,
            contentColor = TextoSobreAmbar,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar libro")
        }
    }

    aEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            containerColor = Tarjeta,
            titleContentColor = Texto,
            textContentColor = TextoSuave,
            title = { Text("Eliminar libro") },
            text = { Text("¿Seguro que quieres eliminar \"${libro.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    libro.id?.let { vm.eliminar(it) }
                    aEliminar = null
                }) { Text("Eliminar", color = Ambar) }
            },
            dismissButton = {
                TextButton(onClick = { aEliminar = null }) { Text("Cancelar", color = TextoSuave) }
            }
        )
    }
}

@Composable
private fun FilaLibro(
    libro: Libro,
    onAbrir: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Tarjeta)
            .clickable(onClick = onAbrir)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PortadaLibro(libro, Modifier.width(60.dp))
        Column(Modifier.weight(1f)) {
            Text(
                libro.titulo,
                color = Texto,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text("${libro.autor} · ${libro.genero}", color = TextoSuave, fontSize = 13.sp, maxLines = 1)
            Text(
                (if (libro.tienePortada) "Portada ✓" else "Sin portada") + "  ·  " +
                    (if (libro.tienePdf) "PDF ✓" else "Sin PDF"),
                color = if (libro.tienePortada && libro.tienePdf) Ambar else TextoSuave,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onEditar) {
            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Ambar)
        }
        IconButton(onClick = onEliminar) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextoSuave)
        }
    }
}
