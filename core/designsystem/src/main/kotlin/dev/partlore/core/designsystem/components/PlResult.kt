package dev.partlore.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import dev.partlore.core.designsystem.theme.PartloreSprings
import dev.partlore.core.designsystem.theme.PartloreTheme

/** A calculator's answer in big mono digits. TalkBack reads it as one node: "label: spoken". */
@Composable
fun PlResult(value: String, label: String, modifier: Modifier = Modifier, spoken: String = value) {
    val colors = PartloreTheme.colors
    val typography = PartloreTheme.typography
    val motion = PartloreTheme.motion
    Column(
        modifier.clearAndSetSemantics {
            contentDescription = "$label: $spoken"
            liveRegion = LiveRegionMode.Polite // Read again, politely, when it changes.
        },
        verticalArrangement = Arrangement.spacedBy(PartloreTheme.spacing.space4),
    ) {
        Text(label, style = typography.label, color = colors.textSecondary)
        Row(Modifier.clipToBounds()) {
            value.forEachIndexed { index, char ->
                key(index) {
                    AnimatedContent(
                        targetState = char,
                        transitionSpec = {
                            // A changed character rolls up into place. With reduced motion it fades.
                            if (motion.reduced) {
                                fadeIn(motion.fade()) togetherWith fadeOut(motion.fade())
                            } else {
                                slideInVertically(motion.spring(PartloreSprings.snap)) { it } togetherWith
                                    slideOutVertically(motion.spring(PartloreSprings.snap)) { -it }
                            }
                        },
                        label = "digit",
                    ) { shown ->
                        Text(shown.toString(), style = typography.monoL, color = colors.textPrimary)
                    }
                }
            }
        }
    }
}
