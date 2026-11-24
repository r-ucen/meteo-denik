package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    val popisAvataru = stringResource(R.string.vizitka_avatar_popis, jmeno)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // clip před background: jinak by se vybarvil celý čtverec
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .semantics { contentDescription = popisAvataru },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iniciály(jmeno),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.vizitka_email_popis, email),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Iniciály z prvních písmen prvních dvou slov jména, např. „Jana Nováková“ → „JN“. */
private fun iniciály(jmeno: String): String =
    jmeno.trim().split(" ").filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.take(1).uppercase() }

// Jméno, obor a e-mail v náhledech jsou ukázková data, ne texty rozhraní.
@Preview(name = "Vizitka — světlá", showBackground = true)
@Composable
private fun VizitkaKartaSvetlaPreview() {
    MeteoDenikTheme(darkTheme = false) {
        VizitkaKarta(
            jmeno = "Jana Nováková",
            obor = "Aplikovaná informatika, 1. ročník",
            email = "jana.novakova@example.com",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Vizitka — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VizitkaKartaTmavaPreview() {
    MeteoDenikTheme(darkTheme = true) {
        VizitkaKarta(
            jmeno = "Jana Nováková",
            obor = "Aplikovaná informatika, 1. ročník",
            email = "jana.novakova@example.com",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Vizitka — písmo 1,5×", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaVelkePismoPreview() {
    MeteoDenikTheme {
        VizitkaKarta(
            jmeno = "Jana Nováková-Svobodová",
            obor = "Aplikovaná informatika, 1. ročník",
            email = "jana.novakova.svobodova@example.com",
            modifier = Modifier.padding(16.dp)
        )
    }
}
