package dev.partlore.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.partlore.app.navigation.OpenRequest
import dev.partlore.core.model.UserSettings
import dev.partlore.core.userdata.UserSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(repository: UserSettingsRepository) : ViewModel() {
    /** `null` until the saved settings are read, so the first frame never guesses. */
    val settings: StateFlow<UserSettings?> = repository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val pending = MutableStateFlow<OpenRequest?>(null)

    /** The page to open next. It waits here until onboarding is done. */
    val request: StateFlow<OpenRequest?> = pending.asStateFlow()

    fun open(request: OpenRequest) {
        pending.value = request
    }

    fun opened() {
        pending.value = null
    }
}
