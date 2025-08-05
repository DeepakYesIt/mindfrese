package com.mindfreeze.app.repository

import com.mindfreeze.app.di.NetworkResult
import kotlinx.coroutines.flow.Flow

interface MainRepository {

    fun <T> logInRequest(
        emailOrPhone: String,
        password: String,
        fcm: String,
        deviceType: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> upDateProfileRequest(
        phone: String,
        name: String,
        email: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> supportRequest(
        emailOrPhone: String,
        password: String,
        fcm: String,
        deviceType: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> myGameShowRequest(
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> singUpRequest(
        emailOrPhone: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> forgotRequest(
        emailOrPhone: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> resetPasswordRequest(
        emailOrPhone: String,
        otp: String,
        password: String,
        rePassword: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>

    fun <T> logOutRequest(modelClass: Class<T>): Flow<NetworkResult<T>>

    fun <T> getProfileRequest(modelClass: Class<T>): Flow<NetworkResult<T>>

    fun <T> singUpOtpVerifyRequest(
        emailOrPhone: String,
        password: String,
        otp: String,
        fcm: String,
        deviceType: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>>
}
