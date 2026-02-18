package com.globant.bwreader.application

import android.app.Application
import com.facebook.stetho.Stetho

/**
 * @author darwin.algarin
 */
class BwReaderApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Stetho.initializeWithDefaults(this)
    }
}