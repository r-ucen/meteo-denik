package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.StavPocasi

/**
 * Jediné místo, kde se z důvodu selhání stává text pro uživatele.
 * when bez else: přibude-li důvod, kompilátor nás donutí doplnit text.
 */
@StringRes
fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.chyba_bez_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.chyba_server_neodpovida
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.chyba_prilis_mnoho_dotazu
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.chyba_pozadavku
    DuvodSelhani.CHYBA_SERVERU -> R.string.chyba_serveru
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.chyba_neplatna_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.chyba_jina_site
}

/** Textový popis stavu počasí; UI podle výčtu vybírá text, číslo WMO nikdy nevidí. */
@StringRes
fun StavPocasi.textProUzivatele(): Int = when (this) {
    StavPocasi.JASNO -> R.string.stav_jasno
    StavPocasi.POLOJASNO -> R.string.stav_polojasno
    StavPocasi.ZATAZENO -> R.string.stav_zatazeno
    StavPocasi.MLHA -> R.string.stav_mlha
    StavPocasi.MRHOLENI -> R.string.stav_mrholeni
    StavPocasi.DEST -> R.string.stav_dest
    StavPocasi.SNEZENI -> R.string.stav_snezeni
    StavPocasi.PREHANKY -> R.string.stav_prehanky
    StavPocasi.BOURKA -> R.string.stav_bourka
    StavPocasi.NEZNAMY -> R.string.stav_neznamy
}
