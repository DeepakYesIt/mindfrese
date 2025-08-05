package com.mindfreeze.app.di

import com.google.gson.JsonObject
import com.mindfreeze.app.massage.ErrorMassage
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiInterface {

    @FormUrlEncoded
    @POST(ErrorMassage.LOGIN)
    suspend fun loginApi(
        @Field("emailOrPhone") emailOrPhone: String?,
        @Field("password") password: String?,
        @Field("fcm_token") fcm: String?,
        @Field("device_type") deviceType: String?,
        ): Response<JsonObject>

    @FormUrlEncoded
    @POST(ErrorMassage.SignUpOtp)
    suspend fun singUpApi(
        @Field("emailOrPhone") emailOrPhone: String?
        ): Response<JsonObject>

    @FormUrlEncoded
    @POST(ErrorMassage.forgotSendOtp)
    suspend fun forgotApi(
        @Field("emailOrPhone") emailOrPhone: String?
        ): Response<JsonObject>

    @FormUrlEncoded
    @POST(ErrorMassage.verifyOtp)
    suspend fun resetPasswordApi(
        @Field("emailOrPhone") emailOrPhone: String?,
        @Field("otp") otp: String?,
        @Field("password") password: String?,
        @Field("password") rePassword: String?
        ): Response<JsonObject>

    @FormUrlEncoded
    @POST(ErrorMassage.support)
    suspend fun supportApi(
        @Field("name") name: String?,
        @Field("phone") phone: String?,
        @Field("email") email: String?,
        @Field("query") query: String?
        ): Response<JsonObject>


    @POST(ErrorMassage.myGameSHow)
    suspend fun myGameShowApi(): Response<JsonObject>


    @POST(ErrorMassage.logOut)
    suspend fun logOutApi(): Response<JsonObject>

    @POST(ErrorMassage.getProfile)
    suspend fun getProfileApi(): Response<JsonObject>

    @FormUrlEncoded
    @POST(ErrorMassage.SignupVerifyOtp)
    suspend fun singUpOtpVerifyApi(
        @Field("emailOrPhone") emailOrPhone: String?,
        @Field("password") password: String?,
        @Field("otp") otp: String?,
        @Field("fcm_token") fcm: String?,
        @Field("device_type") deviceType: String?,
        ): Response<JsonObject>


    @FormUrlEncoded
    @POST(ErrorMassage.upDateProfile)
    suspend fun upDateProfileApi(
        @Field("phone") phone: String?,
        @Field("name") name: String?,
        @Field("email") email: String?
    ): Response<JsonObject>


}