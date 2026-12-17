package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii() {
        if (_stav.value.nacitaSe) return
        // Nastaveno ještě před launch: druhé klepnutí už narazí na podmínku výše.
        _stav.value = HistorieUiState(nacitaSe = true)
        viewModelScope.launch {
            Log.d("Vlakna", "nactiHistorii před voláním zdroje: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie("Zlín")
                _stav.value = HistorieUiState(nacitaSe = false, hodnoty = hodnoty)
            } catch (e: CancellationException) {
                throw e     // zrušení se nesmí spolknout; musí být před catch (e: Exception)
            } catch (e: Exception) {
                _stav.value = HistorieUiState(nacitaSe = false, chyba = e.message ?: e.javaClass.simpleName)
            }
        }
    }
}