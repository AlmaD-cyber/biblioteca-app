package com.biblioteca.shared.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.biblioteca.shared.data.ApiException
import com.biblioteca.shared.data.Servicios
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.plataforma.decodificarImagen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Descarga las portadas una sola vez y las guarda en memoria. */
object GestorPortadas {
    private val cache = HashMap<String, ImageBitmap>()

    suspend fun obtener(libro: Libro): ImageBitmap? {
        val id = libro.id ?: return null
        if (!libro.tienePortada) return null

        // La versión cambia cada vez que el bibliotecario sube una portada nueva
        val clave = "$id-${libro.portadaVersion}"
        cache[clave]?.let { return it }

        return try {
            val bytes = Servicios.api.portada(id)
            val imagen = withContext(Dispatchers.Default) { decodificarImagen(bytes) }
            if (imagen != null) cache[clave] = imagen
            imagen
        } catch (e: ApiException) {
            null
        }
    }

    fun limpiar() = cache.clear()
}
