package com.mindfreeze.app.apiresponsemodel.loginmodel

data class LoginModel(
    val code: Int,
    val `data`: Data?,
    val message: String,
    val status: Boolean,
    val user_id: String
)