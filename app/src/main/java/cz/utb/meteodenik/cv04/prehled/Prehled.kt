package cz.utb.meteodenik.cv04.prehled

import java.util.Locale

data class Mesto(
    val nazev: String,
    val teplota: Double
)

fun Double.jakoCelsia(): String = String.format(Locale.ROOT, "%.1f C", this)

sealed interface Stav {
    data object Nacitani : Stav
    data object Chyba : Stav
    data object Prazdno : Stav
    data class Hotovo(val mesta: List<Mesto>) : Stav
}

class Prehled(private val stav: Stav) {
    constructor(mesta: List<Mesto>) : this(
        if (mesta.isEmpty()) Stav.Prazdno else Stav.Hotovo(mesta)
    )

    fun textStavu(): String = when (stav) {
        Stav.Nacitani -> "Načítám…"
        Stav.Chyba -> "Chyba"
        Stav.Prazdno -> "Nic tu není"
        is Stav.Hotovo -> "Měst: ${stav.mesta.size}"
    }

    fun nejteplejsi(): Mesto? = when (stav) {
        is Stav.Hotovo -> stav.mesta.maxByOrNull { it.teplota }
        Stav.Nacitani, Stav.Chyba, Stav.Prazdno -> null
    }

    fun vypis() {
        if (stav is Stav.Hotovo) {
            for (m in stav.mesta) {
                println("${m.nazev}: ${m.teplota.jakoCelsia()}")
            }
        }
        println(textStavu())
        nejteplejsi()?.let { nej ->
            println("Nejtepleji: ${nej.nazev} (${nej.teplota.jakoCelsia()})")
        }
    }
}

fun main() {
    val p = Prehled(
        listOf(
            Mesto("Zlín", 21.4),
            Mesto("Brno", 23.0),
            Mesto("Otrokovice", 20.9)
        )
    )
    p.vypis()
}
