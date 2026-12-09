package com.example.ternakku.navigation // Package pengaturan rute navigasi

// Daftar alamat (route) setiap halaman dalam aplikasi
sealed class Screen(val route: String) {
    data object SplashCheck : Screen("splash_check") // Halaman tunggu saat mengecek token awal
    data object Login : Screen("login") // Halaman masuk akun
    data object Register : Screen("register") // Halaman daftar akun baru
    data object Dashboard : Screen("dashboard") // Halaman utama setelah login
    data object Katalog : Screen("katalog") // Halaman daftar seluruh hewan ternak

    // Halaman detail hewan yang membutuhkan parameter hewanId
    data object DetailHewan : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId" // Membuat rute konkret berdasarkan ID hewan
    }

    // Halaman form yang dipakai bersama untuk Tambah (tanpa ID) dan Edit (dengan ID)
    data object FormHewan : Screen("form?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null): String {
            return if (hewanId == null) "form" else "form?hewanId=$hewanId" // Tanpa query berarti mode Tambah
        }
    }
}
