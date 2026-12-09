package com.example.ternakku.data.repository // Package repository sebagai penghubung data ke ViewModel

import com.example.ternakku.data.local.SessionManager // Pengelola penyimpanan token di DataStore
import com.example.ternakku.data.local.UserSession // Data class informasi sesi pengguna
import com.example.ternakku.data.model.LoginRequest // Model body request login
import com.example.ternakku.data.model.LoginResponse // Model respons login
import com.example.ternakku.data.model.RegisterRequest // Model body request register
import com.example.ternakku.data.model.RegisterResponse // Model respons register
import com.example.ternakku.data.remote.ApiErrorParser // Pengubah error API menjadi pesan teks
import com.example.ternakku.data.remote.TernakkuApiService // Interface endpoint API Retrofit
import kotlinx.coroutines.flow.Flow // Aliran data reaktif status sesi
import kotlinx.coroutines.flow.SharedFlow // Aliran event sesi kedaluwarsa

// Repository untuk menangani autentikasi dan pengelolaan sesi pengguna
class AuthRepository(
    private val apiService: TernakkuApiService, // Layanan API backend
    private val sessionManager: SessionManager // Penyimpan sesi lokal DataStore
) {
    val sessionFlow: Flow<UserSession?> = sessionManager.sessionFlow // Memantau status login pengguna
    val sessionExpiredEvent: SharedFlow<Unit> = sessionManager.sessionExpiredEvent // Memantau event token ditolak

    // Mengirim data registrasi akun baru ke backend
    suspend fun register(
        username: String, // Nama pengguna
        email: String, // Alamat email
        password: String // Password akun
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register( // Memanggil endpoint POST /auth/register
                RegisterRequest(
                    username = username.trim(), // Hapus spasi di awal/akhir username
                    email = email.trim().lowercase(), // Rapikan dan kecilkan huruf email
                    password = password // Kirim password apa adanya ke backend
                )
            )
            Result.success(response) // Kembalikan hasil sukses
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Ubah error menjadi pesan ramah pengguna
        }
    }

    // Mengirim login dan menyimpan token JWT jika berhasil
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login( // Memanggil endpoint POST /auth/login
                LoginRequest(
                    email = email.trim().lowercase(), // Rapikan dan kecilkan huruf email
                    password = password // Kirim password ke backend untuk dicocokkan
                )
            )
            val token = response.token // Mengambil token JWT dari respons
            val user = response.user // Mengambil data user dari respons
            if (token.isNullOrBlank() || user == null) { // Pastikan token dan data user ada
                return Result.failure(Exception("Respons login tidak valid dari server.")) // Gagalkan jika respons tidak lengkap
            }
            sessionManager.saveSession( // Simpan token dan data user ke DataStore
                token = token, // Simpan JWT
                userId = user.id, // Simpan UUID user
                username = user.username // Simpan username
            )
            Result.success(response) // Kembalikan hasil login sukses
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseErrorMessage(e))) // Ubah error menjadi pesan ramah pengguna
        }
    }

    // Menghapus token dan data user saat pengguna logout
    suspend fun logout() {
        sessionManager.clearSession() // Bersihkan data sesi dari DataStore
    }
}
