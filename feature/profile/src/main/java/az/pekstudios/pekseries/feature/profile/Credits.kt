package az.pekstudios.pekseries.feature.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

/** Both sources ask for this. TMDB wants it in a section with a name like "Credits" or "About". */
@Composable
internal fun Credits(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.bodySmall
    val linkStyle = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.profile_credits), color = color, style = MaterialTheme.typography.labelMedium)
        Image(painterResource(R.drawable.profile_tmdb), contentDescription = stringResource(R.string.profile_tmdb))
        Text(stringResource(R.string.profile_tmdb_notice), color = color, style = style, textAlign = TextAlign.Center)
        Text(
            text = AnnotatedString.fromHtml(stringResource(R.string.profile_tvmaze), TextLinkStyles(linkStyle)),
            color = color,
            style = style,
            textAlign = TextAlign.Center,
        )
    }
}
