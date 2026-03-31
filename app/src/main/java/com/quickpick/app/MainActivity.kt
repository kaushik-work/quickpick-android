package com.quickpick.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.quickpick.app.ui.screens.LauncherScreen
import com.quickpick.app.ui.screens.WebViewScreen
import com.quickpick.app.ui.theme.QuickPickTheme
import com.quickpick.app.viewmodel.LauncherViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.loadLocationAndETAs() else viewModel.onPermissionDenied()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Blur the home screen behind the app on Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.setBackgroundBlurRadius(60)
            window.attributes = window.attributes.apply {
                blurBehindRadius = 60
                flags = flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            }
        }

        checkLocationAndLoad()

        setContent {
            QuickPickTheme {
                var openUrl by remember { mutableStateOf<String?>(null) }
                var openTitle by remember { mutableStateOf("") }

                val uiState by viewModel.uiState.collectAsState()

                if (openUrl != null) {
                    WebViewScreen(
                        url = openUrl!!,
                        title = openTitle,
                        lat = uiState.location?.lat,
                        lng = uiState.location?.lng,
                        onBack = {
                            openUrl = null
                            viewModel.loadLocationAndETAs()
                        },
                    )
                } else {
                    LauncherScreen(
                        uiState = uiState,
                        onPlatformClick = { url, title ->
                            openUrl = url
                            openTitle = title
                        },
                        onRequestPermission = {
                            requestPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        },
                        onOpenSettings = { openAppSettings() },
                    )
                }
            }
        }
    }

    private fun checkLocationAndLoad() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED -> {
                viewModel.loadLocationAndETAs()
            }
            else -> requestPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun openAppSettings() {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
        )
    }
}
