package com.globant.bwreader.data.jobs

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.globant.bwreader.data.repository.remote.RemoteRepository

/**
 * @author darwin.algarin
 */
class SyncWaveWorker(
    private val context: Context,
    private val workerParams: WorkerParameters
) : Worker(context, workerParams) {

    private val remoteRepository: RemoteRepository = RemoteRepository(context)

    @RequiresPermission(Manifest.permission.READ_PHONE_STATE)
    override fun doWork(): Result {
        remoteRepository.syncWaves()
        return Result.success()
    }
}