package com.example.updates

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class HttpApkDownloader(context: Context) : UpdateDownloader {
    private val updatesDir = File(context.applicationContext.cacheDir, UPDATES_DIR)

    override suspend fun download(
        url: String,
        version: String,
        onProgress: (Float?) -> Unit
    ): File = withContext(Dispatchers.IO) {
        require(url.startsWith("https://github.com/shankumar7/Lumen-Slide/releases/download/")) {
            "Refusing to download an update from outside the Lumen Slide releases"
        }
        updatesDir.mkdirs()
        val target = File(updatesDir, "LumenSlide-$version.apk")
        val partial = File(updatesDir, "LumenSlide-$version.apk.part")
        // A finished download is only ever renamed into place, so an existing target is complete:
        // a background download on Wi-Fi earlier means the update is ready without fetching again.
        if (target.isFile && target.length() > 0) {
            onProgress(1f)
            return@withContext target
        }
        // Only one downloaded update is kept around.
        updatesDir.listFiles()?.forEach { it.delete() }

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Lumen-Slide-Android")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Download failed with HTTP $code")
            val total = connection.contentLengthLong.takeIf { it > 0 }
            onProgress(if (total != null) 0f else null)
            connection.inputStream.use { input ->
                partial.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var copied = 0L
                    var lastReported = -1
                    while (true) {
                        ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total != null) {
                            val percent = (copied * 100 / total).toInt()
                            if (percent != lastReported) {
                                lastReported = percent
                                onProgress(copied.toFloat() / total)
                            }
                        }
                    }
                }
            }
            if (!partial.renameTo(target)) throw IOException("Could not save the downloaded update")
            target
        } catch (error: Throwable) {
            partial.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        const val UPDATES_DIR = "updates"
    }
}

object ApkInstaller {
    enum class Outcome { STARTED, NEEDS_PERMISSION, FAILED }

    /**
     * Hands a downloaded APK to Android's package installer. On Android 8+ the player must first
     * allow installs from Lumen Slide; when that is missing, this opens the matching settings
     * page and returns [Outcome.NEEDS_PERMISSION] so the UI can ask them to tap Install again.
     */
    fun install(context: Context, apk: File): Outcome {
        if (!apk.exists()) return Outcome.FAILED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settings = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return try {
                context.startActivity(settings)
                Outcome.NEEDS_PERMISSION
            } catch (_: ActivityNotFoundException) {
                Outcome.FAILED
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            Outcome.STARTED
        } catch (_: ActivityNotFoundException) {
            Outcome.FAILED
        }
    }
}
