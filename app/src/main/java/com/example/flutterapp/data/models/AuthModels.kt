package com.example.flutterapp.data.models

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    @SerializedName("_id") val id: String = "",
    val username: String = "",
    val email: String = ""
)

data class LoginResponse(
    val message: String? = null,
    val user: UserDto? = null
)

data class SendOtpRequest(
    val email: String
)

data class SendOtpResponse(
    val message: String? = null
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class VerifyOtpResponse(
    val message: String? = null
)
