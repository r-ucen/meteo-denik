package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
            Text(stringResource(R.string.historie_nacist))
        }
        val chyba = stav.chyba
        when {
            stav.nacitaSe -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
            chyba != null -> Text(
                text = stringResource(R.string.historie_chyba, chyba),
                color = MaterialTheme.colorScheme.error
            )
            stav.hodnoty.isNotEmpty() -> Text(
                text = stav.hodnoty.map { stringResource(R.string.teplota_format, it) }
                    .joinToString("  ·  "),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}