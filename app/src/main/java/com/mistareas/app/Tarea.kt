package com.mistareas.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Una tarea de la lista. */
data class Tarea(
    val id: Long,
    val texto: String,
    val hecha: Boolean
)

/** Guarda y lee la lista de tareas en el teléfono. */
class AlmacenTareas(contexto: Context) {

    private val preferencias = contexto.getSharedPreferences("tareas", Context.MODE_PRIVATE)

    fun cargar(): List<Tarea> {
        return try {
            val crudo = preferencias.getString("lista", null) ?: return emptyList()
            val arreglo = JSONArray(crudo)
            (0 until arreglo.length()).map { i ->
                val objeto = arreglo.getJSONObject(i)
                Tarea(
                    id = objeto.optLong("id", i.toLong()),
                    texto = objeto.optString("texto"),
                    hecha = objeto.optBoolean("hecha", false)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun guardar(tareas: List<Tarea>) {
        val arreglo = JSONArray()
        tareas.forEach { tarea ->
            arreglo.put(
                JSONObject()
                    .put("id", tarea.id)
                    .put("texto", tarea.texto)
                    .put("hecha", tarea.hecha)
            )
        }
        preferencias.edit().putString("lista", arreglo.toString()).apply()
    }
}
