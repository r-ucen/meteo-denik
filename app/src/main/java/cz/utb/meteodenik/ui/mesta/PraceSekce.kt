package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

/** Plánování úloh WorkManageru a stav periodické úlohy. Context se bere tady, do ViewModelu nejde. */
@Composable
fun PraceSekce(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val ulohy by remember(context) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(modifier = modifier) {
        OutlinedButton(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
            Text(stringResource(R.string.prace_naplanovat_aktualizaci))
        }
        OutlinedButton(onClick = { Planovac.aktualizujHned(context) }) {
            Text(stringResource(R.string.prace_aktualizovat_hned))
        }
        OutlinedButton(onClick = { Planovac.naplanujHistorii(context, "Zlín") }) {
            Text(stringResource(R.string.prace_naplanovat_historii))
        }
        Text(
            text = stringResource(
                R.string.prace_stav_ulohy,
                ulohy.firstOrNull()?.state?.name ?: stringResource(R.string.prace_nenaplanovano)
            ),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}