package com.prgmis.libservice.utils

import com.prgmis.libservice.apis.ServiceV1
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ServiceClientMain private constructor(private val baseUrl: String) {

    private val interceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder().addInterceptor {
            val request = it.request().newBuilder().build()
            it.proceed(request)
        }.connectTimeout(60, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS).addInterceptor(interceptor).build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder().baseUrl(baseUrl).client(httpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }

    val api: ServiceV1 by lazy { retrofit.create(ServiceV1::class.java) }

    companion object {
        fun create(baseUrl: String): ServiceClientMain {
            return ServiceClientMain(baseUrl)
        }
    }
}