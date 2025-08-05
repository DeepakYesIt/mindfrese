package com.mindfreeze.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.repository.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: MainRepository) : ViewModel() {

    fun logInRequest(
        emailOrPhone: String,
        password: String,
        fcm: String,
        deviceType: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.logInRequest(emailOrPhone, password, fcm, deviceType, LoginModel::class.java)
    }

    fun singUpRequest(
        emailOrPhone: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.singUpRequest(emailOrPhone, LoginModel::class.java)
    }

    fun forgotRequest(
        emailOrPhone: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.forgotRequest(emailOrPhone, LoginModel::class.java)
    }

    fun resetPasswordRequest(
        emailOrPhone: String,
        otp: String,
        password: String,
        rePassword: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.resetPasswordRequest(emailOrPhone,otp,password,rePassword,LoginModel::class.java)
    }

    fun singUpOtpVerifyRequest(
        emailOrPhone: String,
        password: String,
        otp: String,
        fcm: String,
        deviceType: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.singUpOtpVerifyRequest(emailOrPhone, password, otp, fcm, deviceType, LoginModel::class.java)
    }
}
