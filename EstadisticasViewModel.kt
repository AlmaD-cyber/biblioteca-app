package com.biblioteca.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.BibliotecaApi
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.EstadisticaUsuario
import kotlinx.coroutines.launch

/** Estadísticas para el bibliotecario: qué libros vio cada lector. */
class EstadisticasViewModel(
    private val api: BibliotecaApi = Servicios.api
) : ViewModel() {

    var usuarios by mutableStateOf<List<EstadisticaUsuario>>(emptyList())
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
                usuarios = api.estadisticas()
            } catch (e: ApiException) {
                error = e.message
            }
            cargando = false
        }
    }

    fun limpiar() {
        usuarios = emptyList()
        error = null
    }
}
