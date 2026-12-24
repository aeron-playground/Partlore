package dev.partlore.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.partlore.core.designsystem.R
import dev.partlore.core.model.Cite
import dev.partlore.core.model.SourceItem

/** Where in its source a value is: "page 28", "section Power options" or "entry pins.p12". */
@Composable
fun citePlace(cite: Cite): String = cite.page?.let { stringResource(R.string.pl_place_page, it) }
    ?: cite.section?.let { stringResource(R.string.pl_place_section, it) }
    ?: cite.ref?.let { stringResource(R.string.pl_place_ref, it) }
    ?: ""

/** A source chip: "Datasheet · page 13". */
@Composable
fun citeChip(cite: Cite, sources: List<SourceItem>): String {
    val type = sources.firstOrNull { it.id == cite.sourceId }?.type ?: cite.sourceId
    return "${type.replace('-', ' ').replaceFirstChar { it.uppercase() }} · ${citePlace(cite)}"
}
