package cz.utb.meteodenik.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

private const val TAG = "Cyklus"

@Composable
fun DetailObrazovka(mesto: String, teplota: Double) {
    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(text = mesto, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = if (teplota.isNaN()) {
                    stringResource(R.string.teplota_chybi)
                } else {
                    stringResource(R.string.detail_souhrn, mesto, teplota)
                }
            )
            SdiletTlacitko(mesto = mesto, teplota = teplota)
        }
    }
}

@Composable
fun SdiletTlacitko(mesto: String, teplota: Double) {
    val context = LocalContext.current
    val textNaSdileni = stringResource(R.string.sdileny_text, mesto, teplota)

    Button(onClick = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, textNaSdileni)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        try {
            context.startActivity(shareIntent)
            Log.d(TAG, "DetailObrazovka  sdileni spousteno")
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "DetailObrazovka  chyba sdileni", e)
        }
    }) {
        Text(stringResource(R.string.sdilet_zaznam))
    }
}
