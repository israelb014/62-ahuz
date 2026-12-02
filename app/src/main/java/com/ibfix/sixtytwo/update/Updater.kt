package com.ibfix.sixtytwo.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.ibfix.sixtytwo.BuildConfig
import com.ibfix.sixtytwo.domain.Versions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val version: String, val url: String)

/** אותו מנגנון כמו ב-mesiba: בדיקה מול GitHub Releases, הורדה והתקנה מתוך האפליקציה */
object Updater {
    const val REPO = "israelb014/62-ahuz"
    const val APK_NAME = "62-ahuz.apk"
    private const val APK_MIME = "application/vnd.android.package-archive"

    val currentVersion: String get() = BuildConfig.VERSION_NAME

    /** מחזיר null אם אין גרסה חדשה. זורק שגיאה אם אין רשת. */
    suspend fun check(): UpdateInfo? = withContext(Dispatchers.IO) {
        val conn = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            val code = conn.responseCode
            if (code == 404) return@withContext null
            if (code !in 200..299) throw Exception("HTTP $code")
            val rel = JSONObject(conn.inputStream.bufferedReader().readText())
            val version = rel.optString("tag_name").removePrefix("v")
            val assets = rel.optJSONArray("assets")
            var url: String? = null
            if (assets != null) for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.optString("name").endsWith(".apk")) { url = a.optString("browser_download_url"); break }
            }
            if (version.isEmpty() || url == null) null
            else if (Versions.isNewer(version, currentVersion)) UpdateInfo(version, url) else null
        } finally {
            conn.disconnect()
        }
    }

    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** מוריד את ה-APK ופותח את מסך ההתקנה של המערכת */
    suspend fun downloadAndInstall(context: Context, info: UpdateInfo, progress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        require(info.url.startsWith("https://")) { "כתובת לא תקינה" }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val file = File(dir, APK_NAME)
        val conn = URL(info.url).openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects = true
            conn.connectTimeout = 20000
            conn.readTimeout = 30000
            conn.setRequestProperty("Accept", "application/octet-stream")
            val code = conn.responseCode
            if (code !in 200..299) throw Exception("HTTP $code")
            val total = conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) progress(done.toFloat() / total)
                    }
                }
            }
            if (total > 0 && done != total) throw Exception("incomplete download")
        } finally {
            conn.disconnect()
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, APK_MIME)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
