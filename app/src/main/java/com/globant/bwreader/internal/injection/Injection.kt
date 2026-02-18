package com.globant.bwreader.internal.injection

import com.globant.bwreader.data.repository.remote.api.BwAPI
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * @author darwin.algarin
 */
object Injection {

    private fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            //.baseUrl("http://ngl7528dxu19.glx.corp.globant.com:8001/")
            .baseUrl("https://ngl7528dou01.dev.globant.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun provideWaveApi(): BwAPI {
        return provideRetrofit().create(BwAPI::class.java)
    }

}