package com.globant.bwreader.data.repository.remote.model

/**
 * @author darwin.algarin
 */
data class WaveDTO(val deviceId: String, val bufferRawEeg: ShortArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WaveDTO

        if (deviceId != other.deviceId) return false
        if (!bufferRawEeg.contentEquals(other.bufferRawEeg)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = deviceId.hashCode()
        result = 31 * result + bufferRawEeg.contentHashCode()
        return result
    }
}