package com.grayy.ehustle.viewmodel

import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grayy.ehustle.model.StkPushRequest
import com.grayy.ehustle.network.MpesaApi
import com.grayy.ehustle.network.MpesaConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class MpesaViewModel : ViewModel() {

    private val _stkPushState = MutableStateFlow<MpesaState>(MpesaState.Idle)
    val stkPushState: StateFlow<MpesaState> = _stkPushState

    private val api: MpesaApi by lazy {
        Retrofit.Builder()
            .baseUrl(MpesaConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MpesaApi::class.java)
    }

    fun initiateStkPush(phoneNumber: String, amount: String) {
        viewModelScope.launch {
            _stkPushState.value = MpesaState.Loading
            try {
                // 1. Get Access Token
                val authHeader = "Basic " + Base64.encodeToString(
                    "${MpesaConfig.CONSUMER_KEY}:${MpesaConfig.CONSUMER_SECRET}".toByteArray(),
                    Base64.NO_WRAP
                )
                val tokenResponse = api.getAccessToken(authHeader)

                if (tokenResponse.isSuccessful && tokenResponse.body() != null) {
                    val token = tokenResponse.body()!!.accessToken
                    
                    // 2. Prepare STK Push Request
                    val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
                    val password = Base64.encodeToString(
                        "${MpesaConfig.BUSINESS_SHORT_CODE}${MpesaConfig.PASSKEY}$timestamp".toByteArray(),
                        Base64.NO_WRAP
                    )

                    val request = StkPushRequest(
                        businessShortCode = MpesaConfig.BUSINESS_SHORT_CODE,
                        password = password,
                        timestamp = timestamp,
                        transactionType = "CustomerPayBillOnline",
                        amount = amount.toIntOrNull() ?: 1,
                        partyA = phoneNumber,
                        partyB = MpesaConfig.BUSINESS_SHORT_CODE,
                        phoneNumber = phoneNumber,
                        callBackUrl = MpesaConfig.CALLBACK_URL,
                        accountReference = "EHustle Payment",
                        transactionDesc = "Payment for services"
                    )

                    // 3. Send STK Push
                    val stkResponse = api.sendStkPush("Bearer $token", request)
                    if (stkResponse.isSuccessful) {
                        _stkPushState.value = MpesaState.Success(stkResponse.body()?.customerMessage ?: "Success")
                    } else {
                        _stkPushState.value = MpesaState.Error("STK Push Failed: ${stkResponse.message()}")
                    }
                } else {
                    _stkPushState.value = MpesaState.Error("Failed to get Access Token")
                }
            } catch (e: Exception) {
                _stkPushState.value = MpesaState.Error("Error: ${e.localizedMessage}")
            }
        }
    }

    fun resetState() {
        _stkPushState.value = MpesaState.Idle
    }
}

sealed class MpesaState {
    object Idle : MpesaState()
    object Loading : MpesaState()
    data class Success(val message: String) : MpesaState()
    data class Error(val message: String) : MpesaState()
}
