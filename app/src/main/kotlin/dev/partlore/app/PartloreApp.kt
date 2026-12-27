package dev.partlore.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.partlore.app.shell.PartloreShell
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.feature.onboarding.OnboardingRoute
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PartloreApp(modifier: Modifier = Modifier, viewModel: MainViewModel = koinViewModel()) {
    val loaded by viewModel.settings.collectAsStateWithLifecycle()
    // Until settings are read, the window background shows; nothing guesses theme or onboarding.
    val settings = loaded ?: return
    PartloreTheme(
        mode = settings.theme.toThemeMode(isSystemInDarkTheme()),
        motionPreference = settings.motion.toMotionPreference(),
    ) {
        if (settings.onboardingDone) {
            val screens = remember { appScreens(BuildConfig.VERSION_NAME) }
            val shortcuts = koinInject<AppShortcuts>()
            LaunchedEffect(shortcuts) { shortcuts.keepUpdated() }
            val request by viewModel.request.collectAsStateWithLifecycle()
            PartloreShell(screens = screens, modifier = modifier, request = request, onOpen = viewModel::opened)
        } else {
            OnboardingRoute(modifier = modifier)
        }
    }
}
