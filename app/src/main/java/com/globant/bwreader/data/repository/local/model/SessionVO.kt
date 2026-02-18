package com.globant.bwreader.data.repository.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.globant.bwreader.internal.SESSION_TABLE
import java.util.*

/**
 * @author darwin.algarin
 */
@Entity(tableName = SESSION_TABLE)
data class SessionVO (
    @PrimaryKey
    val sessionId: String = UUID.randomUUID().toString(),
    val dateSession: Date = Date(),
    val current: Boolean = true
)