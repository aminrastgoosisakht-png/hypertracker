# HyperTracker

Offline-first Android product locator prototype. Includes a small sample catalog, local search, aisle/shelf location, manual barcode entry fallback, and flashlight control where supported.

## Build

GitHub Actions builds a debug APK on push to `main` and allows manual runs. The APK is uploaded as an artifact named `HyperTracker-debug-apk`.

This is a prototype; barcode camera scanning support depends on device/browser capabilities and manual entry is available as fallback.
