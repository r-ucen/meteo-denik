package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Falešné Repository: data jen předstírá, žádná síť ani databáze. */
class FakeMeteoRepository : MeteoRepository {
    val mesta = MutableStateFlow<List<MestoSPocasim>>(emptyList())
    var chybaObnovy: DuvodSelhani? = null        // test si nastaví; null = úspěch
    var pocetObnov = 0

    override fun sledujMesta(): Flow<List<MestoSPocasim>> = mesta

    override suspend fun obnovPocasi(): DuvodSelhani? {
        pocetObnov++
        return chybaObnovy
    }

    override suspend fun smazMesto(mesto: Mesto) {
        mesta.value = mesta.value.filterNot { it.mesto.id == mesto.id }
    }
}

class FakeNastaveni : Nastaveni {
    override val jednotka = MutableStateFlow(JednotkaTeploty.CELSIUS)
    override suspend fun nastavJednotku(jednotka: JednotkaTeploty) {
        this.jednotka.value = jednotka
    }
}
