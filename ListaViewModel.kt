package com.biblioteca.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.BibliotecaApi
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.Progreso
import kotlinx.coroutines.launch

/** "Mi lista" del lector: libros por leer, favoritos y progreso de lectura. */
class ListaViewModel(
    private val api: BibliotecaApi = Servicios.api
) : ViewModel() {

    var porLeer by mutableStateOf<Set<Int>>(emptySet())
        private set
    var favoritos by mutableStateOf<Set<Int>>(emptySet())
        private set
    var progresos by mutableStateOf<Map<Int, Progreso>>(emptyMap())
        private set

    // Para contar una sola vista por libro en cada sesión
    private val vistasSesion = mutableSetOf<Int>()

    fun cargar() {
        viewModelScope.launch {
            try {
                val lista = api.miLista()
                porLeer = lista.porLeer.toSet()
                favoritos = lista.favoritos.toSet()
                progresos = api.progresos().associateBy { it.libroId }
            } catch (e: ApiException) {
                // si falla, se queda con lo que tenía
            }
        }
    }

    /** Agrega o quita el libro de "por leer". Se actualiza primero la pantalla y luego el servidor. */
    fun alternarPorLeer(id: Int) {
        val activar = id !in porLeer
        porLeer = if (activar) porLeer + id else porLeer - id
        viewModelScope.launch {
            try {
                api.setPorLeer(id, activar)
            } catch (e: ApiException) {
                porLeer = if (activar) porLeer - id else porLeer + id // deshacer
            }
        }
    }

    fun alternarFavorito(id: Int) {
        val activar = id !in favoritos
        favoritos = if (activar) favoritos + id else favoritos - id
        viewModelScope.launch {
            try {
                api.setFavorito(id, activar)
            } catch (e: ApiException) {
                favoritos = if (activar) favoritos - id else favoritos + id
            }
        }
    }

    fun guardarProgreso(libroId: Int, pagina: Int, total: Int) {
        progresos = progresos + (libroId to Progreso(libroId, pagina, total))
        viewModelScope.launch {
            try {
                api.guardarProgreso(libroId, pagina, total)
            } catch (e: ApiException) {
                // no es crítico
            }
        }
    }

    fun registrarVista(libroId: Int) {
        if (!vistasSesion.add(libroId)) return
        viewModelScope.launch {
            try {
                api.registrarVista(libroId)
            } catch (e: ApiException) {
                // no es crítico
            }
        }
    }

    fun limpiar() {
        porLeer = emptySet()
        favoritos = emptySet()
        progresos = emptyMap()
        vistasSesion.clear()
    }
}
