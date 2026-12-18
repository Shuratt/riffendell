package com.shuratt.riffendell

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.shuratt.riffendell.ui.navigation.RiffendellNavHost
import com.shuratt.riffendell.ui.theme.RiffendellTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RiffendellTheme {
                RiffendellNavHost()
            }
        }
    }
}
