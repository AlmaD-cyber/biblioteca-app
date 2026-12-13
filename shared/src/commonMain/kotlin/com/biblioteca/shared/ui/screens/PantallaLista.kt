package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.biblioteca.shared.ui.LibrosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    vm: LibrosViewModel,
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi Biblioteca 📚") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Icon(Icons.Default.Add, contentDescription = "Agregar libro")
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                vm.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                vm.error != null -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(vm.error!!)
                    Button(onClick = { vm.cargar() }) { Text("Reintentar") }
                }

                vm.libros.isEmpty() -> Text(
                    "Aún no tienes libros. ¡Agrega uno con el botón +!",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn {
                    items(vm.libros) { libro ->
                        ListItem(
                            headlineContent = { Text(libro.titulo) },
                            supportingContent = { Text("${libro.autor} • ${libro.estado}") },
                            modifier = Modifier.clickable { onDetalle(libro.id!!) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
