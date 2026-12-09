package cz.utb.meteodenik.ui.mesta

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty

/** Přepočet patří do UI: v databázi jsou vždy stupně Celsia. */
@Composable
fun formatTeplota(stupneC: Double, jednotka: JednotkaTeploty): String {
    val hodnota = when (jednotka) {
        JednotkaTeploty.CELSIUS -> stupneC
        JednotkaTeploty.FAHRENHEIT -> stupneC * 9.0 / 5.0 + 32.0
    }
    val symbol = if (jednotka == JednotkaTeploty.CELSIUS) "°C" else "°F"
    return stringResource(R.string.teplota_s_jednotkou, hodnota, symbol)
}

@Composable
fun Teplota(stupneC: Double, jednotka: JednotkaTeploty, modifier: Modifier = Modifier) {
    Text(text = formatTeplota(stupneC, jednotka), modifier = modifier)
}
