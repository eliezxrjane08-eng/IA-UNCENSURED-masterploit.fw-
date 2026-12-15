package fw.masterploit.localai

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private lateinit var web: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "AndroidAI")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    inner class Bridge {
        @JavascriptInterface fun chat(model: String, history: String): String {
            return try {
                val body = JSONObject().put("model", model.ifBlank { "gemma4:e2b" })
                    .put("messages", JSONArray(history)).put("stream", false)
                val conn = (URL("http://127.0.0.1:11434/api/chat").openConnection() as HttpURLConnection)
                conn.requestMethod = "POST"
                conn.connectTimeout = 8000
                conn.readTimeout = 600000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val result = stream.bufferedReader().use { it.readText() }
                conn.disconnect()
                val json = JSONObject(result)
                JSONObject().put("ok", true)
                    .put("reply", json.optJSONObject("message")?.optString("content", "") ?: "")
                    .toString()
            } catch (e: Exception) {
                JSONObject().put("ok", false)
                    .put("error", "No se pudo conectar con Ollama en 127.0.0.1:11434. Comprueba que Ollama esté activo. " + (e.message ?: ""))
                    .toString()
            }
        }
    }
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
