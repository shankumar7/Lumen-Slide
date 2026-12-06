package com.example.updates

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface ReleaseCheckResult {
    data class UpdateAvailable(
        val version: String,
        val releaseUrl: String,
        val releaseNotes: String?
    ) : ReleaseCheckResult

    data class UpToDate(val latestVersion: String) : ReleaseCheckResult
}

class GitHubReleaseUpdateChecker {
    suspend fun check(currentVersion: String): ReleaseCheckResult = withContext(Dispatchers.IO) {
        val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Lumen-Slide-Android")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }

        try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IllegalStateException("GitHub returned HTTP $responseCode")
            }

            val release = connection.inputStream.bufferedReader().use { reader ->
                JSONObject(reader.readText())
            }
            val latestTag = release.optString("tag_name").trim()
            val releaseUrl = release.optString("html_url").trim()
            if (latestTag.isEmpty() || releaseUrl.isEmpty()) {
                throw IllegalStateException("The latest release has no version or URL")
            }

            val latestVersion = latestTag.removePrefix("v").removePrefix("V")
            if (!isNumericVersion(latestVersion) || !isNumericVersion(currentVersion)) {
                throw IllegalStateException("Release versions must use numeric tags such as v1.2.0")
            }
            if (!releaseUrl.startsWith(RELEASE_PAGE_PREFIX)) {
                throw IllegalStateException("The release URL is outside the Lumen Slide repository")
            }
            if (compareVersions(latestVersion, currentVersion) > 0) {
                ReleaseCheckResult.UpdateAvailable(
                    version = latestVersion,
                    releaseUrl = releaseUrl,
                    releaseNotes = release.optString("body").takeIf(String::isNotBlank)
                )
            } else {
                ReleaseCheckResult.UpToDate(latestVersion)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun compareVersions(left: String, right: String): Int {
        val leftParts = versionParts(left)
        val rightParts = versionParts(right)
        for (index in 0 until maxOf(leftParts.size, rightParts.size)) {
            val comparison = (leftParts.getOrElse(index) { 0 })
                .compareTo(rightParts.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }
        return 0
    }

    private fun versionParts(version: String): List<Int> = version
        .substringBefore('-')
        .substringBefore('+')
        .split('.')
        .map { part -> part.toIntOrNull() ?: 0 }

    private fun isNumericVersion(version: String): Boolean =
        version.matches(Regex("\\d+(\\.\\d+)*"))

    private companion object {
        const val LATEST_RELEASE_API =
            "https://api.github.com/repos/shankumar7/Lumen-Slide/releases/latest"
        const val RELEASE_PAGE_PREFIX =
            "https://github.com/shankumar7/Lumen-Slide/releases/tag/"
    }
}
