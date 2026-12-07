package fr.antoinehory.divination

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import fr.antoinehory.divination.data.audio.AndroidChillAudioEngine
import fr.antoinehory.divination.data.model.InteractionPreferences
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import fr.antoinehory.divination.navigation.AppNavigation
import fr.antoinehory.divination.ui.common.feedback.ProvideOrakniumFeedback
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import javax.inject.Inject

/**
 * The main activity for the Divination (Oraknium) application.
 * Calls installSplashScreen() and enableEdgeToEdge() before super.onCreate() (ADR-011).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var chillAudioEngine: AndroidChillAudioEngine

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        window.isNavigationBarContrastEnforced = false
        super.onCreate(savedInstanceState)

        lifecycle.addObserver(chillAudioEngine)
        chillAudioEngine.prewarm()

        setContent {
            val interactionPreferences by userPreferencesRepository.interactionPreferencesFlow
                .collectAsStateWithLifecycle(initialValue = InteractionPreferences())
            DivinationAppTheme {
                ProvideOrakniumFeedback(
                    audioPlayer = chillAudioEngine,
                    preferences = interactionPreferences
                ) {
                    val navController = rememberNavController()
                    AppNavigation(navController = navController)
                }
            }
        }
    }
}
