package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.BotonSecundario
import com.biblioteca.shared.ui.EstadoCarga
import com.biblioteca.shared.ui.LibrosViewModel
import com.biblioteca.shared.ui.PortadaLibro
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave

/** Inicio del LECTOR: libro destacado y filas de portadas por género. */
@Composable
fun PantallaInicio(vm: LibrosViewModel, onLibro: (Int) -> Unit) {
    EstadoCarga(
        cargando = vm.cargando,
        error = vm.error,
        vacio = vm.libros.isEmpty(),
        mensajeVacio = "Aún no hay libros en el catálogo",
        onReintentar = { vm.cargar() }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Text(
                    "Estante",
                    color = Texto,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            vm.libros.firstOrNull()?.let { destacado ->
                item { TarjetaDestacada(destacado, onLibro) }
            }

            vm.libros.groupBy { it.genero }.forEach { (genero, lista) ->
                item {
                    Column {
                        Text(
                            genero,
                            color = Texto,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(lista) { libro ->
                                PortadaLibro(
                                    libro,
                                    Modifier.width(112.dp).clickable { libro.id?.let(onLibro) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaDestacada(libro: Libro, onLibro: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Tarjeta)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PortadaLibro(libro, Modifier.width(130.dp), 20.sp, 12.sp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                libro.titulo,
                color = Texto,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                libro.sinopsis,
                color = TextoSuave,
                fontSize = 14.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            BotonAmbar("Leer ahora", { libro.id?.let(onLibro) })
            BotonSecundario("Añadir a mi lista", { libro.id?.let(onLibro) })
        }
    }
}
