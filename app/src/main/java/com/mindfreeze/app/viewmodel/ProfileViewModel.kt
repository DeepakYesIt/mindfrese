package com.mindfreeze.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.repository.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repository: MainRepository) : ViewModel() {


    fun logOutRequest(): Flow<NetworkResult<LoginModel>> {
        return repository.logOutRequest(LoginModel::class.java)
    }

    fun getProfileRequest(): Flow<NetworkResult<LoginModel>> {
        return repository.getProfileRequest(LoginModel::class.java)
    }

    fun upDateProfileRequest(
        phone: String,
        name: String,
        email: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.upDateProfileRequest(phone, name, email, LoginModel::class.java)
    }

    fun forgotRequest(
        emailOrPhone: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.forgotRequest(emailOrPhone, LoginModel::class.java)
    }


}
