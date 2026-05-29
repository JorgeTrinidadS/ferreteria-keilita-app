package com.example.ferreterakeilita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.ferreterakeilita.data.api.ApiClient
import com.example.ferreterakeilita.data.local.PreferencesManager
import com.example.ferreterakeilita.navigation.AppNavigation
import com.example.ferreterakeilita.navigation.Screen
import com.example.ferreterakeilita.ui.theme.FerreteríaKeilitaTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        PreferencesManager.init(this)
        val prefs = PreferencesManager.instance

        // Configura el cliente con los valores persistidos antes de dibujar la UI
        val (serverUrl, token) = runBlocking {
            Pair(prefs.getServerUrlOnce(), prefs.getTokenOnce())
        }
        ApiClient.configure(serverUrl, token)

        val authDestination = if (token.isNotEmpty()) Screen.Dashboard.route else Screen.Login.route

        setContent {
            FerreteríaKeilitaTheme {
                AppNavigation(authDestination = authDestination)
            }
        }
    }
}
