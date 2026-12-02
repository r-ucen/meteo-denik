package cz.utb.meteodenik.data

sealed interface VysledekSite<out T> {
    data class Uspech<out T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

/**
 * Důvody selhání pojmenované z pohledu aplikace, ne z pohledu knihovny.
 * UI podle nich vybírá text; datová vrstva nezná ani jeden string resource.
 */
enum class DuvodSelhani {
    BEZ_PRIPOJENI,       // telefon není na síti nebo neprošlo DNS
    SERVER_NEODPOVIDA,   // spojení stojí, odpověď nepřišla v limitu
    PRILIS_MNOHO_DOTAZU, // 429 – překročený limit API
    CHYBA_POZADAVKU,     // 4xx – chyba na naší straně, opakování nepomůže
    CHYBA_SERVERU,       // 5xx – chyba na jejich straně, opakování může pomoct
    NEPLATNA_ODPOVED,    // přišlo něco jiného než očekávaný JSON
    JINA_CHYBA_SITE      // ostatní IOException
}
