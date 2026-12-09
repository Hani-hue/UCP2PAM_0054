package com.example.ternakku.navigation // Package pengaturan navigasi aplikasi

import androidx.compose.foundation.layout.Box // Wadah penata posisi elemen
import androidx.compose.foundation.layout.fillMaxSize // Mengisi seluruh ukuran layar
import androidx.compose.material3.CircularProgressIndicator // Indikator loading berputar
import androidx.compose.runtime.Composable // Anotasi fungsi UI Compose
import androidx.compose.runtime.LaunchedEffect // Menjalankan efek samping saat state berubah
import androidx.compose.runtime.getValue // Delegasi membaca nilai State
import androidx.compose.ui.Alignment // Penentu perataan posisi di dalam Box
import androidx.compose.ui.Modifier // Pengatur ukuran dan gaya komponen Compose
import androidx.lifecycle.compose.collectAsStateWithLifecycle // Mengambil StateFlow secara aman sesuai lifecycle
import androidx.navigation.NavHostController // Pengontrol perpindahan halaman Navigation Compose
import androidx.navigation.NavType // Penentu tipe data argumen navigasi
import androidx.navigation.compose.NavHost // Wadah utama daftar layar navigasi
import androidx.navigation.compose.composable // Mendaftarkan satu rute halaman di NavHost
import androidx.navigation.compose.currentBackStackEntryAsState // Memantau rute halaman yang sedang aktif
import androidx.navigation.compose.rememberNavController // Membuat dan mengingat NavController
import androidx.navigation.navArgument // Mendefinisikan argumen pada rute navigasi
import com.example.ternakku.ui.auth.LoginScreen // Layar Login
import com.example.ternakku.ui.auth.RegisterScreen // Layar Register
import com.example.ternakku.ui.dashboard.DashboardScreen // Layar Dashboard
import com.example.ternakku.ui.hewan.DetailHewanScreen // Layar Detail Hewan
import com.example.ternakku.ui.hewan.FormHewanScreen // Layar Form Tambah/Edit Hewan
import com.example.ternakku.ui.hewan.KatalogScreen // Layar Katalog Hewan
import com.example.ternakku.viewmodel.AuthViewModel // ViewModel autentikasi
import com.example.ternakku.viewmodel.HewanViewModel // ViewModel hewan
import com.example.ternakku.viewmodel.SessionState // Kondisi status sesi login

// Pengatur seluruh alur navigasi aplikasi berdasarkan status login pengguna
@Composable
fun TernakkuNavGraph(
    authViewModel: AuthViewModel, // ViewModel untuk memantau login/register/sesi
    hewanViewModel: HewanViewModel, // ViewModel untuk data hewan
    navController: NavHostController = rememberNavController() // Pengendali navigasi
) {
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle() // Mengamati status sesi dari DataStore
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle() // Mengamati state layar login/register
    val hewanUiState by hewanViewModel.uiState.collectAsStateWithLifecycle() // Mengamati state data hewan
    val backStackEntry by navController.currentBackStackEntryAsState() // Mengambil entry layar yang sedang tampil
    val currentRoute = backStackEntry?.destination?.route // Mengambil nama rute yang sedang aktif

    // Otomatis mengarahkan layar setiap kali status sesi (Loading / Authenticated / Unauthenticated) berubah
    LaunchedEffect(sessionState) {
        when (sessionState) {
            SessionState.Loading -> Unit // Tunggu sampai pengecekan DataStore selesai
            SessionState.Unauthenticated -> {
                hewanViewModel.clearAllData() // Kosongkan data hewan saat sesi berakhir/logout
                if (currentRoute != Screen.Login.route && currentRoute != Screen.Register.route) { // Jika sedang di layar terproteksi
                    navController.navigate(Screen.Login.route) { // Pindah ke Login
                        popUpTo(0) { inclusive = true } // Hapus semua riwayat layar agar tidak bisa tekan Back
                    }
                }
            }
            is SessionState.Authenticated -> {
                // Jika baru selesai cek sesi atau baru login/register, arahkan ke Dashboard
                if (currentRoute == null ||
                    currentRoute == Screen.SplashCheck.route ||
                    currentRoute == Screen.Login.route ||
                    currentRoute == Screen.Register.route
                ) {
                    hewanViewModel.loadHewan() // Muat data hewan untuk ringkasan dashboard & katalog
                    navController.navigate(Screen.Dashboard.route) { // Pindah ke Dashboard
                        popUpTo(0) { inclusive = true } // Hapus riwayat layar login
                    }
                }
            }
        }
    }

    // Wadah definisi semua rute halaman
    NavHost(
        navController = navController, // Pengendali navigasi yang dipakai
        startDestination = Screen.SplashCheck.route // Mulai dari pengecekan sesi agar layar tidak berkedip
    ) {
        // Rute 1: Layar tunggu pengecekan sesi awal
        composable(Screen.SplashCheck.route) {
            Box(
                modifier = Modifier.fillMaxSize(), // Penuhi seluruh layar
                contentAlignment = Alignment.Center // Taruh spinner di tengah layar
            ) {
                CircularProgressIndicator() // Tampilkan loading putar
            }
        }

        // Rute 2: Layar Login
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authUiState, // Kirim state login
                onLoginClick = authViewModel::login, // Jalankan login saat tombol diklik
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route) // Pindah ke halaman daftar
                },
                onClearMessage = authViewModel::clearMessages // Bersihkan pesan saat input berubah
            )
        }

        // Rute 3: Layar Register
        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authUiState, // Kirim state register
                onRegisterClick = authViewModel::register, // Jalankan register saat tombol diklik
                onRegisterSuccessNavigate = {
                    authViewModel.consumeRegisterSuccess() // Reset status sukses register
                    navController.popBackStack() // Kembali ke halaman Login setelah daftar berhasil
                },
                onNavigateBack = {
                    navController.popBackStack() // Kembali ke halaman Login
                },
                onClearMessage = authViewModel::clearMessages // Bersihkan pesan saat input berubah
            )
        }

        // Rute 4: Layar Dashboard
        composable(Screen.Dashboard.route) {
            val username = (sessionState as? SessionState.Authenticated)?.session?.username ?: "Peternak" // Ambil username pengguna yang login
            DashboardScreen(
                username = username, // Kirim nama user untuk sapaan
                hewanUiState = hewanUiState, // Kirim state ringkasan hewan
                onRefresh = { hewanViewModel.loadHewan(isRefresh = true) }, // Muat ulang data hewan
                onNavigateToKatalog = {
                    navController.navigate(Screen.Katalog.route) // Buka halaman katalog
                },
                onNavigateToAddHewan = {
                    navController.navigate(Screen.FormHewan.createRoute()) // Buka form tambah hewan
                },
                onLogout = authViewModel::logout, // Jalankan logout saat dikonfirmasi
                onConsumeSuccessMessage = hewanViewModel::consumeSuccessMessage // Hapus pesan Snackbar setelah tampil
            )
        }

        // Rute 5: Layar Katalog Hewan
        composable(Screen.Katalog.route) {
            KatalogScreen(
                uiState = hewanUiState, // Kirim state daftar, filter, loading, error
                onSearchQueryChange = hewanViewModel::onSearchQueryChange, // Ubah kata pencarian
                onStatusFilterChange = hewanViewModel::onStatusFilterChange, // Ubah filter status
                onRefresh = { hewanViewModel.loadHewan(isRefresh = true) }, // Refresh katalog dari server
                onItemClick = { id ->
                    navController.navigate(Screen.DetailHewan.createRoute(id)) // Buka detail hewan sesuai ID
                },
                onAddClick = {
                    navController.navigate(Screen.FormHewan.createRoute()) // Buka form tambah hewan
                },
                onNavigateBack = {
                    navController.popBackStack() // Kembali ke Dashboard
                },
                onConsumeSuccessMessage = hewanViewModel::consumeSuccessMessage // Hapus pesan Snackbar setelah tampil
            )
        }

        // Rute 6: Layar Detail Hewan dengan argumen hewanId bertipe Int
        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType }) // Definisikan parameter hewanId
        ) { entry ->
            val hewanId = entry.arguments?.getInt("hewanId") ?: return@composable // Ambil ID hewan dari argumen rute
            DetailHewanScreen(
                hewanId = hewanId, // Kirim ID hewan
                uiState = hewanUiState, // Kirim state detail hewan
                onLoadDetail = hewanViewModel::loadHewanDetail, // Muat detail hewan dari API
                onEditClick = { id ->
                    navController.navigate(Screen.FormHewan.createRoute(id)) // Buka form mode Edit
                },
                onDeleteConfirm = hewanViewModel::deleteHewan, // Hapus hewan saat dikonfirmasi
                onNavigateBack = {
                    navController.popBackStack() // Kembali ke katalog
                },
                onDeleteSuccessNavigateBack = {
                    hewanViewModel.consumeNavigateBack() // Reset flag kembali
                    navController.popBackStack() // Kembali ke katalog setelah hapus sukses
                },
                onConsumeSuccessMessage = hewanViewModel::consumeSuccessMessage // Hapus pesan Snackbar setelah tampil
            )
        }

        // Rute 7: Layar Form Hewan (Tambah jika hewanId = -1, Edit jika hewanId > 0)
        composable(
            route = Screen.FormHewan.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType // Tipe parameter ID adalah angka bulat
                    defaultValue = -1 // Nilai default -1 artinya mode Tambah Hewan
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getInt("hewanId") ?: -1 // Ambil argumen hewanId
            val hewanId = if (rawId > 0) rawId else null // Jika lebih dari 0 berarti mode Edit
            val existingHewan = if (hewanId != null) { // Jika mode Edit, cari data hewan untuk mengisi form
                hewanUiState.selectedHewan?.takeIf { it.id == hewanId }
                    ?: hewanUiState.hewanList.find { it.id == hewanId }
            } else {
                null // Mode Tambah tidak butuh data awal
            }

            FormHewanScreen(
                hewanId = hewanId, // ID hewan (null jika Tambah)
                existingHewan = existingHewan, // Data lama untuk isi form Edit
                uiState = hewanUiState, // State submit dan error form
                onSubmitCreate = hewanViewModel::createHewan, // Fungsi simpan hewan baru
                onSubmitUpdate = hewanViewModel::updateHewan, // Fungsi simpan perubahan hewan
                onSuccessNavigateBack = {
                    hewanViewModel.consumeNavigateBack() // Reset flag kembali
                    navController.popBackStack() // Kembali ke halaman sebelumnya
                },
                onNavigateBack = {
                    navController.popBackStack() // Kembali tanpa menyimpan
                },
                onClearFormState = hewanViewModel::clearFormState // Bersihkan error form saat layar ditutup
            )
        }
    }
}
