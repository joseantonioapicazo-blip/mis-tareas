package com.mistareas.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.delay
import java.io.File

/** Descarga el APK de la nueva versión desde GitHub. */
object Descargas {

    private fun nombreArchivo(version: String) = "mis-tareas-$version.apk"

    fun iniciar(contexto: Context, actualizacion: Actualizacion): Long? {
        val pedido = DownloadManager.Request(Uri.parse(actualizacion.apkUrl))
            .setTitle("Mis Tareas ${actualizacion.version}")
            .setDescription("Descargando la actualización")
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(
                contexto,
                Environment.DIRECTORY_DOWNLOADS,
                nombreArchivo(actualizacion.version)
            )

        val gestor = contexto.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        return try {
            gestor.enqueue(pedido)
        } catch (e: Exception) {
            null
        }
    }

    /** Espera a que termine la descarga. Devuelve el archivo, o null si falla. */
    suspend fun esperar(contexto: Context, idDescarga: Long, version: String): File? {
        val gestor = contexto.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        repeat(600) {
            val cursor = gestor.query(DownloadManager.Query().setFilterById(idDescarga))
            if (cursor != null) {
                cursor.use {
                    if (it.moveToFirst()) {
                        val estado = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                        if (estado == DownloadManager.STATUS_SUCCESSFUL) {
                            val carpeta = contexto.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                            val archivo = carpeta?.let { dir -> File(dir, nombreArchivo(version)) }
                            return if (archivo != null && archivo.exists()) archivo else null
                        }
                        if (estado == DownloadManager.STATUS_FAILED) return null
                    }
                }
            }
            delay(1000)
        }
        return null
    }
}
