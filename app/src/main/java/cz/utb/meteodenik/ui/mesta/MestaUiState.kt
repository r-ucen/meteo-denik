package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

/**
 * Veškerý stav obrazovky seznamu v jedné nemutovatelné třídě. Které město je otevřené,
 * nese navigační cesta Detail(mestoId), proto tu není vybraneMestoId.
 */
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS,   // z DataStore
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null      // enum, texty patří do strings.xml
)
