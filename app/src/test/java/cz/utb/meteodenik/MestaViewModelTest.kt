package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {

    // viewModelScope běží na Dispatchers.Main, který na JVM počítače neexistuje.
    private val testovaciDispatcher = StandardTestDispatcher()

    @Before fun pred() = Dispatchers.setMain(testovaciDispatcher)
    @After fun po() = Dispatchers.resetMain()

    private val zlin = MestoSPocasim(
        Mesto(1, "Zlín", 49.2265, 17.6683),
        MeteoZaznam(LocalDateTime.of(2026, 8, 31, 14, 15), 24.3, 47, 11.5, StavPocasi.POLOJASNO)
    )

    @Test
    fun `pri chybe site se do stavu dostane duvod selhani`() = runTest {
        val fake = FakeMeteoRepository()
        fake.chybaObnovy = DuvodSelhani.BEZ_PRIPOJENI
        val viewModel = MestaViewModel(fake, FakeNastaveni())     // obyčejný konstruktor, žádný Hilt

        val odber = launch { viewModel.uiState.collect { } }      // bez sběratele WhileSubscribed nic nespustí
        runCurrent()                                              // proběhne obnov() z init i sběr

        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, viewModel.uiState.value.chyba)
        assertFalse(viewModel.uiState.value.nacitaSe)
        assertEquals(1, fake.pocetObnov)
        odber.cancel()                                            // sběr sám nikdy neskončí
    }

    @Test
    fun `neuspesna obnova neschova data z databaze`() = runTest {
        val fake = FakeMeteoRepository()
        fake.mesta.value = listOf(zlin)                           // "poslední data v databázi"
        fake.chybaObnovy = DuvodSelhani.BEZ_PRIPOJENI
        val viewModel = MestaViewModel(fake, FakeNastaveni())

        val odber = launch { viewModel.uiState.collect { } }
        runCurrent()

        assertEquals(listOf(zlin), viewModel.uiState.value.mesta)           // data zůstala
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, viewModel.uiState.value.chyba) // a je u nich hláška
        odber.cancel()
    }

    @Test
    fun `prepnuti jednotky se okamzite projevi ve stavu`() = runTest {
        val viewModel = MestaViewModel(FakeMeteoRepository(), FakeNastaveni())
        val odber = launch { viewModel.uiState.collect { } }
        runCurrent()
        assertEquals(JednotkaTeploty.CELSIUS, viewModel.uiState.value.jednotka)

        viewModel.prepniJednotku()
        runCurrent()

        assertEquals(JednotkaTeploty.FAHRENHEIT, viewModel.uiState.value.jednotka)
        odber.cancel()
    }
}
