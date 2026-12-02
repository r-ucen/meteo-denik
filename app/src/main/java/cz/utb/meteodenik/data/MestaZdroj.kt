package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Seznam sledovaných měst, zatím jen v paměti. Teploty tu od lekce 11 nejsou –
 * dodává je MeteoRepository ze sítě. V lekci 12 seznam převezme databáze Room.
 */
object MestaZdroj {

    // Názvy měst a souřadnice jsou data, ne texty rozhraní.
    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
            Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    fun smaz(id: Int) {
        _mesta.update { seznam -> seznam.filterNot { mesto -> mesto.id == id } }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { mesto -> mesto.id == id }
}
