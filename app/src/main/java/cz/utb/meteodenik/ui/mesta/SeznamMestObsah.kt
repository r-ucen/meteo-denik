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
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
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
    onPrepnoutJednotky: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    onSmazMesto: (Mesto) -> Unit,
    modifier: Modifier = Modifier,
    nadSeznamem: @Composable () -> Unit = {}    // slot: obsah ani Preview neznají Hilt a WorkManager
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    TextButton(onClick = onPrepnoutJednotky) {
                        Text(stringResource(R.string.prepnout_jednotky))
                    }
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(stav.chyba.textProUzivatele()))
                        // Offline-first: data z databáze zůstávají vidět, jen se je nepovedlo obnovit.
                        if (stav.mesta.any { it.pocasi != null }) {
                            Text(
                                text = stringResource(R.string.chyba_zobrazena_ulozena_data),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(onClick = onZkusitZnovu) {
                        Text(stringResource(R.string.akce_zkusit_znovu))
                    }
                }
            }

            // Hlavička i města jsou v jednom LazyColumn, takže se scrolluje celá obrazovka.
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "poloha") { PolohaKarta() }
                item(key = "nad-seznamem") { nadSeznamem() }
                item(key = "pocet") {
                    Text(
                        text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (stav.mesta.isEmpty()) {
                    item(key = "prazdno") {
                        Text(
                            text = stringResource(R.string.mesta_prazdno),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(stav.mesta, key = { it.mesto.id }) { radek ->
                    MestoKarta(
                        radek = radek,
                        jednotka = stav.jednotka,
                        onSmazat = { onSmazMesto(radek.mesto) },
                        modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                    )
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
            stav = MestaUiState(mesta = ukazkoveRadky),
            onZkusitZnovu = {}, onObnovit = {}, onPrepnoutJednotky = {},
            onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}

@Preview(name = "Načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky.map { MestoSPocasim(it.mesto) }, nacitaSe = true),
            onZkusitZnovu = {}, onObnovit = {}, onPrepnoutJednotky = {},
            onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}

@Preview(name = "Fahrenheit", showBackground = true)
@Composable
private fun SeznamMestObsahFahrenheitPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky, jednotka = JednotkaTeploty.FAHRENHEIT),
            onZkusitZnovu = {}, onObnovit = {}, onPrepnoutJednotky = {},
            onMestoKliknuto = {}, onSmazMesto = {}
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
            onZkusitZnovu = {}, onObnovit = {}, onPrepnoutJednotky = {},
            onMestoKliknuto = {}, onSmazMesto = {}
        )
    }
}
