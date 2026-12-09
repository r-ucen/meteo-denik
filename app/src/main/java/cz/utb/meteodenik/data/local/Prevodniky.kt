package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

/** SQLite neumí datum, ukládáme ho jako text ISO-8601 ("2026-08-31T14:05"); řadí se jako čas. */
class Prevodniky {
    @TypeConverter fun casNaText(cas: LocalDateTime?): String? = cas?.toString()
    @TypeConverter fun textNaCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
