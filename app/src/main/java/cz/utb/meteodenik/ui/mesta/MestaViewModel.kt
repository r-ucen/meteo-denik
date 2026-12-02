package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Dočasně přes globální singleton. V lekci 12 sem Hilt vloží repository konstruktorem.
    private val repository: MeteoRepository = Repozitare.meteo

    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = vychoziMesta(),     // města z MestaZdroj, zatím bez počasí
            vybraneMestoId = savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO)
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        obnov()
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
        _uiState.update { it.copy(vybraneMestoId = id) }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        _uiState.update { stav ->
            stav.copy(
                mesta = stav.mesta.filterNot { it.mesto.id == id },
                vybraneMestoId = stav.vybraneMestoId.takeUnless { it == id }
            )
        }
        if (savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO) == id) {
            savedStateHandle[KLIC_VYBRANE_MESTO] = null
        }
    }

    /** vynutit = true obejde cache Repository (uživatel výslovně žádá nová data). */
    fun obnov(vynutit: Boolean = false) {
        if (_uiState.value.nacitaSe) return          // už se načítá, druhý požadavek nevznikne

        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                var prvniChyba: DuvodSelhani? = null
                val doplnena = _uiState.value.mesta.map { radek ->
                    when (val vysledek = repository.aktualniPocasi(radek.mesto, vynutit)) {
                        is VysledekSite.Uspech -> radek.copy(pocasi = vysledek.data)
                        is VysledekSite.Selhani -> {
                            Log.w("Sit", "Selhání ${radek.mesto.nazev}: ${vysledek.duvod}")
                            if (prvniChyba == null) prvniChyba = vysledek.duvod
                            radek               // už načtená data se při chybě neschovávají
                        }
                    }
                }
                // Výsledky se zapisují do AKTUÁLNÍHO seznamu: město smazané během
                // načítání se tak nevrátí.
                val podleId = doplnena.associateBy { it.mesto.id }
                _uiState.update { stav ->
                    stav.copy(
                        mesta = stav.mesta.map { podleId[it.mesto.id] ?: it },
                        chyba = prvniChyba
                    )
                }
            } finally {
                // Proběhne i při chybě a při zrušení korutiny, indikátor se nezasekne.
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }

    private fun vychoziMesta(): List<MestoSPocasim> =
        MestaZdroj.mesta.value.map { mesto -> MestoSPocasim(mesto) }   // počasí zatím null
}
