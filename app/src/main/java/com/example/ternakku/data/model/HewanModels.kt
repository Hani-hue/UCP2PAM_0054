package com.example.ternakku.data.model // Package model data request dan response API

import com.google.gson.annotations.SerializedName // Anotasi untuk mencocokkan nama field JSON

// Model data seekor hewan sesuai respons backend
data class Hewan(
    val id: Int, // ID unik hewan dari database
    val nama: String, // Nama hewan ternak
    val jenis: String, // Jenis hewan (misal: Sapi, Kambing)
    @SerializedName("tanggal_lahir") // Menyesuaikan nama JSON "tanggal_lahir" ke properti Kotlin
    val tanggalLahir: String? = null, // Tanggal lahir format YYYY-MM-DD (boleh kosong/null)
    val harga: Int, // Harga hewan dalam rupiah
    val status: String = "tersedia" // Status hewan ("tersedia" atau "terjual")
)

// Body request untuk menambah hewan baru (tanpa status agar pakai default backend)
data class HewanCreateRequest(
    val nama: String, // Nama hewan yang ditambahkan
    val jenis: String, // Jenis hewan yang ditambahkan
    @SerializedName("tanggal_lahir") // Nama field JSON di backend
    val tanggalLahir: String? = null, // Tanggal lahir (null jika dikosongkan)
    val harga: Int // Harga hewan (> 0)
)

// Body request untuk mengubah data hewan termasuk statusnya
data class HewanUpdateRequest(
    val nama: String, // Nama hewan terbaru
    val jenis: String, // Jenis hewan terbaru
    @SerializedName("tanggal_lahir") // Nama field JSON di backend
    val tanggalLahir: String? = null, // Tanggal lahir terbaru (null jika dikosongkan)
    val harga: Int, // Harga terbaru
    val status: String // Status terbaru ("tersedia" atau "terjual")
)

// Format respons JSON untuk daftar hewan (GET /hewan)
data class HewanListResponse(
    val success: Boolean, // Penanda apakah request berhasil
    val message: String, // Pesan dari server
    val data: List<Hewan> = emptyList() // Daftar objek hewan
)

// Format respons JSON untuk satu data hewan (GET /:id, POST, PUT)
data class HewanDetailResponse(
    val success: Boolean, // Penanda apakah request berhasil
    val message: String, // Pesan dari server
    val data: Hewan? = null // Objek detail hewan
)

// Format respons JSON untuk hapus hewan (DELETE /:id)
data class DeleteResponse(
    val success: Boolean, // Penanda apakah penghapusan berhasil
    val message: String // Pesan konfirmasi hapus dari server
)
