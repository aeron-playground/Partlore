package dev.partlore.core.testing

import dev.partlore.core.userdata.BenchRepository
import dev.partlore.core.userdata.RECENT_LIMIT
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Saved and recent parts in memory, with the same rules as the real store. */
class FakeBenchRepository(saved: List<String> = emptyList(), recent: List<String> = emptyList()) : BenchRepository {
    override val saved = MutableStateFlow(saved)

    override val recent = MutableStateFlow(recent)

    override suspend fun setSaved(partId: String, saved: Boolean) = this.saved.update { ids ->
        when {
            saved && partId !in ids -> listOf(partId) + ids
            saved -> ids
            else -> ids - partId
        }
    }

    override suspend fun toggleSaved(partId: String) =
        saved.update { ids -> if (partId in ids) ids - partId else listOf(partId) + ids }

    override suspend fun markOpened(partId: String) =
        recent.update { ids -> (listOf(partId) + (ids - partId)).take(RECENT_LIMIT) }
}
