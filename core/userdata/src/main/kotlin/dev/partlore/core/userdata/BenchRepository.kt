package dev.partlore.core.userdata

import kotlinx.coroutines.flow.Flow

/** How many recently opened parts are kept. */
const val RECENT_LIMIT = 10

/** The parts the user saved and the ones they opened last, as part IDs, kept on the device. */
interface BenchRepository {
    /** Newest first. */
    val saved: Flow<List<String>>

    /** Newest first, at most [RECENT_LIMIT]. */
    val recent: Flow<List<String>>

    suspend fun setSaved(partId: String, saved: Boolean)

    /** Saves the part if it isn't saved, else unsaves it. Each call flips once, in call order. */
    suspend fun toggleSaved(partId: String)

    suspend fun markOpened(partId: String)
}
