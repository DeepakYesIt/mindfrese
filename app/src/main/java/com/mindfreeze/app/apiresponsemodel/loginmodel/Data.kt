package com.mindfreeze.app.apiresponsemodel.loginmodel

data class Data(
    val email: String,
    val phone_number: String,
    val profile_pic: String,
    val profile_status: Boolean,
    val name: String,
    val otp: String,
    val token: String
)