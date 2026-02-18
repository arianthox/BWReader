package com.globant.bwreader.data.bluetooth

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothDevice.BOND_BONDED
import com.globant.bwreader.view.adapters.ItemBw
import com.globant.bwreader.view.adapters.ItemBw.ItemType
import com.globant.bwreader.view.adapters.ItemBw.ItemType.BODY

/**
 * @author darwin.algarin
 */
data class DeviceBt(
    val bluetoothDevice: BluetoothDevice,
    var connectionStatus: Int
) : ItemBw, Comparable<DeviceBt> {

    init {
        connectionStatus = bluetoothDevice.bondState
    }

    val name: String? get() = bluetoothDevice.name

    val address: String get() = bluetoothDevice.address

    override fun compareTo(other: DeviceBt): Int {
        return other.name?.let { this.bluetoothDevice.name?.compareTo(it) }!!
    }

    fun isPaired() = bluetoothDevice.bondState == BOND_BONDED

    override val id: String
        get() = name ?: address

    override val type: ItemType
        get() = BODY

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DeviceBt

        if (bluetoothDevice != other.bluetoothDevice) return false
        if (connectionStatus != other.connectionStatus) return false

        return true
    }

    override fun hashCode(): Int {
        var result = bluetoothDevice.hashCode()
        result = 31 * result + connectionStatus
        return result
    }
}