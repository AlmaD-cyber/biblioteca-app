package com.biblioteca.shared.data

import com.biblioteca.shared.model.Libro
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Capa de datos: se comunica con el backend por HTTP/JSON. */
class LibroRepository {

    private val client = HttpClient {
        expectSuccess = true // lanza excepción si el servidor responde 4xx/5xx
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    private val url = "${ApiConfig.BASE_URL}/libros"

    suspend fun obtenerLibros(): List<Libro> = client.get(url).body()

    suspend fun crear(libro: Libro) {
        client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(libro)
        }
    }

    suspend fun actualizar(libro: Libro) {
        client.put("$url/${libro.id}") {
            contentType(ContentType.Application.Json)
            setBody(libro)
        }
    }

    suspend fun eliminar(id: Int) {
        client.delete("$url/$id")
    }
}
