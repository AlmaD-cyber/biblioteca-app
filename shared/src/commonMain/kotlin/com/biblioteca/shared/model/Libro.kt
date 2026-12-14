package com.biblioteca.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class Libro(
    val id: Int? = null,
    val titulo: String,
    val autor: String,
    val genero: String = "Aventura",
    val anio: Int? = null,
    val sinopsis: String = ""
)

@Serializable
data class Usuario(val id: Int, val nombre: String, val email: String, val rol: String)

@Serializable
data class AuthResponse(val token: String, val usuario: Usuario)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegistroRequest(val nombre: String, val email: String, val password: String)

const val ROL_LECTOR = "LECTOR"
const val ROL_BIBLIOTECARIO = "BIBLIOTECARIO"

val GENEROS = listOf("Aventura", "Terror", "Romance", "Fantasía")
