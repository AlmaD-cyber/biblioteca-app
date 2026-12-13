package com.biblioteca.shared.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.biblioteca.shared.ui.screens.PantallaDetalle
import com.biblioteca.shared.ui.screens.PantallaFormulario
import com.biblioteca.shared.ui.screens.PantallaLista

/** Punto de entrada de la UI + grafo de navegación. */
@Composable
fun App() {
    MaterialTheme {
        val nav = rememberNavController()
        val vm: LibrosViewModel = viewModel { LibrosViewModel() }

        NavHost(navController = nav, startDestination = "lista") {

            composable("lista") {
                PantallaLista(
                    vm = vm,
                    onDetalle = { id -> nav.navigate("detalle/$id") },
                    onNuevo = { nav.navigate("formulario/-1") }
                )
            }

            composable("detalle/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                val libro = vm.libros.firstOrNull { it.id == id }
                if (libro != null) {
                    PantallaDetalle(
                        libro = libro,
                        onEditar = { nav.navigate("formulario/${libro.id}") },
                        onEliminar = {
                            vm.eliminar(libro.id!!)
                            nav.popBackStack()
                        },
                        onVolver = { nav.popBackStack() }
                    )
                }
            }

            composable("formulario/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                val libro = vm.libros.firstOrNull { it.id == id } // null = libro nuevo
                PantallaFormulario(
                    libro = libro,
                    onGuardar = {
                        vm.guardar(it)
                        nav.popBackStack()
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
        }
    }
}
