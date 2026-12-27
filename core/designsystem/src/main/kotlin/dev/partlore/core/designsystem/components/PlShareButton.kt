package dev.partlore.core.designsystem.components

import android.content.Intent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.partlore.core.designsystem.R
import dev.partlore.core.designsystem.theme.PartloreTheme

/** The share button for a part. Pair it with [rememberTextSharer]. */
@Composable
fun PlShareButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(PlIcons.Share),
            contentDescription = stringResource(R.string.pl_share),
            tint = PartloreTheme.colors.textPrimary,
        )
    }
}

/** Opens Android's share sheet with plain text. Nothing is sent until the user picks an app. */
@Composable
fun rememberTextSharer(): (title: String, text: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { title, text ->
            val send =
                Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, text)
                    .putExtra(Intent.EXTRA_TITLE, title)
                    .putExtra(Intent.EXTRA_SUBJECT, title)
            context.startActivity(Intent.createChooser(send, null))
        }
    }
}
