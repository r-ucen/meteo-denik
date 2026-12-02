package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val sirka: Double,     // bez souřadnic se API zeptat nelze
    val delka: Double
)
