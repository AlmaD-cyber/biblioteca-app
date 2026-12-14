package com.biblioteca.shared.plataforma

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

// ---------- Selector de archivos ----------

@Composable
actual fun rememberSelectorArchivo(tipoMime: String, alElegir: (ArchivoElegido?) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) {
            alElegir(null)
        } else {
            val bytes = try {
                contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                null
            }
            alElegir(if (bytes == null) null else ArchivoElegido(nombreDe(contexto, uri), bytes))
        }
    }
    return { lanzador.launch(tipoMime) }
}

private fun nombreDe(contexto: Context, uri: Uri): String {
    return try {
        contexto.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val columna = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (columna >= 0 && cursor.moveToFirst()) cursor.getString(columna) else null
        } ?: "archivo"
    } catch (e: Exception) {
        "archivo"
    }
}

// ---------- Imágenes ----------

actual fun decodificarImagen(bytes: ByteArray): ImageBitmap? =
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()

private fun rotacionExif(bytes: ByteArray): Float {
    return try {
        val exif = ExifInterface(ByteArrayInputStream(bytes))
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } catch (e: Exception) {
        0f
    }
}

actual fun prepararImagenParaSubir(bytes: ByteArray): ByteArray? {
    return try {
        // 1) Leer solo el tamaño para no gastar memoria con fotos enormes
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null

        var muestra = 1
        while (maxOf(limites.outWidth, limites.outHeight) / muestra > 2400) muestra *= 2

        val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones) ?: return null

        // 2) Corregir rotación y limitar el lado largo a 1200 px
        val matriz = Matrix()
        val rotacion = rotacionExif(bytes)
        if (rotacion != 0f) matriz.postRotate(rotacion)
        val mayor = maxOf(original.width, original.height).toFloat()
        if (mayor > 1200f) {
            val escala = 1200f / mayor
            matriz.postScale(escala, escala)
        }
        val ajustada = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)

        // 3) Fondo blanco (por si la imagen tiene transparencia) y JPEG
        val lienzo = Bitmap.createBitmap(ajustada.width, ajustada.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(lienzo)
        canvas.drawColor(android.graphics.Color.WHITE)
        canvas.drawBitmap(ajustada, 0f, 0f, null)

        val salida = ByteArrayOutputStream()
        lienzo.compress(Bitmap.CompressFormat.JPEG, 88, salida)
        salida.toByteArray()
    } catch (e: Exception) {
        null
    }
}

// ---------- PDF (PdfRenderer de Android) ----------

private class DocumentoPdfAndroid(bytes: ByteArray) : DocumentoPdf {
    private val archivo: File = File.createTempFile("libro", ".pdf").also { it.writeBytes(bytes) }
    private val descriptor: ParcelFileDescriptor =
        ParcelFileDescriptor.open(archivo, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = PdfRenderer(descriptor)

    override val paginas: Int = renderer.pageCount

    // PdfRenderer solo permite una página abierta a la vez
    override fun renderizar(pagina: Int, anchoPx: Int): ImageBitmap? = synchronized(this) {
        try {
            val p = renderer.openPage(pagina)
            try {
                val alto = (anchoPx.toFloat() * p.height / p.width).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(anchoPx, alto, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(android.graphics.Color.WHITE)
                p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap.asImageBitmap()
            } finally {
                p.close()
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun cerrar() {
        synchronized(this) {
            try {
                renderer.close()
                descriptor.close()
                archivo.delete()
            } catch (e: Exception) {
                // ya estaba cerrado
            }
        }
    }
}

actual fun abrirPdf(bytes: ByteArray): DocumentoPdf? =
    try {
        DocumentoPdfAndroid(bytes)
    } catch (e: Exception) {
        null
    }

// ---------- Notificaciones ----------

private const val CANAL_AVISOS = "avisos_biblioteca"

private fun mostrarNotificacion(contexto: Context, titulo: String, mensaje: String) {
    if (Build.VERSION.SDK_INT >= 33 &&
        contexto.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) return

    val manager = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= 26) {
        manager.createNotificationChannel(
            NotificationChannel(CANAL_AVISOS, "Avisos de la biblioteca", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    // Al tocar la notificación se abre la app
    val intentApp = contexto.packageManager.getLaunchIntentForPackage(contexto.packageName)
    val pendiente = intentApp?.let {
        PendingIntent.getActivity(contexto, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    @Suppress("DEPRECATION")
    val constructor = if (Build.VERSION.SDK_INT >= 26) {
        Notification.Builder(contexto, CANAL_AVISOS)
    } else {
        Notification.Builder(contexto)
    }

    val notificacion = constructor
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setContentIntent(pendiente)
        .setAutoCancel(true)
        .build()

    manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notificacion)
}

@Composable
actual fun rememberNotificador(): (String, String) -> Unit {
    val contexto = LocalContext.current.applicationContext
    return remember(contexto) {
        { titulo: String, mensaje: String -> mostrarNotificacion(contexto, titulo, mensaje) }
    }
}

@Composable
actual fun SolicitarPermisoNotificaciones() {
    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            lanzador.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
