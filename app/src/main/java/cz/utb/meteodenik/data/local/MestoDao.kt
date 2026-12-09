package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    /** ČTENÍ = Flow (bez suspend). Room sám vydá novou hodnotu po každé změně tabulek. */
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    /** Jednorázové čtení (obnova v Repository) = suspend. */
    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    /** ZÁPIS = suspend. IGNORE: duplicitní název tiše nic neudělá a vrátí -1. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    /** Totéž měření (stejné město a čas) se podruhé neuloží. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ulozZaznam(zaznam: ZaznamEntity): Long

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)
}
