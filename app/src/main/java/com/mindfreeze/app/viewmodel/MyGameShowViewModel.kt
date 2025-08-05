package com.mindfreeze.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mindfreeze.app.apiresponsemodel.gameshowmodel.GameShowModel
import com.mindfreeze.app.apiresponsemodel.loginmodel.LoginModel
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.repository.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class MyGameShowViewModel @Inject constructor(private val repository: MainRepository) : ViewModel() {

    fun myGameShowRequest(): Flow<NetworkResult<GameShowModel>> {
        return repository.myGameShowRequest(GameShowModel::class.java)
    }

}
