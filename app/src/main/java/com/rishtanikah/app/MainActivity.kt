package com.rishtanikah.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.rishtanikah.app.ui.navigation.AppNavigation
import com.rishtanikah.app.ui.theme.RishtaNikahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RishtaNikahTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
