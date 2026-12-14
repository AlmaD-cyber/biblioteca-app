package com.biblioteca.shared.data

import com.biblioteca.shared.model.AuthResponse
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.model.LoginRequest
import com.biblioteca.shared.model.RegistroRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

/** Error con un mensaje listo para mostrar al usuario. */
class ApiException(message: String) : Exception(message)

/** Capa de datos: habla con el backend por HTTP/JSON y envía el token en cada petición. */
class BibliotecaApi {

    /** Token JWT de la sesión actual (null si no hay sesión). */
    var token: String? = null

    private val base = ApiConfig.BASE_URL

    private val client = HttpClient {
        expectSuccess = true // lanza excepción si el servidor responde 4xx/5xx
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; encodeDefaults = true })
        }
    }

    private fun HttpRequestBuilder.conToken() {
        token?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    /** Convierte cualquier fallo de red o del servidor en un ApiException con mensaje claro. */
    private suspend fun <T> llamar(bloque: suspend () -> T): T {
        try {
            return bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ResponseException) {
            val texto = try { e.response.bodyAsText() } catch (_: Exception) { "" }
            throw ApiException(texto.ifBlank { "Error del servidor (${e.response.status.value})" })
        } catch (e: Exception) {
            throw ApiException("No se pudo conectar al servidor")
        }
    }

    // ---------- Autenticación ----------

    suspend fun login(email: String, password: String): AuthResponse = llamar {
        val r = client.post("$base/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email.trim(), password))
        }.body<AuthResponse>()
        token = r.token
        r
    }

    suspend fun registro(nombre: String, email: String, password: String): AuthResponse = llamar {
        val r = client.post("$base/auth/registro") {
            contentType(ContentType.Application.Json)
            setBody(RegistroRequest(nombre.trim(), email.trim(), password))
        }.body<AuthResponse>()
        token = r.token
        r
    }

    // ---------- Libros ----------

    suspend fun obtenerLibros(): List<Libro> = llamar {
        client.get("$base/libros") { conToken() }.body<List<Libro>>()
    }

    suspend fun crear(libro: Libro) = llamar<Unit> {
        client.post("$base/libros") {
            conToken()
            contentType(ContentType.Application.Json)
            setBody(libro)
        }
    }

    suspend fun actualizar(libro: Libro) = llamar<Unit> {
        client.put("$base/libros/${libro.id}") {
            conToken()
            contentType(ContentType.Application.Json)
            setBody(libro)
        }
    }

    suspend fun eliminar(id: Int) = llamar<Unit> {
        client.delete("$base/libros/$id") { conToken() }
    }
}

/** Instancia única compartida por todos los ViewModels (así comparten el token). */
object Servicios {
    val api = BibliotecaApi()
}
