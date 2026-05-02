package com.cropguard.ai.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO representing login or registration request payload.
 */
data class AuthRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * DTO representing registration-specific request payload.
 */
data class RegisterRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("password") val password: String
)

/**
 * DTO representing authentication response payload with tokens.
 */
data class AuthResponseDto(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("user") val user: UserDto
)

/**
 * DTO representing user data returned from the backend.
 */
data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String?
)

/**
 * DTO for requesting a password reset code.
 */
data class ForgotPasswordRequestDto(
    @SerializedName("email") val email: String
)

/**
 * DTO for resetting password with OTP.
 */
data class ResetPasswordRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("newPassword") val newPassword: String
)

