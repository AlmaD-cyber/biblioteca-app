package com.biblioteca.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class Libro(
    val id: Int? = null,
    val titulo: String,
    val autor: String,
    val genero: String = "Aventura",
    val anio: Int? = null,
    val sinopsis: String = "",
    val tienePortada: Boolean = false,
    val tienePdf: Boolean = false,
    val portadaVersion: Int = 0
)

/** true si el libro está dentro del conjunto de ids (mi lista o favoritos). */
fun Libro.estaEn(conjunto: Set<Int>): Boolean = id != null && id in conjunto

@Serializable
data class Usuario(val id: Int, val nombre: String, val email: String, val rol: String)

@Serializable
data class AuthResponse(val token: String, val usuario: Usuario)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegistroRequest(val nombre: String, val email: String, val password: String)

@Serializable
data class MiLista(val porLeer: List<Int> = emptyList(), val favoritos: List<Int> = emptyList())

@Serializable
data class Progreso(val libroId: Int, val pagina: Int, val total: Int)

@Serializable
data class ProgresoRequest(val pagina: Int, val total: Int)

@Serializable
data class Notificacion(val id: Int, val mensaje: String, val libroId: Int? = null)

@Serializable
data class LibroVisto(val libroId: Int, val titulo: String, val veces: Int)

@Serializable
data class EstadisticaUsuario(
    val usuarioId: Int,
    val nombre: String,
    val email: String,
    val libros: List<LibroVisto> = emptyList()
)

const val ROL_LECTOR = "LECTOR"
const val ROL_BIBLIOTECARIO = "BIBLIOTECARIO"

val GENEROS = listOf("Aventura", "Terror", "Romance", "Fantasía")
