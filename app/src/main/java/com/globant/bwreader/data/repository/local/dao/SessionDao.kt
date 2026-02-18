package com.globant.bwreader.data.repository.local.dao

import androidx.room.*
import com.globant.bwreader.data.repository.local.model.SessionVO
import com.globant.bwreader.data.repository.local.model.WaveFull
import com.globant.bwreader.internal.DELETE_ALL_SESSIONS
import com.globant.bwreader.internal.SELECT_CURRENT_SESSION

/**
 * @author darwin.algarin
 */
@Dao
interface SessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionVO)

    @Query(SELECT_CURRENT_SESSION)
    fun getCurrentSession(): SessionVO

    @Query(DELETE_ALL_SESSIONS)
    fun deleteSync()

    @Query(SELECT_CURRENT_SESSION)
    fun getSessionAndWaves(): WaveFull

    @Transaction
    suspend fun createSession(session: SessionVO) {
        deleteSync()
        insert(session)
    }

}