package com.den.hypertracker

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import android.hardware.camera2.CameraManager
import android.content.Context

class MainActivity : Activity() {
    private var torchOn = false
    private var cameraId: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(object {
            @android.webkit.JavascriptInterface fun toggleTorch(): Boolean {
                return try {
                    val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
                    if (cameraId == null) cameraId = cm.cameraIdList.firstOrNull { id -> cm.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
                    cameraId?.let { torchOn = !torchOn; cm.setTorchMode(it, torchOn); true } ?: false
                } catch (_: Exception) { false }
            }
        }, "NativeTorch")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }
}
