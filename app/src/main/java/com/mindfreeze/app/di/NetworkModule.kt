package com.mindfreeze.app.di

import android.content.Context
import android.util.Log
import com.mindfreeze.app.BuildConfig
import com.mindfreeze.app.massage.ErrorMassage
import com.mindfreeze.app.repository.MainRepository
import com.mindfreeze.app.repository.MainRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Singleton
    @Provides
    fun mindFreezeApiInterFace(retrofit: Retrofit.Builder, okHttpClient: OkHttpClient): ApiInterface {
        return  retrofit
            .client(okHttpClient)
            .build()
            .create(ApiInterface::class.java)
    }

    @Provides
    @Singleton
    fun mindFreezeRepository(api:ApiInterface): MainRepository {
        return MainRepositoryImpl(api)
    }


    @Singleton
    @Provides
    fun mindFreezeAuthAuthenticator(@ApplicationContext context: Context): AuthInterceptor {
        return AuthInterceptor(context)
    }

    @Singleton
    @Provides
    fun mindFreezeOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor { message -> Log.d("RetrofitLog", message) }
        if (BuildConfig.DEBUG) {
            loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        }else{
            loggingInterceptor.level = HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain -> // Corrected lambda syntax
                val response = chain.proceed(chain.request())
                Log.d("@@@@@@@@", "response: ${response.code}") // Use Kotlin string interpolation
                // If the server responds with a 401 Unauthorized, handle logout
                if (response.code == 401) {
                    SessionEventBus.emitSessionExpired(SessionExpiredEvent(response.message, 401))
                }
                response // Return the response
            }
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun customerRetrofitBuilder(): Retrofit.Builder = Retrofit.Builder()
        .baseUrl(ErrorMassage.URL)
        .addConverterFactory(GsonConverterFactory.create())
}