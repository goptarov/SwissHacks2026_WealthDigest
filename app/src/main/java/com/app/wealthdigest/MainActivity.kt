package com.app.wealthdigest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.app.wealthdigest.navigation.AppNavigation
import com.app.wealthdigest.ui.theme.WealthDigestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WealthDigestTheme {
                AppNavigation()
            }
        }
    }
}
