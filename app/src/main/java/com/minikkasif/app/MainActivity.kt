package com.minikkasif.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.minikkasif.app.data.AppRepository
import com.minikkasif.app.speech.Speaker
import com.minikkasif.app.timer.TimerScheduler
import com.minikkasif.app.ui.AppRoot
import com.minikkasif.app.ui.EkransizTheme

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = AppRepository.get(this)
        TimerScheduler.ensureChannel(this)
        repository.settleTimer()
        repository.refreshWidget()
        askNotificationPermission()

        setContent {
            val state by repository.state.collectAsState()
            EkransizTheme(state) {
                AppRoot(repository)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Uygulama arka plandayken süre bittiyse krediyi burada da işle.
        val repository = AppRepository.get(this)
        val outcome = repository.settleTimer()
        if (outcome != null) {
            Toast.makeText(
                this,
                "Ekransız süre tamamlandı · ${outcome.minutes} dk",
                Toast.LENGTH_LONG
            ).show()
            repository.refreshWidget()
        }
    }

    override fun onDestroy() {
        Speaker.shutdown()
        super.onDestroy()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
