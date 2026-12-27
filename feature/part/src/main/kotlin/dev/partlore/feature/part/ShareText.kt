package dev.partlore.feature.part

import android.content.res.Resources
import dev.partlore.core.content.ContentLinks
import dev.partlore.core.designsystem.components.statusLabel
import dev.partlore.core.model.PartPage
import dev.partlore.core.model.Severity
import dev.partlore.core.model.SpecRow
import dev.partlore.core.model.TermLinks
import dev.partlore.core.model.VerificationLevel
import dev.partlore.core.model.formatSpecWithCondition

/** The part as plain text. Its warnings and checking status always go along with the numbers. */
internal fun shareText(resources: Resources, page: PartPage): String = buildList {
    add(listOf(page.name, "${page.manufacturer} · ${resources.getString(kindLabel(page.kind))}"))
    page.gotchas.filter { it.severity == Severity.Danger }.forEach {
        val title = resources.getString(R.string.part_share_danger, TermLinks.plain(it.title))
        add(listOf(title, TermLinks.plain(it.body).trim()))
    }
    val cautions = page.gotchas.filter { it.severity == Severity.Caution }.map { "- ${TermLinks.plain(it.title)}" }
    addBlock(resources.getString(R.string.part_share_cautions), cautions)
    addBlock(resources.getString(R.string.part_key_specs), page.specs.map(::specLine))
    val limits = page.absoluteMax.map(::specLine)
    val limitsNote = resources.getString(R.string.part_absolute_max_note)
    addBlock(resources.getString(R.string.part_absolute_max), limits, limitsNote)
    add(
        statusLines(resources, page.weakestStatus().level) +
            resources.getString(R.string.part_share_details, ContentLinks.editOnGithub(page.id)) +
            resources.getString(R.string.part_share_from),
    )
}.joinToString("\n\n") { block -> block.joinToString("\n") }

private fun MutableList<List<String>>.addBlock(title: String, lines: List<String>, note: String? = null) {
    if (lines.isNotEmpty()) add(listOf(title) + lines + listOfNotNull(note))
}

private fun specLine(row: SpecRow): String = "${row.label}: ${formatSpecWithCondition(row)}"

/** A part that isn't fully checked also says what that means. */
private fun statusLines(resources: Resources, level: VerificationLevel): List<String> {
    val status = resources.getString(R.string.part_share_status, resources.getString(statusLabel(level)))
    val trusted = level == VerificationLevel.Checked || level == VerificationLevel.Verified
    return if (trusted) listOf(status) else listOf(status, resources.getString(level.help()))
}
