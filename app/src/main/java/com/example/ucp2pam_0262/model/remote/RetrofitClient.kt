package com.example.ucp2pam_0262.model.remote

import android.content.Context
import com.example.ucp2pam_0262.model.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 mengarah ke localhost komputer host saat dijalankan di Android Emulator.
    // Jika menggunakan HP fisik, ganti dengan IP LAN laptop Anda (misal: http://192.168.1.10:3000/).
    private const val BASE_URL = "http://10.174.162.130:3000/"

    @Volatile
    private var apiService: TernakApiService? = null

    fun getApiService(context: Context): TernakApiService {
        return apiService ?: synchronized(this) {
            val tokenManager = TokenManager(context.applicationContext)
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            retrofit.create(TernakApiService::class.java).also { apiService = it }
        }
    }
}
