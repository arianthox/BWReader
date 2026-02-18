package com.globant.bwreader.screens.start

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothAdapter.*
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothDevice.ACTION_BOND_STATE_CHANGED
import android.bluetooth.BluetoothDevice.ACTION_FOUND
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.work.*
import com.globant.bwreader.R
import com.globant.bwreader.data.jobs.SyncWaveWorker
import com.globant.bwreader.data.neurosky.NeuroSkyManager
import com.globant.bwreader.data.neurosky.RawDrawerProcessor
import com.globant.bwreader.data.repository.local.LocalRepository
import com.globant.bwreader.databinding.FragmentStartBinding
import com.neurosky.connection.DataType.BodyDataType.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class StartFragment : Fragment() {

    companion object {
        const val PERMISSIONS_REQUEST_ACCESS_COARSE_LOCATION = 1
        const val REQUEST_ENABLE_BT = 2
        const val TAG = "StartFragment"
        const val MSG_UPDATE_BAD_PACKET = 1001
        const val MSG_UPDATE_STATE = 1002
        const val TAG_SYNC_DATA = "SYNC_WAVES"
        const val SYNC_DATA_WORK_NAME = "WAVES_TO_SEND"
    }

    private lateinit var binding: FragmentStartBinding
    internal lateinit var viewModel: StartViewModel
    private lateinit var neuroSkyManager: NeuroSkyManager

    private val bluetoothDeviceFoundReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                ACTION_FOUND -> {
                    viewModel.onDeviceFound(intent)
                }
            }
        }
    }

    private val bluetoothStatusReceiver: BroadcastReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ACTION_STATE_CHANGED) {
                when (intent.getIntExtra(EXTRA_STATE, ERROR)) {
                    STATE_OFF -> {
                        viewModel.disableBluetoothDiscovery()
                    }
                    STATE_ON -> {
                        setupBluetooth()
                    }
                }
            }
        }
    }

    private val bluetoothPairReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ACTION_BOND_STATE_CHANGED) {
                viewModel.onDevicePairStatusChanged(
                    intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR),
                    intent.getIntExtra(
                        BluetoothDevice.EXTRA_PREVIOUS_BOND_STATE,
                        BluetoothDevice.ERROR
                    )
                )
            }
        }
    }
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private val linkDetectedHandler = LinkDetectedHandler()
    private val rawDrawerProcessor = RawDrawerProcessor(linkDetectedHandler)
    private lateinit var localRepository: LocalRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_start,
            container,
            false
        )
        viewModel = ViewModelProvider(this).get(StartViewModel::class.java)
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        localRepository = LocalRepository(requireContext())
        neuroSkyManager = NeuroSkyManager(rawDrawerProcessor, localRepository)

        val adapter =
            BluetoothDevicesAdapter().apply {
                setOnItemClickListener {
                    viewModel.onBluetoothDeviceClicked(it)
                }
            }
        binding.startRvDevices.adapter = adapter

        viewModel.devices.observe(viewLifecycleOwner, Observer {
            adapter.submitList(it)
        })
        viewModel.eventAnalyzeEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            enabled?.let {
                if (enabled) {
                    GlobalScope.async {
                        localRepository.generateSession()
                    }
                    neuroSkyManager.connect()
                } else {
                    neuroSkyManager.disconnect()
                }
                viewModel.onAnalyzeEnabledEventConsumed()
                syncData()
            }
        })
        viewModel.eventDiscoverEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            if (enabled) {
                if (viewModel.isBluetoothSetup()) {
                    viewModel.startBluetoothDiscovery()
                } else {
                    setupBluetooth()
                }
            } else {
                viewModel.clearDevices()
            }
        })
        viewModel.showSummaryEvent.observe(viewLifecycleOwner, Observer {
            if (it) {
                findNavController().navigate(R.id.action_startFragment_to_summaryFragment)
                viewModel.onShowWavesEventConsumed()
            }
        })

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            checkForPermissions()
        } else {
            setupBluetooth()
        }

        setupDrawView()

        // Register for broadcasts when a device is discovered.
        requireActivity().registerReceiver(bluetoothDeviceFoundReceiver, IntentFilter(ACTION_FOUND))

        // Register for broadcasts when bluetooth status is changed.
        val filter = IntentFilter(ACTION_STATE_CHANGED).apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
        }
        requireActivity().registerReceiver(bluetoothStatusReceiver, filter)

        // Register for broadcasts when bluetooth device pair status changes.
        requireActivity().registerReceiver(
            bluetoothPairReceiver,
            IntentFilter(ACTION_BOND_STATE_CHANGED)
        )

        syncData()
        return binding.root
    }

    override fun onStop() {
        super.onStop()
        neuroSkyManager.disconnect()
    }

    override fun onDestroy() {
        activity?.let {
            it.unregisterReceiver(bluetoothDeviceFoundReceiver)
            it.unregisterReceiver(bluetoothStatusReceiver)
            it.unregisterReceiver(bluetoothPairReceiver)
        }
        super.onDestroy()
    }

    private fun setupDrawView() {
        binding.startDwvWaves.setValue(2048, 4000, -4000)
    }

    fun updateWaveView(data: Int) {
        binding.startDwvWaves.updateData(data)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>, grantResults: IntArray
    ) {
        when (requestCode) {
            PERMISSIONS_REQUEST_ACCESS_COARSE_LOCATION -> {
                // If request is cancelled, the result arrays are empty.
                if ((grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED)) {
                    setupBluetooth()
                } else {
                    activity?.onBackPressed()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_ENABLE_BT -> {
                if (resultCode == Activity.RESULT_OK) {
                    viewModel.startBluetoothDiscovery()
                }
            }
        }
    }

    internal fun setupBluetooth() {
        val bluetoothAdapter: BluetoothAdapter = getDefaultAdapter()
        bluetoothAdapter.apply {
            viewModel.setBluetoothAdapter(this)
            if (!isEnabled) {
                this@StartFragment.bluetoothAdapter = this
                val enableBtIntent = Intent(ACTION_REQUEST_ENABLE)
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            } else {
                viewModel.startBluetoothDiscovery()
            }
        }
    }

    private fun checkForPermissions() {
        // Here, thisActivity is the current activity
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                ACCESS_COARSE_LOCATION
            ) != PERMISSION_GRANTED
        ) {
            // Permission is not granted
            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    ACCESS_COARSE_LOCATION
                )
            ) {
                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                Toast.makeText(
                    requireContext(),
                    "Bluetooth and location permissions are required so the app can work",
                    Toast.LENGTH_SHORT
                ).show()
                requestPermission()
            } else {
                // No explanation needed, we can request the permission.
                requestPermission()
            }
        } else {
            setupBluetooth()
        }
    }

    private fun requestPermission() {
        requestPermissions(
            arrayOf(ACCESS_COARSE_LOCATION),
            PERMISSIONS_REQUEST_ACCESS_COARSE_LOCATION
        )
    }

    inner class LinkDetectedHandler : Handler() {

        override fun handleMessage(msg: Message) {
            when (msg.what) {
                CODE_RAW -> updateWaveView(msg.arg1)
                CODE_HEATRATE -> Log.d(TAG, "Heat rate: ${msg.arg1}")
                CODE_POOR_SIGNAL -> Log.d(TAG, "Poor signal: ${msg.arg1}")
                MSG_UPDATE_BAD_PACKET -> Log.d(TAG, "Update bad packet: ${msg.arg1}")
                MSG_UPDATE_STATE -> Log.d(TAG, "Update state: ${msg.arg1}")
                else -> {
                    // Do nothing
                }
            }
            super.handleMessage(msg)
        }
    }

    private fun syncData() {

        val impWork: OneTimeWorkRequest = OneTimeWorkRequest.Builder(SyncWaveWorker::class.java)
            .addTag("tag")
            .build()

        WorkManager.getInstance(requireContext())
            .enqueue(impWork)
    }
}
