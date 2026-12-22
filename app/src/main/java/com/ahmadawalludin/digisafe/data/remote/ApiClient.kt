package com.ahmadawalludin.digisafe.data.remote

import android.content.Context
import android.content.pm.ApplicationInfo
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Membuat OkHttp + Retrofit untuk [ApiService]. Dipanggil sekali oleh [ApiProvider]. */
internal object ApiClient {

    fun createService(context: Context, baseUrl: String = ApiConfig.BASE_URL): ApiService {
        val builder = OkHttpClient.Builder()
            .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)

        // Log hanya saat aplikasi debug, dan hanya baris permintaan/kode (tanpa isi),
        // jadi kata sandi tidak ikut tercatat. Header Authorization disamarkan.
        val debuggable = context.applicationContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (debuggable) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }

        return Retrofit.Builder()
            .baseUrl(ApiConfig.normalizeBaseUrl(baseUrl))
            .client(builder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
