package dev.partlore.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme

/** Where a step-by-step flow is: dots up to [current] (0-based) are filled. */
@Composable
fun PlProgressDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val colors = PartloreTheme.colors
    // TalkBack hears "Step 2 of 4" instead of the dots.
    val description = stringResource(R.string.pl_progress_step, current + 1, count)
    Row(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space8),
    ) {
        repeat(count) { index ->
            val color = if (index <= current) colors.accent else colors.outline
            Box(Modifier.size(PartloreLayout.stepDot).background(color, CircleShape))
        }
    }
}
