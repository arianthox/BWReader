package com.globant.bwreader.data.repository.local.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * @author darwin.algarin
 */
data class WaveFull(
    @Embedded val session: SessionVO,

    @Relation(
        parentColumn = "sessionId",
        entity = WaveVO::class,
        entityColumn = "sessionId"
    )
    val waves: List<WaveVO>
)