package com.globant.bwreader.data.repository.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.globant.bwreader.data.repository.local.model.WaveVO
import com.globant.bwreader.internal.DELETE_SYNC_FROM_WISH_WAVES
import com.globant.bwreader.internal.SELECT_ALL_FROM_WISH_WAVES

/**
 * @author darwin.algarin
 */
@Dao
interface WaveDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wave: WaveVO)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wave: List<WaveVO>)

    @Query(SELECT_ALL_FROM_WISH_WAVES)
    fun getAll(sync: Boolean = false): List<WaveVO>

    @Query(DELETE_SYNC_FROM_WISH_WAVES)
    fun deleteSync(sync: Boolean = true)


}
