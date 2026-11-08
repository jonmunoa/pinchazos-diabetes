package com.jon.pinchazos.ui.informes

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Guarda un archivo de texto en la caché y abre el menú de compartir de Android (correo, nube, Archivos…). */
object CompartirArchivo {
    /** Tipos que aceptamos al importar un CSV; muchos gestores de archivos marcan los .csv de forma distinta. */
    val TIPOS_CSV = arrayOf(
        "text/csv",
        "text/comma-separated-values",
        "text/plain",
        "application/csv",
        "application/vnd.ms-excel",
        "application/octet-stream",
    )

    /** Abre el menú de compartir de Android con un texto (sin archivo). */
    fun compartirTexto(contexto: Context, texto: String, asunto: String, titulo: String) {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
            putExtra(Intent.EXTRA_SUBJECT, asunto)
        }
        contexto.startActivity(Intent.createChooser(envio, titulo))
    }

    suspend fun compartir(contexto: Context, nombre: String, tipo: String, contenido: String, asunto: String, titulo: String) {
        val archivo = withContext(Dispatchers.IO) {
            val carpeta = File(contexto.cacheDir, "exportes").apply { mkdirs() }
            File(carpeta, nombre).apply { writeText(contenido) }
        }
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", archivo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            this.type = tipo
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, asunto)
            clipData = ClipData.newRawUri(archivo.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        contexto.startActivity(Intent.createChooser(envio, titulo))
    }
}
