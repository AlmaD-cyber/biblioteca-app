package com.biblioteca.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.shared.data.LibroRepository
import com.biblioteca.shared.model.Libro
import kotlinx.coroutines.launch

/** Guarda el estado de la UI y llama al repositorio. Sobrevive a rotaciones. */
class LibrosViewModel(
    private val repo: LibroRepository = LibroRepository()
) : ViewModel() {

    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                libros = repo.obtenerLibros()
            } catch (e: Exception) {
                error = "No se pudo conectar al servidor"
            }
            cargando = false
        }
    }

    fun guardar(libro: Libro) {
        viewModelScope.launch {
            try {
                if (libro.id == null) repo.crear(libro) else repo.actualizar(libro)
                cargar()
            } catch (e: Exception) {
                error = "No se pudo guardar el libro"
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch {
            try {
                repo.eliminar(id)
                cargar()
            } catch (e: Exception) {
                error = "No se pudo eliminar el libro"
            }
        }
    }
}
