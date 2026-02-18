package com.globant.bwreader.data.repository.remote.api

import com.globant.bwreader.data.repository.remote.model.WaveDTO
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * @author darwin.algarin
 */
interface BwAPI {

    @POST("/api/core-engine/packet/raw/receive/{deviceId}/{sessionId}")
    fun sendWave(@Path("deviceId") deviceId: String, @Path("sessionId") sessionId: String, @Body wave: List<WaveDTO>): Call<ResponseBody>

}