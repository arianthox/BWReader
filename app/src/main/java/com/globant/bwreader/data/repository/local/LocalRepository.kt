package com.globant.bwreader.data.repository.local

import android.content.Context
import androidx.lifecycle.LiveData
import com.globant.bwreader.data.repository.local.dao.SessionDao
import com.globant.bwreader.data.repository.local.dao.WaveDao
import com.globant.bwreader.data.repository.local.db.BrainWaveDatabase
import com.globant.bwreader.data.repository.local.model.SessionVO
import com.globant.bwreader.data.repository.local.model.WaveVO

/**
 * @author darwin.algarin
 */
class LocalRepository(context: Context) {

    private val waveDao: WaveDao
    private val sessionDao: SessionDao

    init {
        val database = BrainWaveDatabase.getWaveDatabase(context)
        waveDao = database.waveDao()
        sessionDao = database.sessionDao()
    }

    fun getAllUnSyncedWaves(): List<WaveVO> = waveDao.getAll()

    fun getCurrentSession(): SessionVO = sessionDao.getCurrentSession()

    suspend fun insert(waveVO: WaveVO) {
        waveDao.insert(waveVO)
    }

    suspend fun generateSession() {
        sessionDao.createSession(SessionVO())
    }

}