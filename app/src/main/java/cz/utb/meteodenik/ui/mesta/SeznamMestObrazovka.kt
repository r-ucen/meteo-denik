package cz.utb.meteodenik.ui.mesta

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Stavová obálka: jediná funkce, která zná ViewModel.
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onZkusitZnovu = { viewModel.obnov(vynutit = true) },
        onObnovit = { viewModel.obnov(vynutit = true) },
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)       // id do SavedStateHandle
            onMestoKliknuto(id)            // a o navigaci rozhodne NavHost
        },
        onSmazMesto = viewModel::smazMesto,
        modifier = modifier
    )
}
