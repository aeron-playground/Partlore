package dev.partlore.app.navigation

import android.content.Intent

/** A page someone asked for from outside the app, such as an app-icon shortcut. */
sealed interface OpenRequest {
    data object Search : OpenRequest

    data class PartPinout(val partId: String) : OpenRequest

    companion object {
        const val ACTION_SEARCH = "dev.partlore.app.action.SEARCH"
        const val ACTION_PINOUT = "dev.partlore.app.action.PINOUT"
        const val EXTRA_PART_ID = "part_id"

        /** What [intent] asks for, or null for a normal start. */
        fun of(intent: Intent?): OpenRequest? = when {
            intent == null -> null

            // Reopening the app from Recents sends the old intent again.
            intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0 -> null

            intent.action == ACTION_SEARCH -> Search

            intent.action == ACTION_PINOUT ->
                intent.getStringExtra(EXTRA_PART_ID)?.takeIf { it.isNotBlank() }?.let(::PartPinout)

            else -> null
        }
    }
}
