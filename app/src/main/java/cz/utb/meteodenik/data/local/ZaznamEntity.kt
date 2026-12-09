package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/** Jedno uložené měření. V databázi jsou vždy stupně Celsia, přepočet na °F patří do UI. */
@Entity(
    tableName = "zaznamy",
    foreignKeys = [ForeignKey(
        entity = MestoEntity::class,
        parentColumns = ["id"],
        childColumns = ["mesto_id"],
        onDelete = ForeignKey.CASCADE      // smazané město smaže i svá měření
    )],
    // Unikátní dvojice (město, čas měření): Open-Meteo mění hodnotu jen po 15 minutách,
    // opakovaná obnova by jinak ukládala pořád stejné měření znovu. Index začíná mesto_id,
    // takže zároveň slouží jako index cizího klíče.
    indices = [Index(value = ["mesto_id", "zmereno_v"], unique = true)]
)
data class ZaznamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "mesto_id") val mestoId: Int,
    @ColumnInfo(name = "zmereno_v") val zmerenoV: LocalDateTime,
    @ColumnInfo(name = "teplota_c") val teplotaC: Double,
    @ColumnInfo(name = "vlhkost_procent") val vlhkostProcent: Int,
    @ColumnInfo(name = "vitr_kmh") val rychlostVetruKmH: Double,
    @ColumnInfo(name = "kod_stavu") val kodStavu: String
)
