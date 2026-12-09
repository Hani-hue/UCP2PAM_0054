package com.example.ternakku.data.remote // Package konfigurasi jaringan dan API

import com.example.ternakku.BuildConfig // Berisi status DEBUG dari Gradle
import com.example.ternakku.data.local.SessionManager // Pengelola sesi untuk AuthInterceptor
import com.google.gson.GsonBuilder // Pembuat konfigurasi Gson custom
import okhttp3.OkHttpClient // HTTP client untuk Retrofit
import okhttp3.logging.HttpLoggingInterceptor // Pencatat ringkas request/response di Logcat saat debug
import retrofit2.Retrofit // Library utama REST API client
import retrofit2.converter.gson.GsonConverterFactory // Pengonversi JSON Retrofit menggunakan Gson
import java.util.concurrent.TimeUnit // Satuan waktu untuk konfigurasi timeout

// Singleton pembuat instance TernakkuApiService
object RetrofitClient {

    // Alamat dasar API backend (ubah IP ini sesuai perangkat: 10.0.2.2 untuk emulator, localhost untuk USB adb reverse, atau IP Wi-Fi laptop)
    private const val BASE_URL = "http://192.168.1.50:3000/api/v1/"

    // Membuat dan mengonfigurasi Retrofit beserta OkHttpClient
    fun createApiService(
        sessionManager: SessionManager, // Pengelola token sesi
        baseUrl: String = BASE_URL // Memakai konstanta BASE_URL di atas
    ): TernakkuApiService {
        // Mengatur logging HTTP yang aman tanpa mencetak password atau token
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            redactHeader("Authorization") // Menyembunyikan isi header token dari log
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC // Hanya log method, URL, dan status code saat debug
            } else {
                HttpLoggingInterceptor.Level.NONE // Matikan log jaringan pada versi release
            }
        }

        // Membangun OkHttpClient dengan interceptor dan batas waktu koneksi
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager)) // Pasang interceptor token JWT
            .addInterceptor(loggingInterceptor) // Pasang interceptor log aman
            .connectTimeout(15, TimeUnit.SECONDS) // Batas waktu menyambung ke server 15 detik
            .readTimeout(15, TimeUnit.SECONDS) // Batas waktu membaca respons 15 detik
            .writeTimeout(15, TimeUnit.SECONDS) // Batas waktu mengirim data 15 detik
            .build()

        val gson = GsonBuilder().serializeNulls().create() // Mengizinkan pengiriman nilai null (misal tanggal_lahir kosong)

        // Membangun instance Retrofit dan menghasilkan implementasi TernakkuApiService
        return Retrofit.Builder()
            .baseUrl(baseUrl) // Mengatur URL dasar API
            .client(okHttpClient) // Memakai OkHttpClient yang sudah dikonfigurasi
            .addConverterFactory(GsonConverterFactory.create(gson)) // Memakai Gson untuk konversi JSON
            .build()
            .create(TernakkuApiService::class.java) // Membuat implementasi interface API
    }
}
