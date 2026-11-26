package com.jaafersabah.tarjomaniran.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.jaafersabah.tarjomaniran.BuildConfig
import com.jaafersabah.tarjomaniran.model.ChangelogVersion
import com.jaafersabah.tarjomaniran.model.ReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class GitHubUpdater(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    fun loadBundledChangelog(): List<ChangelogVersion> {
        val text = runCatching {
            context.assets.open("CHANGELOG.md").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
        return parseMarkdownChangelog(text)
    }

    fun parseMarkdownChangelog(markdown: String): List<ChangelogVersion> {
        val versions = mutableListOf<ChangelogVersion>()
        var currentVer = ""
        var currentDate = ""
        var currentNotes = mutableListOf<String>()

        fun flush() {
            if (currentVer.isNotBlank() && currentNotes.isNotEmpty()) {
                versions += ChangelogVersion(currentVer, currentDate, currentNotes.toList())
            }
        }

        for (rawLine in markdown.lines()) {
            val line = rawLine.trim()
            if (line.startsWith("## ")) {
                flush()
                val header = line.removePrefix("## ").trim()
                val parts = header.split(Regex("\\s*[—–-]\\s*"), limit = 2)
                currentVer = parts.getOrNull(0)?.removePrefix("v")?.trim().orEmpty()
                currentDate = parts.getOrNull(1)?.trim().orEmpty()
                currentNotes = mutableListOf()
            } else if (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ")) {
                val bullet = line.drop(2).trim()
                if (bullet.isNotEmpty()) currentNotes += bullet
            }
        }
        flush()
        return versions
    }

    data class RemoteCheckResult(
        val latestRelease: ReleaseInfo?,
        val isNewerAvailable: Boolean,
        val mergedChangelog: List<ChangelogVersion>,
    )

    suspend fun checkGitHubReleases(): RemoteCheckResult = withContext(Dispatchers.IO) {
        val bundled = loadBundledChangelog()
        val apiUrl = "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases"
        val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "TarjomanIranPro/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code == 404) {
                return@withContext RemoteCheckResult(null, false, bundled)
            }
            if (code !in 200..299) {
                error("تعذر الاتصال بـ GitHub (رمز $code)")
            }
            val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = json.parseToJsonElement(raw) as? JsonArray ?: return@withContext RemoteCheckResult(null, false, bundled)

            val releases = arr.mapNotNull { elem ->
                val obj = elem.jsonObject
                val draft = obj["draft"]?.jsonPrimitive?.contentOrNull == "true"
                if (draft) return@mapNotNull null
                val tag = obj["tag_name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val ver = tag.removePrefix("v").removePrefix("V").trim()
                val published = obj["published_at"]?.jsonPrimitive?.contentOrNull?.take(10).orEmpty()
                val body = obj["body"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val htmlUrl = obj["html_url"]?.jsonPrimitive?.contentOrNull
                    ?: "https://github.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases"

                val assets = obj["assets"]?.jsonArray.orEmpty()
                val apkAsset = assets.firstOrNull { asset ->
                    val name = asset.jsonObject["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    name.endsWith(".apk", ignoreCase = true)
                }?.jsonObject

                val apkUrl = apkAsset?.get("browser_download_url")?.jsonPrimitive?.contentOrNull
                val apkSize = apkAsset?.get("size")?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 0L

                val notes = extractReleaseBullets(body)
                ReleaseInfo(
                    versionName = ver,
                    tagName = tag,
                    publishedAt = published,
                    notes = notes.ifEmpty { listOf("تحسينات في السرعة والأداء") },
                    apkDownloadUrl = apkUrl,
                    htmlUrl = htmlUrl,
                    apkSizeBytes = apkSize,
                )
            }

            val latest = releases.firstOrNull()
            val isNewer = latest != null && compareSemver(latest.versionName, BuildConfig.VERSION_NAME) > 0

            // Merge remote release notes with bundled changelog so "ما الجديد" always shows every version!
            val byVersion = linkedMapOf<String, ChangelogVersion>()
            for (r in releases) {
                byVersion[r.versionName] = ChangelogVersion(r.versionName, r.publishedAt, r.notes)
            }
            for (b in bundled) {
                if (b.version !in byVersion) {
                    byVersion[b.version] = b
                }
            }

            RemoteCheckResult(
                latestRelease = latest,
                isNewerAvailable = isNewer,
                mergedChangelog = byVersion.values.toList(),
            )
        } finally {
            conn.disconnect()
        }
    }

    private fun extractReleaseBullets(body: String): List<String> {
        val bullets = body.lines().mapNotNull { raw ->
            val l = raw.trim()
            when {
                l.startsWith("- ") || l.startsWith("* ") || l.startsWith("• ") -> l.drop(2).trim()
                l.isNotBlank() && !l.startsWith("#") -> l
                else -> null
            }
        }
        return bullets.take(12)
    }

    suspend fun downloadReleaseApk(
        release: ReleaseInfo,
        onProgress: (Int) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val url = release.apkDownloadUrl ?: error("لا يوجد ملف APK مرفق بهذا الإصدار في GitHub")
        val dir = File(context.cacheDir, "updates").apply {
            mkdirs()
            listFiles()?.forEach { it.delete() }
        }
        val targetFile = File(dir, "TarjomanIranPro-${release.versionName}.apk")

        var currentUrl = url
        var redirects = 0
        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 20000
                setRequestProperty("User-Agent", "TarjomanIranPro/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location") ?: error("Redirect missing Location")
                conn.disconnect()
                currentUrl = loc
                redirects++
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                error("فشل تحميل التحديث (رمز $code)")
            }
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSizeBytes
            conn.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReported = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) {
                            val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                            if (pct != lastReported) {
                                lastReported = pct
                                onProgress(pct)
                            }
                        }
                    }
                }
            }
            conn.disconnect()
            onProgress(100)
            return@withContext targetFile
        }
        error("عدد إعادة التوجيه كبير جداً")
    }

    fun installApk(apkFile: File): Boolean {
        if (!apkFile.isFile) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(settingsIntent)
                return false
            }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(installIntent)
        return true
    }

    companion object {
        fun compareSemver(a: String, b: String): Int {
            val pa = a.removePrefix("v").split('.', '-').mapNotNull { it.toIntOrNull() }
            val pb = b.removePrefix("v").split('.', '-').mapNotNull { it.toIntOrNull() }
            val max = maxOf(pa.size, pb.size)
            for (i in 0 until max) {
                val xa = pa.getOrElse(i) { 0 }
                val xb = pb.getOrElse(i) { 0 }
                if (xa != xb) return xa.compareTo(xb)
            }
            return 0
        }
    }
}
