package dev.partlore.app

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import dev.partlore.app.navigation.OpenRequest
import dev.partlore.core.content.ContentRepository
import dev.partlore.core.model.ContentResult
import dev.partlore.core.model.Pinout
import dev.partlore.core.userdata.BenchRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

// Fixed IDs: a shortcut the user pinned to the home screen keeps getting updates.
private const val SEARCH_ID = "search"
private const val LAST_PINOUT_ID = "last_pinout"

/** The shortcuts behind a long press on the app icon: Search, and the last opened part's pinout. */
class AppShortcuts(
    private val context: Context,
    private val bench: BenchRepository,
    private val content: ContentRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    /** Publishes the shortcuts, and again each time another part is opened. Runs until cancelled. */
    suspend fun keepUpdated() = withContext(dispatcher) {
        val manager = context.getSystemService(ShortcutManager::class.java)
        bench.recent.distinctUntilChanged().collect { recent ->
            manager.dynamicShortcuts = listOfNotNull(search(), lastPinout(recent)?.let(::pinout))
        }
    }

    /** The newest opened part that has a pinout. Parts without one, or no longer in the pack, are skipped. */
    private suspend fun lastPinout(recent: List<String>): Pinout? =
        recent.firstNotNullOfOrNull { (content.pinout(it) as? ContentResult.Ok)?.value }

    private fun search() = ShortcutInfo.Builder(context, SEARCH_ID)
        .setShortLabel(context.getString(R.string.shortcut_search))
        .setLongLabel(context.getString(R.string.shortcut_search_long))
        .setIcon(Icon.createWithResource(context, R.mipmap.ic_shortcut_search))
        .setIntent(open(OpenRequest.ACTION_SEARCH))
        .setRank(0)
        .build()

    private fun pinout(pinout: Pinout) = ShortcutInfo.Builder(context, LAST_PINOUT_ID)
        .setShortLabel(context.getString(R.string.shortcut_pinout))
        .setLongLabel(context.getString(R.string.shortcut_pinout_long, pinout.partName))
        .setIcon(Icon.createWithResource(context, R.mipmap.ic_shortcut_pinout))
        .setIntent(open(OpenRequest.ACTION_PINOUT).putExtra(OpenRequest.EXTRA_PART_ID, pinout.partId))
        .setRank(1)
        .build()

    // These flags reuse the open app, so the pages in its other tabs stay.
    private fun open(action: String) = Intent(context, MainActivity::class.java)
        .setAction(action)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
}
