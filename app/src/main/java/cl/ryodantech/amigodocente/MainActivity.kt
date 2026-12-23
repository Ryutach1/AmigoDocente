package cl.ryodantech.amigodocente

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ryodantech.amigodocente.ui.screens.PantallaPrincipal
import cl.ryodantech.amigodocente.ui.theme.AmigoDocenteTheme
import cl.ryodantech.amigodocente.utils.ThemeManager
import cl.ryodantech.amigodocente.viewmodels.ConfiguracionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        setContent {
            val configViewModel: ConfiguracionViewModel = viewModel()
            val isLoading by configViewModel.isLoading.collectAsState()

            var isDarkMode by remember { mutableStateOf(ThemeManager.isDarkMode(this)) }
            var fontScale by remember { mutableFloatStateOf(ThemeManager.getFontScale(this)) }
            var mostrarSplash by remember { mutableStateOf(true) }

            AmigoDocenteTheme(darkTheme = isDarkMode, fontScale = fontScale) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Crossfade(targetState = mostrarSplash, label = "splash_transition") { splash ->
                        if (splash) {
                            SplashScreenInterno(
                                isLoading = isLoading,
                                onTerminado = { mostrarSplash = false }
                            )
                        } else {
                            PantallaPrincipal(
                                modifier = Modifier.fillMaxSize(),
                                configViewModel = configViewModel,
                                isDarkMode = isDarkMode,
                                onToggleTheme = {
                                    isDarkMode = !isDarkMode
                                    ThemeManager.setDarkMode(this, isDarkMode)
                                },
                                fontScale = fontScale,
                                onFontScaleChange = {
                                    fontScale = it
                                    ThemeManager.setFontScale(this, it)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}