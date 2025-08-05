package com.mindfreeze.app.di

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object SessionEventBus {
    private val _sessionExpiredFlow = MutableSharedFlow<SessionExpiredEvent>(extraBufferCapacity = 1)
    val sessionExpiredFlow = _sessionExpiredFlow.asSharedFlow()

    fun emitSessionExpired(data: SessionExpiredEvent) {
        _sessionExpiredFlow.tryEmit(data)
    }
}