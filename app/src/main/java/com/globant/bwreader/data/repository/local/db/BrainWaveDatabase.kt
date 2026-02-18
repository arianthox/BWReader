package com.globant.bwreader.data.repository.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.globant.bwreader.data.repository.local.converters.DateConverter
import com.globant.bwreader.data.repository.local.converters.ShortArrayConverter
import com.globant.bwreader.data.repository.local.dao.SessionDao
import com.globant.bwreader.data.repository.local.dao.WaveDao
import com.globant.bwreader.data.repository.local.model.SessionVO
import com.globant.bwreader.data.repository.local.model.WaveVO
import com.globant.bwreader.internal.DATABASE_NAME

/**
 * @author darwin.algarin
 */
@Database(entities = [WaveVO::class, SessionVO::class], version = 2)
@TypeConverters(value = [ShortArrayConverter::class, DateConverter::class])
abstract class BrainWaveDatabase : RoomDatabase() {

    abstract fun waveDao(): WaveDao

    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile
        private var INSTANCE: BrainWaveDatabase? = null

        fun getWaveDatabase(
            context: Context
        ): BrainWaveDatabase {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrainWaveDatabase::class.java,
                    DATABASE_NAME
                ).fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                return instance
            }
        }
    }
}