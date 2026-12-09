package cz.utb.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,    // rozhraní: ViewModel nezná Room ani Retrofit
    private val nastaveni: Nastaveni
) : ViewModel() {

    /** Stav, který nepatří do databáze: probíhá obnova? povedla se? */
    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    /** Tři nezávislé zdroje: databáze (Room), nastavení (DataStore) a stav akce (paměť). */
    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka,
        stavAkce
    ) { mesta, jednotka, akce ->
        MestaUiState(mesta = mesta, jednotka = jednotka, nacitaSe = akce.nacitaSe, chyba = akce.chyba)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)    // než přijde první řádek z databáze
    )

    init {
        obnov()
    }

    fun obnov() {
        if (stavAkce.value.nacitaSe) return          // už se načítá, druhý požadavek nevznikne
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            // Obnova nevrací data, jen důvod selhání. Data přijdou do UI z databáze.
            try {
                val chyba = repository.obnovPocasi()
                stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
            } finally {
                // I při zrušení korutiny, indikátor se nezasekne.
                stavAkce.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun smazMesto(mesto: Mesto) {
        viewModelScope.launch { repository.smazMesto(mesto) }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = if (uiState.value.jednotka == JednotkaTeploty.CELSIUS)
                JednotkaTeploty.FAHRENHEIT else JednotkaTeploty.CELSIUS
            nastaveni.nastavJednotku(nova)
        }
    }
}
