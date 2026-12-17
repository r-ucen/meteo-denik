package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /** Main-safe: blokující práce běží na [ioDispatcher], volající vlákna neřeší. */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d("Vlakna", "tydenniHistorie($nazevMesta) začátek: ${Thread.currentThread().name}")
        Thread.sleep(2000) // simulace blokující knihovny třetí strany, kterou nemůžeme přepsat
        Log.d("Vlakna", "tydenniHistorie($nazevMesta) konec: ${Thread.currentThread().name}")
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        List(7) { Random.nextDouble(-5.0, 28.0) }
    }
}