package com.biblioteca.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.BibliotecaApi
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.Libro
import kotlinx.coroutines.launch

/** Estado del catálogo de libros. Sobrevive a rotaciones de pantalla. */
class LibrosViewModel(
    private val api: BibliotecaApi = Servicios.api
) : ViewModel() {

    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                libros = api.obtenerLibros()
            } catch (e: ApiException) {
                error = e.message
            }
            cargando = false
        }
    }

    fun guardar(libro: Libro) {
        viewModelScope.launch {
            try {
                if (libro.id == null) api.crear(libro) else api.actualizar(libro)
                cargar()
            } catch (e: ApiException) {
                error = e.message
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch {
            try {
                api.eliminar(id)
                cargar()
            } catch (e: ApiException) {
                error = e.message
            }
        }
    }

    /** Se llama al cerrar sesión para no dejar datos del usuario anterior. */
    fun limpiar() {
        libros = emptyList()
        error = null
    }
}
