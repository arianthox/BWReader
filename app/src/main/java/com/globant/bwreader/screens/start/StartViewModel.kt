package com.globant.bwreader.screens.start

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothDevice.*
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.globant.bwreader.data.bluetooth.DeviceBt
import com.globant.bwreader.internal.DEVICE_NAME_FILTER
import com.globant.bwreader.internal.DEVICE_NAME_FILTER_ENABLED
import com.globant.bwreader.mvvm.BaseViewModel


class StartViewModel : BaseViewModel() {

    private var bluetoothAdapter: BluetoothAdapter? = null

    private var _eventAnalyzeEnabled = MutableLiveData<Boolean>()
    val eventAnalyzeEnabled: LiveData<Boolean> get() = _eventAnalyzeEnabled

    private var _eventDiscoverEnabled = MutableLiveData<Boolean>()
    val eventDiscoverEnabled: LiveData<Boolean> get() = _eventDiscoverEnabled

    private var _devices = MutableLiveData<List<DeviceBt>>()
    val devices: LiveData<List<DeviceBt>> get() = _devices

    private var _discoverEnabledStatus = MutableLiveData<Boolean>()
    val discoverEnabledStatus: LiveData<Boolean> get() = _discoverEnabledStatus

    private var _showSummaryEvent = MutableLiveData(false)
    val showSummaryEvent: LiveData<Boolean> get() = _showSummaryEvent

    private var deviceBeingPairedUnpaired: DeviceBt? = null

    init {
        _eventAnalyzeEnabled.value = false
        _discoverEnabledStatus.value = false
    }

    fun onAnalyzeEnabledChanged(checked: Boolean) {
        _eventAnalyzeEnabled.value = checked
    }

    fun onDiscoverEnabledChanged(checked: Boolean) {
        _eventDiscoverEnabled.value = checked
    }

    fun onBluetoothDeviceClicked(device: DeviceBt) = pairUnPairDevice(device)

    fun onWavesClicked() {
        _showSummaryEvent.value = true
    }

    private fun pairUnPairDevice(device: DeviceBt) {
        if (deviceBeingPairedUnpaired == null) {
            if (device.isPaired()) {
                val function = device.bluetoothDevice.javaClass.getMethod("removeBond")
                function.invoke(device.bluetoothDevice)
            } else {
                device.bluetoothDevice.createBond()
            }

            deviceBeingPairedUnpaired = device
        }
    }

    fun startBluetoothDiscovery() {
        if (_eventDiscoverEnabled.value == true) {
            bluetoothAdapter?.startDiscovery()
        }
    }

    fun onDeviceFound(intent: Intent) {
        val bluetoothDevice: BluetoothDevice? = intent.getParcelableExtra(EXTRA_DEVICE)
        bluetoothDevice?.let {
            if (DEVICE_NAME_FILTER_ENABLED) {
                if (!it.name.isNullOrEmpty() && it.name.contains(DEVICE_NAME_FILTER)) {
                    addDevice(it)
                }
            } else {
                addDevice(it)
            }
        }
    }

    private fun addDevice(device: BluetoothDevice) {
        val result: MutableMap<String, DeviceBt> = mutableMapOf()
        if (devices.value != null) {
            result.putAll(_devices.value!!.map { device.address to it })
        }
        result[device.address] = DeviceBt(device, device.bondState)
        _devices.value = result.values.toList()
    }

    private fun removeDevice(device: DeviceBt) {
        val result: MutableSet<DeviceBt> = mutableSetOf()
        if (devices.value != null) {
            result.addAll(_devices.value!!)
        }
        result.remove(device)
        _devices.value = result.toList()
    }

    fun clearDevices() {
        if (!_devices.value.isNullOrEmpty()) {
            _devices.value = listOf()
        }

        bluetoothAdapter?.cancelDiscovery()
    }

    fun disableBluetoothDiscovery() {
        clearDevices()
        _eventDiscoverEnabled.value = false
        _discoverEnabledStatus.value = false
        bluetoothAdapter = null
    }

    fun onDevicePairStatusChanged(currentState: Int, previousState: Int) {
        if (currentState == BOND_BONDED && previousState == BOND_BONDING
            || currentState == BOND_NONE && previousState == BOND_BONDED
            || currentState == BOND_NONE && previousState == BOND_BONDING
        ) {
            removeDevice(deviceBeingPairedUnpaired!!)
            addDevice(deviceBeingPairedUnpaired!!.bluetoothDevice)
            deviceBeingPairedUnpaired = null
        } else if (currentState == BOND_BONDING && previousState == BOND_NONE) {
            removeDevice(deviceBeingPairedUnpaired!!)
            addDevice(deviceBeingPairedUnpaired!!.bluetoothDevice)
        }
    }

    fun setBluetoothAdapter(bluetoothAdapter: BluetoothAdapter?) {
        this.bluetoothAdapter = bluetoothAdapter
    }

    fun isBluetoothSetup(): Boolean {
        return bluetoothAdapter != null
    }

    fun onAnalyzeEnabledEventConsumed() {
        _eventAnalyzeEnabled.value = null
    }

    fun onShowWavesEventConsumed() {
        _showSummaryEvent.value = false
    }
}