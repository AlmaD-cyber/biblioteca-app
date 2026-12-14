package com.biblioteca.shared.plataforma

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/*
 * Funciones que dependen de la plataforma (Android, iOS, web...).
 * Aquí solo se DECLARAN con "expect"; cada plataforma las implementa con "actual".
 * Las de Android están en shared/src/androidMain/.../Plataforma.android.kt
 */

/** Archivo elegido por el usuario en el selector del sistema. */
class ArchivoElegido(val nombre: String, val bytes: ByteArray)

/** Documento PDF abierto, que se puede dibujar página por página. */
interface DocumentoPdf {
    val paginas: Int
    fun renderizar(pagina: Int, anchoPx: Int): ImageBitmap?
    fun cerrar()
}

/** Devuelve una función que abre el selector de archivos del sistema (galería, documentos...). */
@Composable
expect fun rememberSelectorArchivo(tipoMime: String, alElegir: (ArchivoElegido?) -> Unit): () -> Unit

/** Convierte los bytes de una imagen (JPG, PNG...) en un ImageBitmap para mostrarla. */
expect fun decodificarImagen(bytes: ByteArray): ImageBitmap?

/** Reduce la imagen, corrige su rotación y la convierte a JPEG antes de subirla. */
expect fun prepararImagenParaSubir(bytes: ByteArray): ByteArray?

/** Abre un PDF para poder leerlo dentro de la app. */
expect fun abrirPdf(bytes: ByteArray): DocumentoPdf?

/** Devuelve una función que muestra una notificación del sistema (título, mensaje). */
@Composable
expect fun rememberNotificador(): (String, String) -> Unit

/** Pide al usuario el permiso para mostrar notificaciones (Android 13 o superior). */
@Composable
expect fun SolicitarPermisoNotificaciones()
