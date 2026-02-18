package com.globant.bwreader.screens.start

import android.view.LayoutInflater
import android.view.ViewGroup
import com.globant.bwreader.data.bluetooth.DeviceBt
import com.globant.bwreader.databinding.ItemBluetoothDeviceBinding
import com.globant.bwreader.view.adapters.ItemBw
import com.globant.bwreader.view.adapters.ItemListAdapter
import com.globant.bwreader.view.adapters.ItemViewHolder

class BluetoothDevicesAdapter : ItemListAdapter<DeviceBt>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BluetoothDeviceViewHolder(parent)

    class BluetoothDeviceViewHolder(parent: ViewGroup) :
        ItemViewHolder<ItemBluetoothDeviceBinding, DeviceBt>(getBinding(parent)) {

        companion object {
            fun getBinding(parent: ViewGroup): ItemBluetoothDeviceBinding =
                ItemBluetoothDeviceBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
        }

        override fun initBinding(item: ItemBw) {
            binding?.device = item as DeviceBt
        }
    }
}