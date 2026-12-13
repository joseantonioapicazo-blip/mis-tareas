package com.mistareas.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1F6F5C),
                    secondary = Color(0xFF3E6F63)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaTareas()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTareas() {
    val contexto = LocalContext.current
    val almacen = remember { AlmacenTareas(contexto) }
    val tareas = remember {
        mutableStateListOf<Tarea>().also { lista -> lista.addAll(almacen.cargar()) }
    }

    var texto by remember { mutableStateOf("") }
    var comprobando by remember { mutableStateOf(false) }
    var actualizacion by remember { mutableStateOf<Actualizacion?>(null) }
    var descargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    val alcance = rememberCoroutineScope()
    val barraMensajes = remember { SnackbarHostState() }

    fun guardar() {
        almacen.guardar(tareas.toList())
    }

    fun comprobar(avisarSiNoHay: Boolean) {
        if (comprobando) return
        comprobando = true
        alcance.launch {
            val encontrada = Actualizador.buscar()
            comprobando = false
            when {
                encontrada != null &&
                    Actualizador.esMasNueva(encontrada.version, BuildConfig.VERSION_NAME) -> {
                    actualizacion = encontrada
                }
                avisarSiNoHay && encontrada == null -> {
                    mensaje = "No pude consultar GitHub. Revisa tu conexión."
                }
                avisarSiNoHay -> {
                    mensaje = "Ya tienes la última versión (${BuildConfig.VERSION_NAME})."
                }
            }
        }
    }

    fun descargarEInstalar(nueva: Actualizacion, contextoApp: Context) {
        val idDescarga = Descargas.iniciar(contextoApp, nueva)
        if (idDescarga == null) {
            mensaje = "No pude iniciar la descarga."
            return
        }
        descargando = true
        alcance.launch {
            mensaje = "Descargando la versión ${nueva.version}…"
            val archivo = Descargas.esperar(contextoApp, idDescarga, nueva.version)
            descargando = false
            if (archivo == null) {
                mensaje = "La descarga falló. Inténtalo otra vez."
                return@launch
            }
            try {
                val uri = FileProvider.getUriForFile(
                    contextoApp,
                    "${contextoApp.packageName}.archivos",
                    archivo
                )
                val intento = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                contextoApp.startActivity(intento)
                mensaje = "Confirma la instalación en la pantalla siguiente."
            } catch (e: Exception) {
                mensaje = "Abre la notificación de descarga para instalar."
            }
        }
    }

    LaunchedEffect(Unit) {
        comprobar(false)
    }

    LaunchedEffect(mensaje) {
        val textoMensaje = mensaje ?: return@LaunchedEffect
        mensaje = null
        barraMensajes.showSnackbar(textoMensaje)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Couple Missions") },
                actions = {
                    if (comprobando) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = { comprobar(true) }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Buscar actualización")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(barraMensajes) }
    ) { relleno ->
        Column(
            modifier = Modifier
                .padding(relleno)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    label = { Text("Nueva tarea") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val limpio = texto.trim()
                        if (limpio.isNotEmpty()) {
                            val nuevoId = (tareas.maxOfOrNull { it.id } ?: 0L) + 1
                            tareas.add(Tarea(nuevoId, limpio, false))
                            texto = ""
                            guardar()
                        }
                    },
                    enabled = texto.isNotBlank()
                ) {
                    Text("Añadir")
                }
            }

            Spacer(Modifier.height(12.dp))

            if (tareas.isEmpty()) {
                Text(
                    text = "No tienes tareas. Escribe una arriba y pulsa Añadir.",
                    modifier = Modifier.padding(top = 24.dp)
                )
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(tareas, key = { it.id }) { tarea ->
                    FilaTarea(
                        tarea = tarea,
                        alCambiar = {
                            val indice = tareas.indexOfFirst { it.id == tarea.id }
                            if (indice >= 0) {
                                tareas[indice] = tareas[indice].copy(hecha = !tareas[indice].hecha)
                                guardar()
                            }
                        },
                        alBorrar = {
                            tareas.removeAll { it.id == tarea.id }
                            guardar()
                        }
                    )
                }
            }
        }
    }

    val nueva = actualizacion
    if (nueva != null) {
        AlertDialog(
            onDismissRequest = { if (!descargando) actualizacion = null },
            title = { Text("Versión ${nueva.version} disponible") },
            text = {
                Column {
                    Text("Tienes la versión ${BuildConfig.VERSION_NAME}.")
                    if (nueva.notas.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = nueva.notas,
                            modifier = Modifier
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState()),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { descargarEInstalar(nueva, contexto) },
                    enabled = !descargando
                ) {
                    Text(if (descargando) "Descargando…" else "Actualizar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { actualizacion = null },
                    enabled = !descargando
                ) {
                    Text("Ahora no")
                }
            }
        )
    }
}

@Composable
private fun FilaTarea(
    tarea: Tarea,
    alCambiar: () -> Unit,
    alBorrar: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { alCambiar() }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Checkbox(checked = tarea.hecha, onCheckedChange = { alCambiar() })
            Text(
                text = tarea.texto,
                modifier = Modifier.weight(1f),
                textDecoration = if (tarea.hecha) TextDecoration.LineThrough else null,
                color = if (tarea.hecha) Color(0xFF888888) else Color.Unspecified
            )
            IconButton(onClick = alBorrar) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar tarea")
            }
        }
        HorizontalDivider()
    }
}
