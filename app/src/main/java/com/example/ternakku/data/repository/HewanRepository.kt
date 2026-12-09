package com.example.ternakku.data.repository // Package repository sebagai penghubung data ke ViewModel

import com.example.ternakku.data.model.Hewan // Model data seekor hewan
import com.example.ternakku.data.model.HewanCreateRequest // Model request tambah hewan
import com.example.ternakku.data.model.HewanUpdateRequest // Model request ubah hewan
import com.example.ternakku.data.remote.ApiErrorParser // Pengubah error API menjadi pesan teks
import com.example.ternakku.data.remote.TernakkuApiService // Interface endpoint API Retrofit

// Repository untuk operasi CRUD data hewan ke REST API
class HewanRepository(
    private val apiService: TernakkuApiService // Layanan API backend
) {
    // Mengambil seluruh daftar hewan dari backend
    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan() // Memanggil GET /hewan
            Result.success(response.data) // Kembalikan list hewan
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Kembalikan pesan error yang sudah diparsing
        }
    }

    // Mengambil detail satu hewan berdasarkan ID
    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id) // Memanggil GET /hewan/{id}
            val hewan = response.data // Mengambil objek hewan dari respons
                ?: return Result.failure(Exception("Data hewan tidak ditemukan.")) // Error jika data null
            Result.success(hewan) // Kembalikan objek hewan
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Kembalikan pesan error
        }
    }

    // Menambahkan data hewan baru ke backend
    suspend fun createHewan(request: HewanCreateRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request) // Memanggil POST /hewan
            val hewan = response.data // Mengambil data hewan yang baru dibuat
                ?: return Result.failure(Exception("Gagal membaca data hewan yang baru ditambahkan.")) // Error jika data null
            Result.success(hewan) // Kembalikan objek hewan baru
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Kembalikan pesan error
        }
    }

    // Memperbarui data hewan yang sudah ada
    suspend fun updateHewan(id: Int, request: HewanUpdateRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request) // Memanggil PUT /hewan/{id}
            val hewan = response.data // Mengambil data hewan hasil pembaruan
                ?: return Result.failure(Exception("Gagal membaca data hewan setelah pembaruan.")) // Error jika data null
            Result.success(hewan) // Kembalikan objek hewan terbaru
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Kembalikan pesan error
        }
    }

    // Menghapus data hewan berdasarkan ID
    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id) // Memanggil DELETE /hewan/{id}
            Result.success(response.message) // Kembalikan pesan sukses hapus dari server
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Kembalikan pesan error
        }
    }
}
