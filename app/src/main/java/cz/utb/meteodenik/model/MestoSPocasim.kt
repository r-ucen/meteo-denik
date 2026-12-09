package cz.utb.meteodenik.model

/** Město a jeho poslední známé měření. Je v doméně, protože ho musí umět vyrobit datová vrstva. */
data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null      // null = pro toto město zatím není měření
)
