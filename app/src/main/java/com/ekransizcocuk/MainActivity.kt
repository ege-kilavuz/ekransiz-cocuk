package com.ekransizcocuk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ekransizcocuk.data.UserRepository
import com.ekransizcocuk.ui.App
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.theme.EkransizCocukTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EkransizCocukTheme {
                EkransizCocukApp()
            }
        }
    }
}

@Composable
private fun EkransizCocukApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val vm: AppViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppViewModel(
                    repository = UserRepository(context.applicationContext),
                    autoSync = true
                ) as T
        }
    )
    App(vm)
}
