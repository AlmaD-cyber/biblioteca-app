package com.biblioteca.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.BibliotecaApi
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.Usuario
import kotlinx.coroutines.launch

/** Maneja el login, el registro y la sesión actual. */
class AuthViewModel(
    private val api: BibliotecaApi = Servicios.api
) : ViewModel() {

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                usuario = api.login(email, password).usuario
            } catch (e: ApiException) {
                error = e.message
            }
            cargando = false
        }
    }

    fun registrar(nombre: String, email: String, password: String) {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                usuario = api.registro(nombre, email, password).usuario
            } catch (e: ApiException) {
                error = e.message
            }
            cargando = false
        }
    }

    fun limpiarError() {
        error = null
    }

    fun cerrarSesion() {
        api.token = null
        usuario = null
        error = null
    }
}
