package com.biblioteca.shared.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.biblioteca.shared.model.ROL_BIBLIOTECARIO
import com.biblioteca.shared.model.Usuario
import com.biblioteca.shared.ui.screens.PantallaCatalogo
import com.biblioteca.shared.ui.screens.PantallaDetalle
import com.biblioteca.shared.ui.screens.PantallaExplorar
import com.biblioteca.shared.ui.screens.PantallaFormulario
import com.biblioteca.shared.ui.screens.PantallaInicio
import com.biblioteca.shared.ui.screens.PantallaLogin
import com.biblioteca.shared.ui.screens.PantallaMiLista
import com.biblioteca.shared.ui.screens.PantallaPerfil
import com.biblioteca.shared.ui.screens.PantallaRegistro

/** Punto de entrada: sin sesión muestra login/registro; con sesión, la app según el rol. */
@Composable
fun App() {
    BibliotecaTheme {
        val auth: AuthViewModel = viewModel { AuthViewModel() }
        val libros: LibrosViewModel = viewModel { LibrosViewModel() }
        val usuario = auth.usuario

        if (usuario == null) {
            var enRegistro by remember { mutableStateOf(false) }
            if (enRegistro) {
                PantallaRegistro(auth, onVolver = { auth.limpiarError(); enRegistro = false })
            } else {
                PantallaLogin(auth, onRegistro = { auth.limpiarError(); enRegistro = true })
            }
        } else {
            AppPrincipal(
                usuario = usuario,
                vm = libros,
                onCerrarSesion = {
                    libros.limpiar()
                    auth.cerrarSesion()
                }
            )
        }
    }
}

private class Pestana(val ruta: String, val titulo: String, val icono: ImageVector)

@Composable
private fun AppPrincipal(usuario: Usuario, vm: LibrosViewModel, onCerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val esBibliotecario = usuario.rol == ROL_BIBLIOTECARIO

    // Cada rol tiene sus propias pestañas
    val pestanas = if (esBibliotecario) {
        listOf(
            Pestana("catalogo", "Catálogo", Icons.Default.Book),
            Pestana("perfil", "Perfil", Icons.Default.Person)
        )
    } else {
        listOf(
            Pestana("inicio", "Inicio", Icons.Default.Home),
            Pestana("explorar", "Explorar", Icons.Default.Search),
            Pestana("milista", "Mi lista", Icons.Default.Bookmark),
            Pestana("perfil", "Perfil", Icons.Default.Person)
        )
    }
    val rutaInicial = pestanas.first().ruta

    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    LaunchedEffect(usuario.id) { vm.cargar() }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            // La barra inferior solo se ve en las pestañas, no en detalle ni formulario
            if (pestanas.any { it.ruta == rutaActual }) {
                BarraInferior(pestanas, rutaActual, rutaInicial, nav)
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = rutaInicial,
            modifier = Modifier.padding(padding)
        ) {
            // ----- LECTOR -----
            composable("inicio") {
                PantallaInicio(vm, onLibro = { nav.navigate("detalle/$it") })
            }
            composable("explorar") {
                PantallaExplorar(vm, onLibro = { nav.navigate("detalle/$it") })
            }
            composable("milista") {
                PantallaMiLista()
            }

            // ----- BIBLIOTECARIO -----
            composable("catalogo") {
                PantallaCatalogo(
                    vm = vm,
                    onDetalle = { nav.navigate("detalle/$it") },
                    onNuevo = { nav.navigate("formulario/-1") },
                    onEditar = { nav.navigate("formulario/$it") }
                )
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

            // ----- COMPARTIDAS -----
            composable("perfil") {
                PantallaPerfil(usuario, onCerrarSesion)
            }
            composable("detalle/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                val libro = vm.libros.firstOrNull { it.id == id }
                if (libro != null) {
                    PantallaDetalle(
                        libro = libro,
                        todos = vm.libros,
                        esBibliotecario = esBibliotecario,
                        onVolver = { nav.popBackStack() },
                        onLibro = { nav.navigate("detalle/$it") },
                        onEditar = { nav.navigate("formulario/${libro.id}") },
                        onEliminar = {
                            libro.id?.let { vm.eliminar(it) }
                            nav.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BarraInferior(
    pestanas: List<Pestana>,
    rutaActual: String?,
    rutaInicial: String,
    nav: NavHostController
) {
    NavigationBar(containerColor = Fondo, contentColor = TextoSuave) {
        pestanas.forEach { p ->
            NavigationBarItem(
                selected = p.ruta == rutaActual,
                onClick = {
                    nav.navigate(p.ruta) {
                        popUpTo(rutaInicial) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(p.icono, contentDescription = p.titulo) },
                label = { Text(p.titulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Ambar,
                    selectedTextColor = Ambar,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = TextoSuave,
                    unselectedTextColor = TextoSuave
                )
            )
        }
    }
}
