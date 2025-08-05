package com.mindfreeze.app.base

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mindfreeze.app.di.NetworkResult
import com.mindfreeze.app.massage.ErrorMassage
import retrofit2.Response

// Place the helper function here
class BaseRepository {
    companion object{
        suspend fun <T> handleApiCall(
            apiCall: suspend () -> Response<JsonObject>,
            modelClass: Class<T>
        ): NetworkResult<T> {
            return try {
                val response = apiCall()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val model = Gson().fromJson(Gson().toJson(body), modelClass)
                        NetworkResult.Success(model)
                    } else {
                        NetworkResult.Error(ErrorMassage.serverError)
                    }
                } else {
                    NetworkResult.Error(ErrorMassage.serverError)
                }
            } catch (e: Exception) {
                NetworkResult.Error(e.message.toString())
            }
        }
    }
}
