package com.globant.bwreader.data.repository.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey
import com.globant.bwreader.internal.WAVE_TABLE

/**
 * @author darwin.algarin
 */
@Entity(tableName = WAVE_TABLE, foreignKeys = [
    ForeignKey(entity = SessionVO::class,
        parentColumns = ["sessionId"],
        childColumns = ["sessionId"],
        onDelete = CASCADE)
], indices = [
    Index(value = ["sessionId"])
])
data class WaveVO(
    @PrimaryKey(autoGenerate = true)
    val waveId: Long? = null,
    val waves: ShortArray = shortArrayOf(),
    val sessionId: String,
    val sync: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WaveVO

        if (waveId != other.waveId) return false
        if (!waves.contentEquals(other.waves)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = waveId.hashCode()
        result = 31 * result + waves.contentHashCode()
        return result
    }
}