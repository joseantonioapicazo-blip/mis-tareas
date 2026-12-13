package com.mistareas.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity

/**
 * La app es una ventana a la página web de Couple Missions.
 * Las tareas y los cambios de la lista viven en la página, así que
 * se actualizan sin instalar otro APK.
 */
class MainActivity : ComponentActivity() {

    private lateinit var vista: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vista = WebView(this)
        vista.setBackgroundColor(Color.parseColor("#FDFBFA"))
        vista.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = true
            useWideViewPort = true
            loadWithOverviewMode = false
        }

        vista.addJavascriptInterface(PuenteWeb(), "PuenteApp")

        vista.webViewClient = object : WebViewClient() {
            override fun onReceivedError(
                vista: WebView,
                peticion: WebResourceRequest,
                error: WebResourceError
            ) {
                if (peticion.isForMainFrame) mostrarError()
            }

            @Deprecated("Para Android 5 y anteriores")
            override fun onReceivedError(
                vista: WebView,
                codigo: Int,
                descripcion: String,
                url: String
            ) {
                mostrarError()
            }
        }

        setContentView(
            vista,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        abrirPagina()
    }

    private fun abrirPagina() {
        vista.loadUrl(URL_APP)
    }

    /** Pantalla simple cuando no hay internet. */
    private fun mostrarError() {
        val pagina = """
            <!DOCTYPE html>
            <html lang="es"><head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
              body { margin:0; min-height:100vh; display:flex; flex-direction:column;
                     align-items:center; justify-content:center; gap:18px; padding:24px;
                     background:#FDFBFA; color:#1C1B1F; text-align:center;
                     font-family:-apple-system,Roboto,system-ui,sans-serif; font-size:17px; }
              p { margin:0; }
              button { font:inherit; font-weight:600; padding:14px 28px; border:0;
                       border-radius:10px; background:#1F6F5C; color:#fff; }
            </style>
            </head><body>
              <p><b>No pude cargar tus tareas.</b></p>
              <p>Revisa tu conexión a internet y vuelve a intentarlo.</p>
              <button onclick="PuenteApp.reintentar()">Reintentar</button>
            </body></html>
        """.trimIndent()
        vista.loadDataWithBaseURL(null, pagina, "text/html", "utf-8", null)
    }

    /** Botón "Reintentar" de la pantalla sin internet. */
    private inner class PuenteWeb {
        @JavascriptInterface
        fun reintentar() {
            runOnUiThread { abrirPagina() }
        }
    }

    override fun onBackPressed() {
        if (::vista.isInitialized && vista.canGoBack()) {
            vista.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    override fun onPause() {
        if (::vista.isInitialized) vista.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::vista.isInitialized) vista.onResume()
    }

    companion object {
        /** Página web de la app. Aquí se cambia la lista y su diseño. */
        const val URL_APP = "https://joseantonioapicazo-blip.github.io/couple-missions-descarga/app/"
    }
}
