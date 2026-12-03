package com.example.flutterapp.data.api

import com.example.flutterapp.data.models.ListDetailsDto
import com.example.flutterapp.data.models.ListSummaryDto
import com.example.flutterapp.data.models.LoginRequest
import com.example.flutterapp.data.models.LoginResponse
import com.example.flutterapp.data.models.RegisterRequest
import com.example.flutterapp.data.models.RegisterResponse
import com.example.flutterapp.data.models.SendOtpRequest
import com.example.flutterapp.data.models.SendOtpResponse
import com.example.flutterapp.data.models.VerifyOtpRequest
import com.example.flutterapp.data.models.VerifyOtpResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CalleyApiService {
    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): Response<LoginResponse>

    @POST("auth/send-otp")
    suspend fun sendOtp(@Body req: SendOtpRequest): Response<SendOtpResponse>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body req: VerifyOtpRequest): Response<VerifyOtpResponse>

    @GET("list")
    suspend fun getList(@Query("userId") userId: String): Response<ListSummaryDto>

    @GET("list/{listId}")
    suspend fun getListDetails(@Path("listId") listId: String): Response<ListDetailsDto>
}
