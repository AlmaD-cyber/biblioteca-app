package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.model.estaEn
import com.biblioteca.shared.ui.ChipGenero
import com.biblioteca.shared.ui.ListaViewModel
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.TituloPantalla

/** Mi lista del LECTOR: pestañas "Por leer" y "Favoritos". */
@Composable
fun PantallaMiLista(libros: List<Libro>, lista: ListaViewModel, onLibro: (Int) -> Unit) {
    var pestana by remember { mutableIntStateOf(0) }

    val porLeer = libros.filter { it.estaEn(lista.porLeer) }
    val favoritos = libros.filter { it.estaEn(lista.favoritos) }
    val mostrados = if (pestana == 0) porLeer else favoritos

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        TituloPantalla("Mi lista")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipGenero("Por leer (${porLeer.size})", pestana == 0) { pestana = 0 }
            ChipGenero("Favoritos (${favoritos.size})", pestana == 1) { pestana = 1 }
        }
        Spacer(Modifier.height(16.dp))

        if (mostrados.isEmpty()) {
            Text(
                if (pestana == 0) {
                    "Aún no guardaste libros para leer. Abre un libro y toca \"Añadir a mi lista\"."
                } else {
                    "Aún no tienes favoritos. Toca el corazón en el detalle de un libro."
                },
                color = TextoSuave,
                fontSize = 16.sp
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(mostrados) { libro ->
                    Column(Modifier.clickable { libro.id?.let(onLibro) }) {
                        PortadaLibro(libro, Modifier.fillMaxWidth())
                        Text(
                            libro.titulo,
                            color = Texto,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Text(
                            libro.autor,
                            color = TextoSuave,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
