package com.moonsaver.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.moonsaver.app.BuildConfig
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tag: String,
    val version: String,
    val buildNumber: Int?,
    val notes: String,
    val apkUrl: String?,
    val sizeBytes: Long,
)

class NoReleaseException : Exception("no release")

/** Mise à jour à la demande depuis les Releases d'un dépôt GitHub public. */
object Updater {

    fun currentVersion(): String = BuildConfig.VERSION_NAME

    /** Interroge l'API GitHub (appel réseau : à lancer hors du thread principal). */
    fun latestRelease(repo: String): ReleaseInfo {
        val clean = repo.trim().removePrefix("https://github.com/").trim('/')
        val conn = URL("https://api.github.com/repos/$clean/releases/latest").openConnection() as HttpURLConnection
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "MoonSaver-Android")
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        try {
            val code = conn.responseCode
            if (code == 404) throw NoReleaseException()
            if (code !in 200..299) throw Exception("HTTP $code")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val tag = json.optString("tag_name")
            val name = json.optString("name")
            val assets = json.optJSONArray("assets")
            var url: String? = null
            var size = 0L
            if (assets != null) {
                for (k in 0 until assets.length()) {
                    val a = assets.getJSONObject(k)
                    if (a.optString("name").endsWith(".apk", ignoreCase = true)) {
                        url = a.optString("browser_download_url")
                        size = a.optLong("size")
                        break
                    }
                }
            }
            val build = Regex("build (\\d+)").find(name)?.groupValues?.get(1)?.toIntOrNull()
            return ReleaseInfo(
                tag = tag,
                version = tag.removePrefix("v"),
                buildNumber = build,
                notes = json.optString("body").take(1500),
                apkUrl = url,
                sizeBytes = size,
            )
        } finally {
            conn.disconnect()
        }
    }

    /** Vrai si la Release est plus récente que la version installée. */
    fun isNewer(r: ReleaseInfo): Boolean {
        r.buildNumber?.let { return it > BuildConfig.VERSION_CODE }
        val remote = parts(r.version)
        val local = parts(BuildConfig.VERSION_NAME)
        for (k in 0 until maxOf(remote.size, local.size)) {
            val a = remote.getOrElse(k) { 0 }
            val b = local.getOrElse(k) { 0 }
            if (a != b) return a > b
        }
        // même numéro : une version de développement installée est remplacée par la version publiée
        return BuildConfig.VERSION_NAME.contains("-dev")
    }

    private fun parts(v: String): List<Int> =
        v.substringBefore('-').split('.').mapNotNull { it.trim().toIntOrNull() }

    /** Télécharge l'APK dans le cache (appel réseau : hors du thread principal). */
    fun download(context: Context, url: String, onProgress: (Float) -> Unit): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val file = File(dir, "MoonSaver.apk")
        val conn = openFollowing(URL(url))
        try {
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) onProgress(done.toFloat() / total)
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        return file
    }

    private fun openFollowing(url: URL, depth: Int = 0): HttpURLConnection {
        val conn = url.openConnection() as HttpURLConnection
        conn.instanceFollowRedirects = false
        conn.setRequestProperty("User-Agent", "MoonSaver-Android")
        conn.connectTimeout = 20_000
        conn.readTimeout = 30_000
        val code = conn.responseCode
        if (code in 300..399) {
            val loc = conn.getHeaderField("Location")
            conn.disconnect()
            if (loc == null || depth >= 5) throw FileNotFoundException(url.toString())
            return openFollowing(URL(url, loc), depth + 1)
        }
        if (code !in 200..299) {
            conn.disconnect()
            throw Exception("HTTP $code")
        }
        return conn
    }

    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /** Ouvre l'installateur Android sur l'APK téléchargé. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
