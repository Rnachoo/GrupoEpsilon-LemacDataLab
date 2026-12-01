package com.example.lemacdatalab.native

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.lemacdatalab.model.ContenidoEducativo
import java.io.File

// abre la hoja nativa de Android para enviar la lectura a notas, mensajería o correo
fun compartirLecturaDiaria(context: Context, contenido: ContenidoEducativo) {
    val textoFormateado = buildString {
        appendLine("📖 Lectura del Día (${contenido.ambito}) - Lemac DataLab")
        appendLine()
        appendLine("«${contenido.titulo}»")
        appendLine(contenido.extracto)
        appendLine()
        append("Fuente: ${contenido.fuente}")
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, contenido.titulo)
        putExtra(Intent.EXTRA_TEXT, textoFormateado)
    }
    val shareChooser = Intent.createChooser(sendIntent, "Guardar o compartir lectura diaria")
    context.startActivity(shareChooser)

}

// guarda el CSV como archivo y abre la hoja nativa de Android para compartirlo
fun compartirRegistrosCsv(context: Context, csv: String) {
    val carpeta = File(context.cacheDir, "exportaciones").apply { mkdirs() }
    carpeta.listFiles()?.forEach { it.delete() }

    val archivo = File(carpeta, "mis_registros_lemac.csv")
    archivo.writeText("\uFEFF$csv", Charsets.UTF_8)

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Mis registros - Lemac DataLab")
        putExtra(Intent.EXTRA_STREAM, uri)
        // El permiso de lectura debe viajar también por el selector
        clipData = ClipData.newRawUri("Mis registros", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Exportar mis registros"))
}