package com.prgmis.libservice.utils

import com.prgmis.libservice.apis.ServiceV1
import com.prgmis.libservice.utils.Constant.BASE_URL
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ServiceClient {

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
        Retrofit.Builder().baseUrl(BASE_URL).client(httpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }

    val api: ServiceV1 by lazy { retrofit.create(ServiceV1::class.java) }

}