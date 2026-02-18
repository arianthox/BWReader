package com.globant.bwreader.data.repository.remote

import android.Manifest.permission.READ_PHONE_STATE
import android.content.Context
import android.provider.Settings.Secure
import android.util.Log
import androidx.annotation.RequiresPermission
import com.globant.bwreader.data.repository.local.dao.SessionDao
import com.globant.bwreader.data.repository.local.dao.WaveDao
import com.globant.bwreader.data.repository.local.db.BrainWaveDatabase
import com.globant.bwreader.data.repository.remote.api.BwAPI
import com.globant.bwreader.data.repository.remote.model.WaveDTO
import com.globant.bwreader.internal.injection.Injection.provideWaveApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * @author darwin.algarin
 */
class RemoteRepository(
    private val context: Context,
    private val bwAPI: BwAPI = provideWaveApi(),
    private val deviceID: String = Secure.getString(context.contentResolver, Secure.ANDROID_ID)
) {

    private val waveDao: WaveDao
    private val sessionDao: SessionDao

    init {
        val database = BrainWaveDatabase.getWaveDatabase(context)
        waveDao = database.waveDao()
        sessionDao = database.sessionDao()
    }

    @RequiresPermission(READ_PHONE_STATE)
    fun syncWaves() {
        waveDao.deleteSync()
        val fullSessionInfo = sessionDao.getSessionAndWaves()
        bwAPI.sendWave(deviceID, sessionId = fullSessionInfo.session.sessionId, wave = fullSessionInfo.waves.map { WaveDTO(deviceID, it.waves) })
            .enqueue(object : Callback<ResponseBody> {
                override fun onFailure(call: Call<ResponseBody>?, t: Throwable?) {
                    Log.d("Error", t.toString())
                }

                override fun onResponse(
                    call: Call<ResponseBody>?,
                    response: Response<ResponseBody>?
                ) {
                    response?.run {
                        if (this.isSuccessful) {
                            GlobalScope.async {
                                waveDao.insert(fullSessionInfo.waves.map { it.copy(sync = true) })
                            }
                        }
                    }
                }
            })
    }

}
