package com.mindfreeze.app.repository

import com.mindfreeze.app.base.BaseRepository
import com.mindfreeze.app.di.ApiInterface
import com.mindfreeze.app.di.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MainRepositoryImpl @Inject constructor(private val api: ApiInterface) : MainRepository {

    override fun <T> logInRequest(
        emailOrPhone: String,
        password: String,
        fcm: String,
        deviceType: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.loginApi(emailOrPhone, password, fcm, deviceType) },
            modelClass = modelClass
        ))
    }

    override fun <T> upDateProfileRequest(
        phone: String,
        name: String,
        email: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.upDateProfileApi(phone, name, email) },
            modelClass = modelClass
        ))
    }

    override fun <T> singUpRequest(
        emailOrPhone: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.singUpApi(emailOrPhone) },
            modelClass = modelClass
        ))
    }

    override fun <T> forgotRequest(
        emailOrPhone: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.forgotApi(emailOrPhone) },
            modelClass = modelClass
        ))
    }

    override fun <T> resetPasswordRequest(
        emailOrPhone: String,
        otp: String,
        password: String,
        rePassword: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.resetPasswordApi(emailOrPhone,otp,password,rePassword) },
            modelClass = modelClass
        ))
    }

    override fun <T> supportRequest(
        name: String,
        phone: String,
        email: String,
        query: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.supportApi(name,phone,email,query) },
            modelClass = modelClass
        ))
    }

    override fun <T> myGameShowRequest(
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.myGameShowApi() },
            modelClass = modelClass
        ))
    }



    override fun <T> logOutRequest(modelClass: Class<T>): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.logOutApi() },
            modelClass = modelClass
        ))
    }

    override fun <T> getProfileRequest(modelClass: Class<T>): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.getProfileApi() },
            modelClass = modelClass
        ))
    }

    override fun <T> singUpOtpVerifyRequest(
        emailOrPhone: String,
        password: String,
        otp: String,
        fcm: String,
        deviceType: String,
        modelClass: Class<T>
    ): Flow<NetworkResult<T>> = flow {
        emit(BaseRepository.handleApiCall(
            apiCall = { api.singUpOtpVerifyApi(emailOrPhone, password, otp, fcm, deviceType) },
            modelClass = modelClass
        ))
    }
}
