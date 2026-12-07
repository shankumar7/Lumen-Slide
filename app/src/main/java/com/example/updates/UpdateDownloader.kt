package com.example.updates

import java.io.File

/** Downloads a release APK. Kept behind an interface so the ViewModel stays testable. */
fun interface UpdateDownloader {
    suspend fun download(url: String, version: String, onProgress: (Float?) -> Unit): File
}
