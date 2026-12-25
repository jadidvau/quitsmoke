package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class AppUpdater(private val context: Context) {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val api: GitHubApiService = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory.create(
                Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            )
        )
        .build()
        .create(GitHubApiService::class.java)

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    suspend fun checkForUpdates(isManual: Boolean): Result<AvailableUpdate?> = withContext(Dispatchers.IO) {
        if (isManual) {
            _state.value = UpdateUiState.Checking
        }
        runCatching {
            val release = api.getLatestRelease(BuildConfig.GITHUB_OWNER, BuildConfig.GITHUB_REPO)
            if (release.draft || release.prerelease) {
                if (isManual) _state.value = UpdateUiState.UpToDate
                return@runCatching null
            }

            val remoteVersion = normalizeVersion(release.tagName)
            val currentVersion = normalizeVersion(BuildConfig.VERSION_NAME)

            val apkAsset = release.assets.firstOrNull { asset ->
                asset.name.endsWith(".apk", ignoreCase = true)
            }

            if (apkAsset != null && isNewerVersion(remoteVersion, currentVersion)) {
                val update = AvailableUpdate(
                    newVersion = remoteVersion,
                    currentVersion = currentVersion,
                    releaseTitle = release.name?.takeIf { it.isNotBlank() } ?: "QuitSmoke v$remoteVersion",
                    releaseNotes = release.body?.trim()?.takeIf { it.isNotBlank() }
                        ?: "Bug fixes and stability improvements.",
                    apkUrl = apkAsset.browserDownloadUrl,
                    apkFileName = sanitizeFileName(apkAsset.name),
                    fileSizeBytes = apkAsset.sizeBytes
                )
                _state.value = UpdateUiState.UpdateAvailable(update)
                update
            } else {
                if (isManual) _state.value = UpdateUiState.UpToDate
                null
            }
        }.onFailure { error ->
            if (isManual) {
                val msg = if (error.message?.contains("404") == true) {
                    "No published GitHub releases yet at ${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}."
                } else {
                    "Could not check for updates. Check your internet connection."
                }
                _state.value = UpdateUiState.Error(msg)
            }
        }
    }

    suspend fun downloadAndInstall(update: AvailableUpdate) = withContext(Dispatchers.IO) {
        try {
            if (!update.apkUrl.startsWith("https://")) {
                _state.value = UpdateUiState.Error("Blocked insecure update URL.")
                return@withContext
            }

            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            // Clean previous APKs
            updatesDir.listFiles()?.forEach { it.delete() }

            val targetFile = File(updatesDir, update.apkFileName)
            _state.value = UpdateUiState.Downloading(
                update = update,
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = update.fileSizeBytes
            )

            val request = Request.Builder().url(update.apkUrl).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    _state.value = UpdateUiState.Error("Download failed (HTTP ${response.code}).")
                    return@withContext
                }
                val body = response.body ?: run {
                    _state.value = UpdateUiState.Error("Empty download response.")
                    return@withContext
                }
                val total = if (body.contentLength() > 0L) body.contentLength() else update.fileSizeBytes
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                var lastEmitPercent = -1

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (total > 0L) {
                                ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                            } else 0
                            if (pct != lastEmitPercent) {
                                lastEmitPercent = pct
                                _state.value = UpdateUiState.Downloading(
                                    update = update,
                                    progressPercent = pct,
                                    bytesDownloaded = downloaded,
                                    totalBytes = total
                                )
                            }
                        }
                        output.flush()
                    }
                }
            }

            withContext(Dispatchers.Main) {
                launchInstaller(update, targetFile)
            }
        } catch (e: Exception) {
            _state.value = UpdateUiState.Error(
                message = "Download interrupted. If updating over a differently signed build, ensure the same release keystore is used.",
                isSignatureHint = true
            )
        }
    }

    fun launchInstaller(update: AvailableUpdate, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            _state.value = UpdateUiState.NeedsInstallPermission(update, apkFile.absolutePath)
            return
        }

        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            _state.value = UpdateUiState.ReadyToInstall(update, apkFile.absolutePath)
        } catch (e: Exception) {
            _state.value = UpdateUiState.Error(
                message = "Could not open installer. If Android reports a signature conflict, uninstall the debug APK once and install the release build signed with the same keystore.",
                isSignatureHint = true
            )
        }
    }

    fun openUnknownSourcesSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun retryInstallIfPermitted() {
        val current = _state.value
        if (current is UpdateUiState.NeedsInstallPermission) {
            launchInstaller(current.update, File(current.filePath))
        } else if (current is UpdateUiState.ReadyToInstall) {
            launchInstaller(current.update, File(current.filePath))
        }
    }

    fun dismiss() {
        _state.value = UpdateUiState.Idle
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return if (cleaned.endsWith(".apk", ignoreCase = true)) cleaned else "$cleaned.apk"
    }

    companion object {
        const val AUTO_CHECK_INTERVAL_MILLIS = 6 * 60 * 60 * 1000L // 6 hours

        fun normalizeVersion(version: String): String {
            return version.trim().removePrefix("v").removePrefix("V")
        }

        fun isNewerVersion(remote: String, current: String): Boolean {
            val rParts = remote.split(".", "-", "+").mapNotNull { it.toIntOrNull() }
            val cParts = current.split(".", "-", "+").mapNotNull { it.toIntOrNull() }
            val max = maxOf(rParts.size, cParts.size)
            for (i in 0 until max) {
                val r = rParts.getOrElse(i) { 0 }
                val c = cParts.getOrElse(i) { 0 }
                if (r != c) return r > c
            }
            return false
        }
    }
}
