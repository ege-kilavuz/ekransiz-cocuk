package com.ekransizcocuk.ui.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.ekransizcocuk.BuildConfig
import com.ekransizcocuk.data.AppUpdate
import com.ekransizcocuk.data.RemoteCatalogClient
import com.ekransizcocuk.data.RemoteFetch
import com.ekransizcocuk.data.UpdateDownloader
import com.ekransizcocuk.data.UpdateInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File

/** Uygulama içi güncelleme ekranının durumu. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateState
    data class Ready(val info: UpdateInfo, val apk: File) : UpdateState
    data class Failed(val message: String, val info: UpdateInfo? = null) : UpdateState
}

/**
 * Uygulama içi otomatik güncelleme:
 *
 *  1. Açılışta günde en fazla iki kez, GitHub'daki en son sürümü sessizce denetler.
 *  2. Daha yeni sürüm varsa (ve kullanıcı o sürümü "şimdi değil" diye kapatmadıysa) pencere açar.
 *  3. "İndir ve kur" → APK indirilir, SHA-256 doğrulanır.
 *  4. Android'in paket yükleyicisi açılır (bilinmeyen kaynak izni yoksa ayarlara yönlendirir).
 *
 * Ağ çağrısı testlerde değiştirilebilir; sürüm bilgisi varsayılan olarak BuildConfig'ten gelir.
 */
class UpdateController(
    context: Context,
    private val fetch: suspend (String) -> RemoteFetch = { url -> RemoteCatalogClient.fetch(url) },
    currentVersion: String = BuildConfig.VERSION_NAME,
    private val currentCode: Int = BuildConfig.VERSION_CODE,
    private val openInstaller: (File) -> Unit = { file -> installApk(context.applicationContext, file) }
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("ekransizcocuk_update", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    val currentVersion: String = currentVersion
    val currentVersionCode: Int = currentCode

    var state by mutableStateOf<UpdateState>(UpdateState.Idle)
        private set
    var visible by mutableStateOf(false)
        private set
    /** Son denetim kullanıcı isteğiyle mi yapıldı? (sonuç "güncel" olsa da pencere gösterilir) */
    var manual by mutableStateOf(false)
        private set

    /** Açılışta çağrılır: aralık dolduysa sessizce denetler. */
    fun checkIfDue() {
        val now = System.currentTimeMillis()
        val last = prefs.getLong(KEY_LAST_CHECK, 0L)
        if (now - last < CHECK_INTERVAL_MS) return
        if (state is UpdateState.Checking || state is UpdateState.Downloading) return
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
        check(manualCheck = false)
    }

    /** Menüden "Güncelleme" seçildiğinde: her zaman sonucu gösterir. */
    fun checkNow() {
        prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
        check(manualCheck = true)
    }

    private fun check(manualCheck: Boolean) {
        manual = manualCheck
        if (manualCheck) visible = true
        if (state is UpdateState.Checking || state is UpdateState.Downloading) return
        state = UpdateState.Checking
        job = scope.launch {
            val result = fetch(AppUpdate.LATEST_RELEASE_API)
            val info = (result as? RemoteFetch.Success)?.text?.let { AppUpdate.parseRelease(it) }

            when {
                result is RemoteFetch.Failure -> {
                    state = UpdateState.Failed(result.message)
                    visible = manualCheck
                }

                info == null -> {
                    state = UpdateState.UpToDate
                    visible = manualCheck
                }

                AppUpdate.isNewer(info.versionName, currentVersion) -> {
                    state = UpdateState.Available(info)
                    val dismissed = prefs.getString(KEY_DISMISSED, null)
                    visible = manualCheck || dismissed != info.versionName
                }

                else -> {
                    state = UpdateState.UpToDate
                    visible = manualCheck
                }
            }
        }
    }

    /** "İndir ve kur": APK'yı indirir, doğrular ve hazır durumuna geçer. */
    fun download() {
        val info = when (val s = state) {
            is UpdateState.Available -> s.info
            is UpdateState.Failed -> s.info
            is UpdateState.Ready -> s.info
            is UpdateState.Downloading -> s.info
            else -> null
        } ?: return
        if (state is UpdateState.Downloading) return

        state = UpdateState.Downloading(info, 0f)
        job = scope.launch {
            try {
                val dir = File(appContext.cacheDir, "updates").apply { mkdirs() }
                val target = File(dir, "ekransizcocuk-${info.versionName}.apk")
                dir.listFiles()?.filter { it != target }?.forEach { it.delete() }

                val file = UpdateDownloader.download(
                    url = info.apkUrl,
                    target = target,
                    expectedSha256 = info.sha256
                ) { progress ->
                    state = UpdateState.Downloading(info, progress)
                }
                state = UpdateState.Ready(info, file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state = UpdateState.Failed(e.message ?: "İndirme başarısız oldu", info)
            }
        }
    }

    /** İndirilen APK'yı kurar; gerekli izin yoksa ayarlar ekranını açar. */
    fun install() {
        val ready = state as? UpdateState.Ready ?: return
        if (!ready.apk.exists()) {
            state = UpdateState.Failed("İndirilen dosya bulunamadı", ready.info)
            return
        }
        openInstaller(ready.apk)
    }

    /** İzin ayarlarından dönüldüğünde çağrılır: hâlâ "Kur" bekleniyorsa yeniden dener. */
    fun retryInstallIfReady() {
        if (state is UpdateState.Ready) install()
    }

    fun openReleasePage() {
        val url = when (val s = state) {
            is UpdateState.Available -> s.info.pageUrl
            is UpdateState.Ready -> s.info.pageUrl
            is UpdateState.Failed -> s.info?.pageUrl
            is UpdateState.Downloading -> s.info.pageUrl
            else -> null
        } ?: AppUpdate.RELEASES_PAGE
        runCatching {
            appContext.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    /** Pencereyi kapatır. İndirme sürüyorsa iptal eder; hazır sürümü "şimdi değil" sayar. */
    fun dismiss() {
        visible = false
        when (val s = state) {
            is UpdateState.Available -> {
                prefs.edit().putString(KEY_DISMISSED, s.info.versionName).apply()
                state = UpdateState.Idle
            }
            is UpdateState.Downloading -> {
                job?.cancel()
                state = UpdateState.Available(s.info)
            }
            is UpdateState.Failed -> state = UpdateState.Idle
            is UpdateState.Ready -> state = UpdateState.Idle
            else -> Unit
        }
        manual = false
    }

    /** Hata durumunda "Tekrar dene". */
    fun retry() {
        if (state is UpdateState.Failed && (state as UpdateState.Failed).info != null) download()
        else checkNow()
    }

    fun dispose() {
        job?.cancel()
        scope.cancel()
    }

    companion object {
        private const val KEY_LAST_CHECK = "lastCheck"
        private const val KEY_DISMISSED = "dismissedVersion"
        private const val CHECK_INTERVAL_MS = 12 * 60 * 60 * 1000L

        /** @return true: paket yükleyici açıldı; false: bilinmeyen kaynak izni gerekiyor (ayarlar açıldı) */
        fun installApk(context: Context, file: File): Boolean {
            val ctx = context.applicationContext
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ctx.packageManager.canRequestPackageInstalls()) {
                runCatching {
                    ctx.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${ctx.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
                return false
            }
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { ctx.startActivity(intent) }
            return true
        }
    }
}
