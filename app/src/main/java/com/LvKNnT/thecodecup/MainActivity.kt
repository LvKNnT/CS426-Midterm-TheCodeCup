package com.LvKNnT.thecodecup

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.LvKNnT.thecodecup.data.model.ThemeMode
import com.LvKNnT.thecodecup.navigation.AppNavHost
import com.LvKNnT.thecodecup.ui.theme.TheCodeCupTheme
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import com.LvKNnT.thecodecup.viewmodel.AppViewModelFactory

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {

    // Apply the user's chosen app language before any resources are resolved.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleManager.wrap(newBase))
    }

    // Cart/orders/rewards/profile are persisted to DataStore on every mutation (see AppRepository),
    // and AppViewModel is retained by the Activity's ViewModelStore, so no data needs to be
    // manually saved/restored here across these transitions or configuration changes.
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate")
        setContent {
            TheCodeCupApp()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }
}

@Composable
fun TheCodeCupApp() {
    val viewModel: AppViewModel = viewModel(
        factory = AppViewModelFactory(LocalContext.current)
    )
    val preferences by viewModel.preferences.collectAsState()
    val darkTheme = when (preferences.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    TheCodeCupTheme(darkTheme = darkTheme) {
        AppNavHost(viewModel = viewModel)
    }
}
