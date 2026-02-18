package com.globant.bwreader.data.neurosky

import android.os.Handler
import co.anbora.neurosdk.data.BrainData
import co.anbora.neurosdk.processor.wave.INeuralWaveProcessor
import com.neurosky.connection.DataType.BodyDataType.CODE_RAW

/**
 * @author darwin.algarin
 */
class RawDrawerProcessor(
    private val handler: Handler
) : INeuralWaveProcessor {
    override fun onDataReceived(brainData: BrainData) {
        if (brainData.isRawData) {
            val msg = handler.obtainMessage().apply {
                what = CODE_RAW
                arg1 = brainData.data
                this.obj = brainData
            }
            handler.sendMessage(msg)
        }
    }
}