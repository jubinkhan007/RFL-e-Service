package com.prgmis.libservice.utils

import com.prgmis.libservice.apis.ServiceV1
import com.prgmis.libservice.utils.Constant.BASE_TOKEN
import com.prgmis.libservice.utils.Constant.BASE_URL2
import com.prgmis.libservice.utils.Constant.USER_TOKEN
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ServiceClient2 {

    private val interceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor {
                val request = it.request().newBuilder().build()
                it.proceed(request)
            }.connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(interceptor)
            .addInterceptor(HeaderInterceptor()).build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder().baseUrl(BASE_URL2).client(httpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    }

    val api: ServiceV1 by lazy { retrofit.create(ServiceV1::class.java) }

    class HeaderInterceptor() : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val request: Request = chain.request().newBuilder().addHeader("base-token", BASE_TOKEN)
                .addHeader("user-token", USER_TOKEN).build()
            return chain.proceed(request)
        }
    }

}