package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.model.Mesto

/** Veškerý stav obrazovky seznamu v jedné nemutovatelné třídě. */
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false,
    val nacitaSe: Boolean = false,
    val chyba: Int? = null            // identifikátor stringového zdroje, ne hotový text
)
