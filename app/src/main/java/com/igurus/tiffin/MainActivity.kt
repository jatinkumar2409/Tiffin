package com.igurus.tiffin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.igurus.tiffin.core.TiffinNavDisplay
import com.igurus.tiffin.screens.splash.LaunchDestination
import com.igurus.tiffin.screens.splash.SplashScreen
import com.igurus.tiffin.ui.theme.TiffinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiffinTheme {
                var launchDestination by rememberSaveable { mutableStateOf<LaunchDestination?>(null) }

                val destination = launchDestination
                if (destination == null) {
                    SplashScreen(
                        onLaunchResolved = { resolved ->
                            launchDestination = resolved
                        }
                    )
                } else {
                    TiffinNavDisplay(launchDestination = destination)
                }
            }
        }
    }
}
