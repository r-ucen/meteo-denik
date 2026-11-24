package cz.utb.meteodenik.ui

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Názvy měst jsou data, ne texty rozhraní – v lekci 11 je nahradí odpověď z Open-Meteo API.
internal val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 18.5),
    Mesto(id = 2, nazev = "Brno", teplotaC = 21.0),
    Mesto(id = 3, nazev = "Uherské Hradiště", teplotaC = null)
)

/** Karta nezná způsob mazání ani otevření detailu – jen hlásí, že o to uživatel požádal. */
@Composable
fun MestoKarta(
    mesto: Mesto,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    onOtevrit: () -> Unit = {}
) {
    val popisSmazani = stringResource(R.string.mesto_smazat_popis, mesto.nazev)

    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onOtevrit)) {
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
                Text(
                    text = if (mesto.teplotaC != null) {
                        stringResource(R.string.mesto_teplota, mesto.teplotaC)
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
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

@Composable
fun PridatMestoRadek(
    nazev: String,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier,
    jeChyba: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(text = stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onOtevritMesto: (Int) -> Unit = {}
) {
    if (mesta.isEmpty()) {
        Text(
            text = stringResource(R.string.mesta_prazdno),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 32.dp)
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    onSmazat = { onSmazatMesto(mesto.id) },
                    onOtevrit = { onOtevritMesto(mesto.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar je v Material 3 stále experimentální
@Composable
fun MestaObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    jeDuplikat: Boolean,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onOtevritMesto: (Int) -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            PridatMestoRadek(
                nazev = novyNazev,
                onNazevChange = onNovyNazevChange,
                onPridat = onPridatMesto,
                jeChyba = jeDuplikat
            )
            PolohaKarta()
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MestaSeznam(
                mesta = mesta,
                onSmazatMesto = onSmazatMesto,
                onOtevritMesto = onOtevritMesto
            )
        }
    }
}

@Composable
fun MestaObrazovka(modifier: Modifier = Modifier) {
    // Jediné místo v celém souboru, kde bydlí stav (remember / rememberSaveable / mutableStateOf).
    // V lekci 08 se tyto řádky přesunou do ViewModelu; komponenty se nezmění.
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var jeDuplikat by rememberSaveable { mutableStateOf(false) }
    var mesta by remember { mutableStateOf(ukazkovaMesta) }
    val context = LocalContext.current

    MestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        jeDuplikat = jeDuplikat,
        onNovyNazevChange = {
            novyNazev = it
            jeDuplikat = false          // chyba platí jen do chvíle, než uživatel začne text měnit
        },
        onPridatMesto = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty()) {
                if (mesta.any { it.nazev.trim().equals(nazev, ignoreCase = true) }) {
                    jeDuplikat = true
                } else {
                    mesta = mesta + Mesto(
                        id = (mesta.maxOfOrNull { it.id } ?: 0) + 1,
                        nazev = nazev,
                        teplotaC = null
                    )
                    novyNazev = ""
                }
            }
        },
        onSmazatMesto = { id -> mesta = mesta.filterNot { it.id == id } },
        onOtevritMesto = { id ->
            mesta.firstOrNull { it.id == id }?.let { mesto ->
                context.startActivity(
                    Intent(context, DetailMestaActivity::class.java).apply {
                        putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                        putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplotaC ?: Double.NaN)
                    }
                )
            }
        },
        modifier = modifier
    )
}

@Preview(name = "Karta — světlá", showBackground = true)
@Preview(name = "Karta — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(
            mesto = ukazkovaMesta.first(),
            onSmazat = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Řádek — prázdný a vyplněný", showBackground = true)
@Composable
private fun PridatMestoRadekPreview() {
    MeteoDenikTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PridatMestoRadek(nazev = "", onNazevChange = {}, onPridat = {})
            Spacer(modifier = Modifier.height(16.dp))
            PridatMestoRadek(nazev = "Zlín", onNazevChange = {}, onPridat = {})
        }
    }
}

@Preview(name = "Řádek — chyba duplikátu", showBackground = true)
@Composable
private fun PridatMestoRadekChybaPreview() {
    MeteoDenikTheme {
        PridatMestoRadek(
            nazev = "Zlín",
            onNazevChange = {},
            onPridat = {},
            jeChyba = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Obrazovka — světlá", showBackground = true)
@Preview(name = "Obrazovka — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestaObsahPreview() {
    MeteoDenikTheme {
        MestaObsah(
            mesta = ukazkovaMesta,
            novyNazev = "Otrokovice",
            jeDuplikat = false,
            onNovyNazevChange = {},
            onPridatMesto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Obrazovka — prázdný seznam", showBackground = true)
@Composable
private fun MestaObsahPrazdnaPreview() {
    MeteoDenikTheme {
        MestaObsah(
            mesta = emptyList(),
            novyNazev = "",
            jeDuplikat = false,
            onNovyNazevChange = {},
            onPridatMesto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Obrazovka — duplikát", showBackground = true)
@Composable
private fun MestaObsahDuplikatPreview() {
    MeteoDenikTheme {
        MestaObsah(
            mesta = ukazkovaMesta,
            novyNazev = "zlín ",
            jeDuplikat = true,
            onNovyNazevChange = {},
            onPridatMesto = {},
            onSmazatMesto = {}
        )
    }
}
