package com.example.ternakku.data.model // Package model data request dan response API

// Data yang dikirim saat pengguna mendaftar akun baru
data class RegisterRequest(
    val username: String, // Username pendaftar
    val email: String, // Email pendaftar
    val password: String // Password pendaftar (dikirim ke backend untuk di-hash)
)

// Data user yang dikembalikan backend setelah registrasi berhasil
data class RegisterUserData(
    val id: String, // UUID pengguna baru
    val username: String, // Username terdaftar
    val email: String // Email terdaftar
)

// Format respons JSON dari endpoint POST /auth/register
data class RegisterResponse(
    val message: String, // Pesan status registrasi
    val data: RegisterUserData? = null // Data pengguna yang baru dibuat
)

// Data yang dikirim saat pengguna melakukan login
data class LoginRequest(
    val email: String, // Email akun
    val password: String // Password akun
)

// Data ringkas user yang dikembalikan saat login berhasil
data class LoginUserData(
    val id: String, // UUID pengguna
    val username: String // Username pengguna
)

// Format respons JSON dari endpoint POST /auth/login
data class LoginResponse(
    val message: String, // Pesan status login
    val token: String? = null, // Token JWT untuk akses endpoint terproteksi
    val user: LoginUserData? = null // Informasi pengguna yang login
)
