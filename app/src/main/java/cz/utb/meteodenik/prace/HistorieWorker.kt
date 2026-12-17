package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlin.coroutines.cancellation.CancellationException

/** Stáhne týdenní historii města z inputData, výstupem je počet stažených dnů. */
@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        val mesto = inputData.getString(KLIC_MESTO) ?: return Result.failure()
        Log.i(TAG, "Spouštím pro město $mesto (pokus ${runAttemptCount + 1})")
        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)
            Log.i(TAG, "Hotovo, staženo dnů: ${hodnoty.size}")
            Result.success(workDataOf(KLIC_POCET_DNU to hodnoty.size))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val opakovat = runAttemptCount < 3
            Log.w(TAG, "Selhalo (${e.message}), ${if (opakovat) "retry" else "failure"}")
            if (opakovat) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val TAG = "HistorieWorker"
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
    }
}