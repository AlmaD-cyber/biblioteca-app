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

    /** Estado del formulario (mientras se guarda el libro y sus archivos). */
    var guardando by mutableStateOf(false)
        private set
    var errorGuardar by mutableStateOf<String?>(null)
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

    /**
     * Crea o edita el libro y, si se eligieron, sube la portada y el PDF.
     * Cuando todo sale bien llama a [alTerminar].
     */
    fun guardar(libro: Libro, portada: ByteArray?, pdf: ByteArray?, alTerminar: () -> Unit) {
        viewModelScope.launch {
            guardando = true
            errorGuardar = null
            var exito = false
            try {
                val id: Int? = if (libro.id == null) {
                    api.crear(libro).id
                } else {
                    api.actualizar(libro)
                    libro.id
                }
                if (id != null) {
                    if (portada != null) api.subirPortada(id, portada)
                    if (pdf != null) api.subirPdf(id, pdf)
                }
                exito = true
            } catch (e: ApiException) {
                errorGuardar = e.message
            }
            guardando = false
            if (exito) {
                cargar()
                alTerminar()
            }
        }
    }

    fun limpiarErrorGuardar() {
        errorGuardar = null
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
        errorGuardar = null
    }
}
