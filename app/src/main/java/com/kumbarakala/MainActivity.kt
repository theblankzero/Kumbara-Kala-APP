package com.kumbarakala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.navigation.KumbaraNavGraph
import com.kumbarakala.ui.theme.KumbaraKalaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appPreferences: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkMode by appPreferences.isDarkMode.collectAsState(initial = false)

            KumbaraKalaTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    KumbaraNavGraph(appPreferences = appPreferences)
                }
            }
        }
    }
}
