package com.globant.bwreader.data.neurosky

import android.util.Log
import co.anbora.neurosdk.NeuroSDK
import co.anbora.neurosdk.processor.wave.INeuralWaveProcessor
import co.anbora.neurosdk.processor.wave.RawDataProcessor
import com.globant.bwreader.data.repository.local.LocalRepository
import com.globant.bwreader.data.repository.local.model.WaveVO
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import java.util.*


/**
 * @author darwin.algarin
 */

class NeuroSkyManager(
    neuralProcessor: INeuralWaveProcessor,
    localRepository: LocalRepository
) {

    private var neuroSky: NeuroSDK = NeuroSDK.Builder()
        .addWaveProcessor(RawDataProcessor {
            Log.d("Neuro SDK", Arrays.toString(it))
            GlobalScope.async {
                val session = localRepository.getCurrentSession()
                localRepository.insert(WaveVO(waves = it, sessionId = session.sessionId))
            }
        })
        .addWaveProcessor(neuralProcessor)
        .build().apply {
            this.startConsoleLog()
        }

    fun connect(){
        neuroSky.connect()
    }

    fun disconnect() {
        neuroSky.disconnect()
    }
}
