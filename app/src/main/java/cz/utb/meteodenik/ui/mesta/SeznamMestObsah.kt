package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.ui.PolohaKarta
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

/**
 * Bezstavový obsah: dostane hotový stav a lambdy, ViewModel nezná.
 * Tři stavy: načítání (lineární indikátor), úspěch (seznam), chyba (text + Zkusit znovu).
 * Pořadí podmínek: nejdřív data, pak načítání, pak chyba. Při obnově se data neschovávají.
 */
@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar je v Material 3 stále experimentální
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onObnovit: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    onSmazMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    // Uživatelské gesto = vynucená obnova, cache Repository se obejde.
                    TextButton(onClick = onObnovit) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (stav.chyba != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(stav.chyba.textProUzivatele()),
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = onZkusitZnovu) {
                        Text(stringResource(R.string.akce_zkusit_znovu))
                    }
                }
            }

            PolohaKarta(modifier = Modifier.padding(horizontal = 16.dp))

            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (stav.mesta.isEmpty()) {
                Text(
                    text = stringResource(R.string.mesta_prazdno),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stav.mesta, key = { it.mesto.id }) { radek ->
                        MestoKarta(
                            radek = radek,
                            vybrane = radek.mesto.id == stav.vybraneMestoId,
                            onSmazat = { onSmazMesto(radek.mesto.id) },
                            modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Úspěch — světlý", showBackground = true)
@Preview(name = "Úspěch — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahUspechPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky, vybraneMestoId = 2),
            onZkusitZnovu = {}, onObnovit = {}, onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}

@Preview(name = "Načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky.map { MestoSPocasim(it.mesto) }, nacitaSe = true),
            onZkusitZnovu = {}, onObnovit = {}, onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}

@Preview(name = "Chyba — bez připojení", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = ukazkoveRadky,
                chyba = DuvodSelhani.BEZ_PRIPOJENI
            ),
            onZkusitZnovu = {}, onObnovit = {}, onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}
