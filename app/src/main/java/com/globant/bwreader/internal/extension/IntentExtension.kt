package com.globant.bwreader.internal.extension

import com.globant.bwreader.data.bluetooth.DeviceBt

/**
 * @author darwin.algarin
 */

fun MutableList<DeviceBt>.findPosByAddress(address: String): Int {
    var pos = 0
    while (pos < this.size && this[pos].address != address) {
        pos++
    }

    return if (pos < this.size) pos else -1
}