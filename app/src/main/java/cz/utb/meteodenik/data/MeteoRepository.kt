package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first: databáze je jediný zdroj pravdy. Čtení a obnova jsou dvě oddělené cesty,
 * které se potkají jen v databázi.
 */
interface MeteoRepository {

    /** ČTENÍ: živý pohled do databáze. Nikdy nevolá síť. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** OBNOVA: síť → zápis do databáze. null = úspěch, jinak důvod selhání. Data nevrací. */
    suspend fun obnovPocasi(): DuvodSelhani?

    suspend fun smazMesto(mesto: Mesto)
}
