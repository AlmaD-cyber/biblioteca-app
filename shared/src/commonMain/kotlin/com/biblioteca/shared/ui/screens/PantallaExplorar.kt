package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.GENEROS
import com.biblioteca.shared.ui.ChipGenero
import com.biblioteca.shared.ui.EstadoCarga
import com.biblioteca.shared.ui.LibrosViewModel
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.TituloPantalla
import com.biblioteca.shared.ui.coloresCampo

/** Explorar: búsqueda por título o autor + filtros por género. (En la etapa 5 se agrega el micrófono.) */
@Composable
fun PantallaExplorar(vm: LibrosViewModel, onLibro: (Int) -> Unit) {
    var consulta by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("Todos") }

    val filtrados = vm.libros.filter { l ->
        (genero == "Todos" || l.genero == genero) &&
            (consulta.isBlank() ||
                l.titulo.contains(consulta, ignoreCase = true) ||
                l.autor.contains(consulta, ignoreCase = true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        TituloPantalla("Explorar")

        OutlinedTextField(
            value = consulta,
            onValueChange = { consulta = it },
            placeholder = { Text("Busca por título o autor", color = TextoSuave) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (listOf("Todos") + GENEROS).forEach { g ->
                ChipGenero(g, g == genero) { genero = g }
            }
        }

        EstadoCarga(
            cargando = vm.cargando,
            error = vm.error,
            vacio = filtrados.isEmpty(),
            mensajeVacio = "No encontramos libros con ese filtro",
            onReintentar = { vm.cargar() }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtrados) { libro ->
                    Column(Modifier.clickable { libro.id?.let(onLibro) }) {
                        PortadaLibro(libro, Modifier.fillMaxWidth(), 14.sp, 10.sp)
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
                            libro.sinopsis,
                            color = TextoSuave,
                            fontSize = 12.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
