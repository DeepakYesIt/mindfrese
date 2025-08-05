package com.mindfreeze.app.di

data class SessionExpiredEvent(
    val reason: String,
    val code: Int? = null
)