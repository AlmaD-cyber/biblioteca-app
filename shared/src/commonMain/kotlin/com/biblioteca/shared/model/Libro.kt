package com.biblioteca.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class Libro(
    val id: Int? = null,
    val titulo: String,
    val autor: String,
    val estado: String = "PENDIENTE" // PENDIENTE | LEYENDO | LEIDO
)

val ESTADOS = listOf("PENDIENTE", "LEYENDO", "LEIDO")
