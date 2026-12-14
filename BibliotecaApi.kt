package com.biblioteca.shared.data

import com.biblioteca.shared.model.AuthResponse
import com.biblioteca.shared.model.EstadisticaUsuario
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.model.LoginRequest
import com.biblioteca.shared.model.MiLista
import com.biblioteca.shared.model.Notificacion
import com.biblioteca.shared.model.Progreso
import com.biblioteca.shared.model.ProgresoRequest
import com.biblioteca.shared.model.RegistroRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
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
        install(HttpTimeout) {
            connectTimeoutMillis = 20_000
            socketTimeoutMillis = 90_000
            requestTimeoutMillis = 120_000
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

    suspend fun crear(libro: Libro): Libro = llamar {
        client.post("$base/libros") {
            conToken()
            contentType(ContentType.Application.Json)
            setBody(libro)
        }.body<Libro>()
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

    // ---------- Portadas y PDF ----------

    suspend fun portada(id: Int): ByteArray = llamar {
        client.get("$base/libros/$id/portada") { conToken() }.body<ByteArray>()
    }

    suspend fun pdf(id: Int): ByteArray = llamar {
        client.get("$base/libros/$id/pdf") { conToken() }.body<ByteArray>()
    }

    suspend fun subirPortada(id: Int, jpeg: ByteArray) = llamar<Unit> {
        client.put("$base/libros/$id/portada") {
            conToken()
            contentType(ContentType.Image.JPEG)
            setBody(jpeg)
        }
    }

    suspend fun subirPdf(id: Int, pdf: ByteArray) = llamar<Unit> {
        client.put("$base/libros/$id/pdf") {
            conToken()
            contentType(ContentType.Application.Pdf)
            setBody(pdf)
        }
    }

    // ---------- Mi lista, favoritos y progreso ----------

    suspend fun miLista(): MiLista = llamar {
        client.get("$base/mi-lista") { conToken() }.body<MiLista>()
    }

    suspend fun setPorLeer(id: Int, activo: Boolean) = llamar<Unit> {
        if (activo) client.put("$base/mi-lista/por-leer/$id") { conToken() }
        else client.delete("$base/mi-lista/por-leer/$id") { conToken() }
    }

    suspend fun setFavorito(id: Int, activo: Boolean) = llamar<Unit> {
        if (activo) client.put("$base/mi-lista/favoritos/$id") { conToken() }
        else client.delete("$base/mi-lista/favoritos/$id") { conToken() }
    }

    suspend fun progresos(): List<Progreso> = llamar {
        client.get("$base/progreso") { conToken() }.body<List<Progreso>>()
    }

    suspend fun guardarProgreso(libroId: Int, pagina: Int, total: Int) = llamar<Unit> {
        client.put("$base/progreso/$libroId") {
            conToken()
            contentType(ContentType.Application.Json)
            setBody(ProgresoRequest(pagina, total))
        }
    }

    // ---------- Actividad y notificaciones ----------

    suspend fun registrarVista(libroId: Int) = llamar<Unit> {
        client.post("$base/libros/$libroId/vista") { conToken() }
    }

    suspend fun estadisticas(): List<EstadisticaUsuario> = llamar {
        client.get("$base/estadisticas") { conToken() }.body<List<EstadisticaUsuario>>()
    }

    suspend fun notificacionesNuevas(): List<Notificacion> = llamar {
        client.get("$base/notificaciones/nuevas") { conToken() }.body<List<Notificacion>>()
    }
}

/** Instancia única compartida por todos los ViewModels (así comparten el token). */
object Servicios {
    val api = BibliotecaApi()
}
