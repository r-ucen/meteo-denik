package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.mesta.SeznamMestObrazovka

@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            // navController zná jen tento soubor; obrazovky dostanou jen lambdy.
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true      // dvojklik nevloží detail na zásobník dvakrát
                    }
                }
            )
        }
        composable<Detail> {
            DetailObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
