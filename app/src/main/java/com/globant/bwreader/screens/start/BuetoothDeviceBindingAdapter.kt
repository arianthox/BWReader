package com.globant.bwreader.screens.start

import android.bluetooth.BluetoothDevice.BOND_BONDED
import android.bluetooth.BluetoothDevice.BOND_BONDING
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.BindingAdapter
import com.globant.bwreader.R
import com.globant.bwreader.data.bluetooth.DeviceBt

@BindingAdapter("deviceName")
fun TextView.setDeviceName(item: DeviceBt?) {
    item?.let {
        text = item.name ?: item.address
    }
}

@BindingAdapter("imageIcon")
fun ImageView.setImageIcon(item: DeviceBt?) {
    item?.let {
        setImageResource(
            when (item.connectionStatus) {
                BOND_BONDED -> R.drawable.ic_bluetooth
                BOND_BONDING -> R.drawable.ic_bluetooth_searching
                else -> R.drawable.ic_bluetooth_disabled
            }
        )
    }
}