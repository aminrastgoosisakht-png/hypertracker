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
import android.widget.Toast

class MainActivity : Activity() {
    private var torchOn = false
    private var cameraId: String? = null
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            web = WebView(this)
            web.setBackgroundColor(android.graphics.Color.WHITE)
            web.settings.javaScriptEnabled = true
            web.settings.domStorageEnabled = true
            web.settings.allowFileAccess = true
            web.settings.allowContentAccess = true
            web.webViewClient = WebViewClient()
            web.webChromeClient = WebChromeClient()
            web.addJavascriptInterface(TorchBridge(this), "NativeTorch")
            setContentView(web)
            web.loadUrl("file:///android_asset/index.html")
        } catch (e: Exception) {
            Toast.makeText(this, "خطا در راه‌اندازی: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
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
                torchOn = !torchOn
                manager.setTorchMode(id, torchOn)
                true
            } catch (_: Exception) { false }
        }
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}