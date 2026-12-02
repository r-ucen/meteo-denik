package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stavová obálka: zná ViewModel, o navigaci nic neví (jen volá lambdu onZpet).
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZpet = onZpet,
        onZkusitZnovu = viewModel::nactiPocasi,
        modifier = modifier
    )
}

// Bezstavový obsah: dostane hotový stav a lambdy.
@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Column(modifier = Modifier.padding(16.dp)) {
                val mesto = stav.mesto
                if (mesto == null) {
                    // Město s daným id neexistuje (např. bylo smazáno).
                    Text(
                        text = stringResource(R.string.detail_nenalezeno),
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Text(text = mesto.nazev, style = MaterialTheme.typography.headlineMedium)

                    val pocasi = stav.pocasi
                    if (pocasi != null) {
                        Text(
                            text = stringResource(
                                R.string.mesto_radek_pocasi,
                                pocasi.teplotaC,
                                stringResource(pocasi.stav.textProUzivatele())
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent))
                        Text(stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH))
                        Text(
                            stringResource(
                                R.string.detail_cas_mereni,
                                pocasi.cas.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
                            )
                        )
                    } else if (!stav.nacitaSe && stav.chyba == null) {
                        Text(stringResource(R.string.teplota_chybi))
                    }

                    stav.chyba?.let { duvod ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(duvod.textProUzivatele()),
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onZkusitZnovu) {
                            Text(stringResource(R.string.akce_zkusit_znovu))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onZpet) {
                    Text(text = stringResource(R.string.zpet))
                }
            }
        }
    }
}

private val ukazkoveMesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068)
private val ukazkovePocasi = MeteoZaznam(
    cas = LocalDateTime.of(2026, 8, 31, 14, 15),
    teplotaC = 23.1, vlhkostProcent = 47, rychlostVetruKmH = 11.5, stav = StavPocasi.POLOJASNO
)

@Preview(name = "Detail — světlý", showBackground = true)
@Preview(name = "Detail — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, pocasi = ukazkovePocasi),
            onZpet = {}, onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail — načítání", showBackground = true)
@Composable
private fun DetailObsahNacitaniPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, nacitaSe = true),
            onZpet = {}, onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail — chyba", showBackground = true)
@Composable
private fun DetailObsahChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, chyba = DuvodSelhani.SERVER_NEODPOVIDA),
            onZpet = {}, onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail — město neexistuje", showBackground = true)
@Composable
private fun DetailObsahNenalezenoPreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(mesto = null), onZpet = {}, onZkusitZnovu = {})
    }
}
