package com.grayy.ehustle.network

import com.grayy.ehustle.model.MpesaTokenResponse
import com.grayy.ehustle.model.StkPushRequest
import com.grayy.ehustle.model.StkPushResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface MpesaApi {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") authHeader: String
    ): Response<MpesaTokenResponse>

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun sendStkPush(
        @Header("Authorization") authHeader: String,
        @Body request: StkPushRequest
    ): Response<StkPushResponse>
}
