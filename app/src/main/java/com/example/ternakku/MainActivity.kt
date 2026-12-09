package com.example.ternakku // Nama package utama aplikasi

import android.os.Bundle // Menyimpan state saat Activity dibuat ulang
import androidx.activity.ComponentActivity // Kelas dasar Activity untuk Jetpack Compose
import androidx.activity.compose.setContent // Menghubungkan Activity dengan tampilan Compose
import androidx.activity.enableEdgeToEdge // Mengaktifkan tampilan layar penuh sampai area status bar
import androidx.lifecycle.viewmodel.compose.viewModel // Helper untuk mengambil ViewModel di Compose
import com.example.ternakku.data.local.SessionManager // Pengelola penyimpanan token di DataStore
import com.example.ternakku.data.remote.RetrofitClient // Pembuat koneksi HTTP Retrofit ke backend
import com.example.ternakku.data.repository.AuthRepository // Repository untuk login, register, logout
import com.example.ternakku.data.repository.HewanRepository // Repository untuk CRUD data hewan
import com.example.ternakku.navigation.TernakkuNavGraph // Pengatur perpindahan antar halaman
import com.example.ternakku.ui.theme.TernakkuTheme // Tema warna dan huruf aplikasi Ternakku
import com.example.ternakku.viewmodel.AuthViewModel // ViewModel pengelola autentikasi
import com.example.ternakku.viewmodel.HewanViewModel // ViewModel pengelola katalog hewan
import com.example.ternakku.viewmodel.TernakkuViewModelFactory // Factory pembuat ViewModel

// Activity utama yang pertama kali dijalankan saat aplikasi dibuka
class MainActivity : ComponentActivity() {
    // Fungsi yang dipanggil sistem saat Activity dibuat
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Memanggil inisialisasi bawaan ComponentActivity
        enableEdgeToEdge() // Membuat layout tampil penuh hingga tepi layar

        val sessionManager = SessionManager(applicationContext) // Membuat pengelola sesi DataStore
        val apiService = RetrofitClient.createApiService(sessionManager) // Membuat layanan API Retrofit
        val authRepository = AuthRepository(apiService, sessionManager) // Menyiapkan repository autentikasi
        val hewanRepository = HewanRepository(apiService) // Menyiapkan repository data hewan
        val viewModelFactory = TernakkuViewModelFactory(authRepository, hewanRepository) // Menyiapkan factory ViewModel

        // Menentukan tampilan UI berbasis Jetpack Compose
        setContent {
            // Menerapkan tema hijau peternakan Ternakku
            TernakkuTheme {
                val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory) // Membuat atau mengambil AuthViewModel
                val hewanViewModel: HewanViewModel = viewModel(factory = viewModelFactory) // Membuat atau mengambil HewanViewModel

                // Menampilkan grafik navigasi utama aplikasi
                TernakkuNavGraph(
                    authViewModel = authViewModel, // Mengirim AuthViewModel ke navigasi
                    hewanViewModel = hewanViewModel // Mengirim HewanViewModel ke navigasi
                )
            }
        }
    }
}
