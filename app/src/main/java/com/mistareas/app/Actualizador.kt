package com.mistareas.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Datos de una versión nueva publicada en GitHub. */
data class Actualizacion(
    val version: String,
    val notas: String,
    val apkUrl: String
)

/** Busca en GitHub si hay una versión nueva de la app. */
object Actualizador {

    private fun urlApi(): String =
        "https://api.github.com/repos/${BuildConfig.REPO_OWNER}/${BuildConfig.REPO_NAME}/releases/latest"

    suspend fun buscar(): Actualizacion? = withContext(Dispatchers.IO) {
        var conexion: HttpURLConnection? = null
        try {
            conexion = (URL(urlApi()).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MisTareas-Android")
            }
            if (conexion.responseCode != 200) return@withContext null

            val cuerpo = conexion.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(cuerpo)

            val version = json.optString("tag_name").removePrefix("v").trim()
            val notas = json.optString("body").trim()

            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apk: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apk = asset.optString("browser_download_url")
                    break
                }
            }
            if (version.isBlank() || apk.isNullOrBlank()) null else Actualizacion(version, notas, apk)
        } catch (e: Exception) {
            null
        } finally {
            conexion?.disconnect()
        }
    }

    /** Compara dos versiones como 1.2.3. Devuelve true si la remota es más nueva. */
    fun esMasNueva(remota: String, actual: String): Boolean {
        fun partes(texto: String): List<Int> =
            texto.trim().removePrefix("v").split(".", "-", "+", " ")
                .map { trozo -> trozo.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

        val nueva = partes(remota)
        val vieja = partes(actual)
        for (i in 0 until maxOf(nueva.size, vieja.size)) {
            val a = nueva.getOrElse(i) { 0 }
            val b = vieja.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }
}
