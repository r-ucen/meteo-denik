package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Soukromý zapisovatelný stav; ven jde jen čtecí StateFlow s výslovným typem.
    private val _jeDuplikat = MutableStateFlow(false)

    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, vybraneMestoId, _jeDuplikat) { seznam, vybraneId, duplikat ->
            MestaUiState(mesta = seznam, vybraneMestoId = vybraneId, jeDuplikat = duplikat)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            // Skutečná počáteční hodnota, aby se při prvním snímku neukázal prázdný seznam.
            initialValue = MestaUiState(
                mesta = MestaZdroj.mesta.value,
                vybraneMestoId = savedStateHandle[KLIC_VYBRANE_MESTO]
            )
        )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    /** Vrací true, když se město opravdu přidalo (UI podle toho vyprázdní pole). */
    fun pridejMesto(nazev: String): Boolean {
        val cistyNazev = nazev.trim()
        if (cistyNazev.isEmpty()) return false          // prázdný vstup se ignoruje
        val uzExistuje = MestaZdroj.mesta.value.any { mesto ->
            mesto.nazev.trim().equals(cistyNazev, ignoreCase = true)
        }
        if (uzExistuje) {
            _jeDuplikat.value = true
            return false
        }
        MestaZdroj.pridej(cistyNazev)
        return true
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (savedStateHandle.get<Int?>(KLIC_VYBRANE_MESTO) == id) {
            savedStateHandle[KLIC_VYBRANE_MESTO] = null
        }
    }

    /** Chyba duplikátu platí jen do chvíle, než uživatel začne text měnit. */
    fun zrusChybuDuplikatu() {
        _jeDuplikat.value = false
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")
    }
}
