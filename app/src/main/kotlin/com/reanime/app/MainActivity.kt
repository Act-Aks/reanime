package com.reanime.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reanime.app.navigation.ReAnimeNavigationRoot
import com.reanime.core.designsystem.ReAnimeTheme
import com.reanime.core.domain.model.appearance.AccentPreference
import com.reanime.core.domain.model.appearance.AppAccent
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent { ReAnimeApp() }
    }
}

@Composable
private fun ReAnimeApp(preferences: AccentPreference = koinInject()) {
    val savedAccent = remember(preferences) { preferences.accent.filterNotNull() }
    val accent by savedAccent.collectAsStateWithLifecycle(initialValue = AppAccent.Default)
    ReAnimeTheme(accent) { ReAnimeNavigationRoot() }
}
