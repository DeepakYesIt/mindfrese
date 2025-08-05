package com.mindfreeze.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.repository.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class SupportViewModel @Inject constructor(private val repository: MainRepository) : ViewModel() {

    fun supportRequest(
        name: String,
        phone: String,
        email: String,
        query: String
    ): Flow<NetworkResult<LoginModel>> {
        return repository.supportRequest(name, phone, email, query, LoginModel::class.java)
    }

}
