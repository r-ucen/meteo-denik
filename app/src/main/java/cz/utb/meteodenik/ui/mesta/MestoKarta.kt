package cz.utb.meteodenik.ui.mesta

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

/** Karta nezná způsob mazání ani otevření detailu – jen hlásí, že o to uživatel požádal. */
@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    jednotka: JednotkaTeploty,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mesto = radek.mesto
    val popisSmazani = stringResource(R.string.mesto_smazat_popis, mesto.nazev)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics { contentDescription = mesto.nazev },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val pocasi = radek.pocasi
                Text(
                    text = if (pocasi != null) {
                        stringResource(
                            R.string.mesto_radek_pocasi_text,
                            formatTeplota(pocasi.teplotaC, jednotka),
                            stringResource(pocasi.stav.textProUzivatele())
                        )
                    } else {
                        stringResource(R.string.teplota_chybi)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // TextButton má cíl dotyku min. 48 dp; popis s názvem města čte TalkBack.
            TextButton(
                onClick = onSmazat,
                modifier = Modifier.semantics { contentDescription = popisSmazani }
            ) {
                Text(text = stringResource(R.string.mesto_smazat))
            }
        }
    }
}

// Ukázková data pro náhledy.
internal val ukazkoveRadky = listOf(
    MestoSPocasim(
        Mesto(1, "Zlín", 49.2265, 17.6683),
        MeteoZaznam(LocalDateTime.of(2026, 8, 31, 14, 15), 24.3, 47, 11.5, StavPocasi.POLOJASNO)
    ),
    MestoSPocasim(
        Mesto(2, "Brno", 49.1951, 16.6068),
        MeteoZaznam(LocalDateTime.of(2026, 8, 31, 14, 15), 26.0, 40, 8.0, StavPocasi.JASNO)
    ),
    MestoSPocasim(Mesto(3, "Ostrava", 49.8209, 18.2625))      // počasí ještě nemáme
)

@Preview(name = "Karta — světlá", showBackground = true)
@Preview(name = "Karta — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            MestoKarta(radek = ukazkoveRadky[0], jednotka = JednotkaTeploty.CELSIUS, onSmazat = {})
            Spacer(modifier = Modifier.padding(4.dp))
            MestoKarta(radek = ukazkoveRadky[0], jednotka = JednotkaTeploty.FAHRENHEIT, onSmazat = {})
            Spacer(modifier = Modifier.padding(4.dp))
            MestoKarta(radek = ukazkoveRadky[2], jednotka = JednotkaTeploty.CELSIUS, onSmazat = {})
        }
    }
}
