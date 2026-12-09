package com.example.ternakku.data.remote // Package konfigurasi jaringan dan API

import com.example.ternakku.data.model.DeleteResponse // Model respons hapus hewan
import com.example.ternakku.data.model.HewanCreateRequest // Model request tambah hewan
import com.example.ternakku.data.model.HewanDetailResponse // Model respons detail/tambah/edit hewan
import com.example.ternakku.data.model.HewanListResponse // Model respons daftar hewan
import com.example.ternakku.data.model.HewanUpdateRequest // Model request edit hewan
import com.example.ternakku.data.model.LoginRequest // Model request login
import com.example.ternakku.data.model.LoginResponse // Model respons login
import com.example.ternakku.data.model.RegisterRequest // Model request register
import com.example.ternakku.data.model.RegisterResponse // Model respons register
import retrofit2.http.Body // Anotasi pengirim body JSON
import retrofit2.http.DELETE // Anotasi HTTP DELETE
import retrofit2.http.GET // Anotasi HTTP GET
import retrofit2.http.POST // Anotasi HTTP POST
import retrofit2.http.PUT // Anotasi HTTP PUT
import retrofit2.http.Path // Anotasi parameter di URL path

// Interface Retrofit yang mendefinisikan semua endpoint backend Ternakku
interface TernakkuApiService {

    @POST("auth/register") // Endpoint mendaftarkan akun baru
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/login") // Endpoint login untuk mendapatkan JWT
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("hewan") // Endpoint mengambil seluruh data hewan
    suspend fun getAllHewan(): HewanListResponse

    @GET("hewan/{id}") // Endpoint mengambil detail satu hewan berdasarkan ID
    suspend fun getHewanById(@Path("id") id: Int): HewanDetailResponse

    @POST("hewan") // Endpoint menambahkan data hewan baru
    suspend fun createHewan(@Body request: HewanCreateRequest): HewanDetailResponse

    @PUT("hewan/{id}") // Endpoint memperbarui data hewan berdasarkan ID
    suspend fun updateHewan(
        @Path("id") id: Int, // ID hewan yang diubah
        @Body request: HewanUpdateRequest // Data baru hewan
    ): HewanDetailResponse

    @DELETE("hewan/{id}") // Endpoint menghapus hewan berdasarkan ID
    suspend fun deleteHewan(@Path("id") id: Int): DeleteResponse
}
