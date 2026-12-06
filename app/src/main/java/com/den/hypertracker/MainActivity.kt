package com.den.hypertracker

import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.content.Context
import android.hardware.camera2.CameraManager
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.util.Log

class MainActivity : Activity() {
    private var torchOn = false
    private var cameraId: String? = null
    private var web: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val w = WebView(this)
            web = w
            w.setBackgroundColor(android.graphics.Color.WHITE)
            w.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            w.settings.javaScriptEnabled = true
            w.settings.domStorageEnabled = true
            w.settings.allowFileAccess = true
            w.settings.allowContentAccess = true
            w.webViewClient = object : WebViewClient() {
                override fun onReceivedError(view: WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceError) {
                    super.onReceivedError(view, request, error)
                    if (request.isForMainFrame) showFailure("خطا در بارگذاری صفحه: ${error.description}")
                }
            }
            w.webChromeClient = WebChromeClient()
            w.addJavascriptInterface(TorchBridge(this), "NativeTorch")
            setContentView(w)
            w.loadUrl("file:///android_asset/index.html")
        } catch (t: Throwable) {
            Log.e("HyperTracker", "Startup failure", t)
            showFailure("خطای راه‌اندازی برنامه\n${t.javaClass.simpleName}: ${t.message ?: "بدون جزئیات"}")
        }
    }

    private fun showFailure(message: String) {
        try {
            val tv = TextView(this)
            tv.text = message + "\n\nلطفاً از این صفحه عکس بفرستید."
            tv.textSize = 18f
            tv.setPadding(32, 48, 32, 48)
            tv.setTextColor(android.graphics.Color.BLACK)
            setContentView(tv)
        } catch (ignored: Throwable) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    inner class TorchBridge(private val context: Context) {
        @JavascriptInterface
        fun toggleTorch(): Boolean {
            return try {
                val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                if (cameraId == null) {
                    cameraId = manager.cameraIdList.firstOrNull { id ->
                        manager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    }
                }
                val id = cameraId ?: return false
                val next = !torchOn
                manager.setTorchMode(id, next)
                torchOn = next
                true
            } catch (e: Exception) {
                Log.w("HyperTracker", "Torch unavailable", e)
                false
            }
        }
    }

    override fun onBackPressed() {
        val w = web
        if (w != null && w.canGoBack()) w.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        try {
            web?.apply { stopLoading(); loadUrl("about:blank"); clearHistory(); removeAllViews(); destroy() }
        } catch (ignored: Exception) { }
        web = null
        super.onDestroy()
    }
}
