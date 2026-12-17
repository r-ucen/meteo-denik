package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Stavová obálka: jediná funkce, která zná ViewModel.
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onZkusitZnovu = viewModel::obnov,
        onObnovit = viewModel::obnov,
        onPrepnoutJednotky = viewModel::prepniJednotku,
        onMestoKliknuto = onMestoKliknuto,      // o navigaci rozhoduje NavHost
        onSmazMesto = viewModel::smazMesto,
        modifier = modifier,
        nadSeznamem = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HistorieSekce()
                PraceSekce()
            }
        }
    )
}
