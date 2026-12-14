package com.biblioteca.shared.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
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
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.ROL_BIBLIOTECARIO
import com.biblioteca.shared.model.Usuario
import com.biblioteca.shared.model.estaEn
import com.biblioteca.shared.plataforma.SolicitarPermisoNotificaciones
import com.biblioteca.shared.plataforma.rememberNotificador
import com.biblioteca.shared.ui.screens.PantallaCatalogo
import com.biblioteca.shared.ui.screens.PantallaDetalle
import com.biblioteca.shared.ui.screens.PantallaEstadisticas
import com.biblioteca.shared.ui.screens.PantallaExplorar
import com.biblioteca.shared.ui.screens.PantallaFormulario
import com.biblioteca.shared.ui.screens.PantallaInicio
import com.biblioteca.shared.ui.screens.PantallaLector
import com.biblioteca.shared.ui.screens.PantallaLogin
import com.biblioteca.shared.ui.screens.PantallaMiLista
import com.biblioteca.shared.ui.screens.PantallaPerfil
import com.biblioteca.shared.ui.screens.PantallaRegistro
import kotlinx.coroutines.delay

/** Punto de entrada: sin sesión muestra login/registro; con sesión, la app según el rol. */
@Composable
fun App() {
    BibliotecaTheme {
        val auth: AuthViewModel = viewModel { AuthViewModel() }
        val libros: LibrosViewModel = viewModel { LibrosViewModel() }
        val lista: ListaViewModel = viewModel { ListaViewModel() }
        val estadisticas: EstadisticasViewModel = viewModel { EstadisticasViewModel() }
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
                lista = lista,
                estadisticas = estadisticas,
                onCerrarSesion = {
                    libros.limpiar()
                    lista.limpiar()
                    estadisticas.limpiar()
                    GestorPortadas.limpiar()
                    auth.cerrarSesion()
                }
            )
        }
    }
}

private class Pestana(val ruta: String, val titulo: String, val icono: ImageVector)

@Composable
private fun AppPrincipal(
    usuario: Usuario,
    vm: LibrosViewModel,
    lista: ListaViewModel,
    estadisticas: EstadisticasViewModel,
    onCerrarSesion: () -> Unit
) {
    val nav = rememberNavController()
    val esBibliotecario = usuario.rol == ROL_BIBLIOTECARIO

    // Cada rol tiene sus propias pestañas
    val pestanas = if (esBibliotecario) {
        listOf(
            Pestana("catalogo", "Catálogo", Icons.Default.Book),
            Pestana("actividad", "Actividad", Icons.Default.BarChart),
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

    // Carga inicial de datos
    LaunchedEffect(usuario.id) {
        vm.cargar()
        if (!esBibliotecario) lista.cargar()
    }

    // Notificaciones (solo lectores): se consulta al servidor cada 20 segundos
    if (!esBibliotecario) {
        SolicitarPermisoNotificaciones()
        val notificar = rememberNotificador()
        LaunchedEffect(usuario.id) {
            while (true) {
                try {
                    val nuevas = Servicios.api.notificacionesNuevas()
                    if (nuevas.isNotEmpty()) {
                        nuevas.forEach { notificar("Mi Biblioteca", it.mensaje) }
                        vm.cargar() // para que el libro nuevo aparezca en pantalla
                    }
                } catch (e: ApiException) {
                    // sin conexión: se vuelve a intentar en el siguiente ciclo
                }
                delay(20_000)
            }
        }
    }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            // La barra inferior solo se ve en las pestañas, no en detalle, formulario ni lector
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
                PantallaInicio(
                    vm = vm,
                    lista = lista,
                    onLibro = { nav.navigate("detalle/$it") },
                    onLeer = { nav.navigate("lector/$it") }
                )
            }
            composable("explorar") {
                PantallaExplorar(vm, onLibro = { nav.navigate("detalle/$it") })
            }
            composable("milista") {
                PantallaMiLista(vm.libros, lista, onLibro = { nav.navigate("detalle/$it") })
            }
            composable("lector/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                val libro = vm.libros.firstOrNull { it.id == id }
                if (libro != null) {
                    PantallaLector(
                        libro = libro,
                        paginaInicial = id?.let { lista.progresos[it] }?.pagina ?: 0,
                        obtenerPdf = { Servicios.api.pdf(it) },
                        onProgreso = { pagina, total -> id?.let { lista.guardarProgreso(it, pagina, total) } },
                        onVolver = { nav.popBackStack() }
                    )
                }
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
            composable("actividad") {
                PantallaEstadisticas(estadisticas)
            }
            composable("formulario/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                val libro = vm.libros.firstOrNull { it.id == id } // null = libro nuevo
                PantallaFormulario(
                    libro = libro,
                    guardando = vm.guardando,
                    errorGuardar = vm.errorGuardar,
                    onGuardar = { datos, portada, pdf ->
                        vm.guardar(datos, portada, pdf) { nav.popBackStack() }
                    },
                    onVolver = {
                        vm.limpiarErrorGuardar()
                        nav.popBackStack()
                    }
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
                    // Cada vez que un lector abre un libro se guarda una vista
                    LaunchedEffect(libro.id) {
                        if (!esBibliotecario) libro.id?.let { lista.registrarVista(it) }
                    }
                    PantallaDetalle(
                        libro = libro,
                        todos = vm.libros,
                        esBibliotecario = esBibliotecario,
                        enLista = libro.estaEn(lista.porLeer),
                        esFavorito = libro.estaEn(lista.favoritos),
                        progreso = libro.id?.let { lista.progresos[it] },
                        onVolver = { nav.popBackStack() },
                        onLibro = { nav.navigate("detalle/$it") },
                        onEditar = { nav.navigate("formulario/${libro.id}") },
                        onEliminar = {
                            libro.id?.let { vm.eliminar(it) }
                            nav.popBackStack()
                        },
                        onLeer = { libro.id?.let { nav.navigate("lector/$it") } },
                        onAlternarLista = { libro.id?.let { lista.alternarPorLeer(it) } },
                        onAlternarFavorito = { libro.id?.let { lista.alternarFavorito(it) } }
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
