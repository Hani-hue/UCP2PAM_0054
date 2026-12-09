package com.example.ternakku.viewmodel // Package ViewModel untuk logika tampilan (MVVM)

import androidx.lifecycle.ViewModel // Kelas dasar ViewModel Android
import androidx.lifecycle.viewModelScope // Scope coroutine milik ViewModel
import com.example.ternakku.data.model.Hewan // Model data seekor hewan
import com.example.ternakku.data.model.HewanCreateRequest // Model request tambah hewan
import com.example.ternakku.data.model.HewanUpdateRequest // Model request edit hewan
import com.example.ternakku.data.repository.HewanRepository // Repository CRUD hewan
import kotlinx.coroutines.flow.MutableStateFlow // Penampung state yang bisa diperbarui
import kotlinx.coroutines.flow.StateFlow // State read-only untuk diamati UI
import kotlinx.coroutines.flow.asStateFlow // Mengubah MutableStateFlow menjadi StateFlow
import kotlinx.coroutines.flow.update // Pembaruan state secara aman
import kotlinx.coroutines.launch // Menjalankan tugas asynchronous
import java.text.SimpleDateFormat // Alat untuk memvalidasi format tanggal YYYY-MM-DD
import java.util.Locale // Penentu aturan format tanggal standar (US)

// Pilihan filter status hewan pada halaman katalog
enum class StatusFilter(val label: String, val apiValue: String?) {
    ALL("Semua", null), // Menampilkan semua status
    TERSEDIA("Tersedia", "tersedia"), // Hanya hewan tersedia
    TERJUAL("Terjual", "terjual") // Hanya hewan terjual
}

// Kumpulan seluruh state UI untuk dashboard, katalog, detail, dan form hewan
data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(), // Daftar seluruh hewan dari server
    val selectedHewan: Hewan? = null, // Data hewan yang sedang dibuka di detail/edit
    val searchQuery: String = "", // Kata kunci pencarian nama/jenis
    val statusFilter: StatusFilter = StatusFilter.ALL, // Filter status yang sedang aktif
    val isLoading: Boolean = false, // Loading awal saat mengambil katalog
    val isRefreshing: Boolean = false, // Loading saat pengguna refresh katalog
    val isDetailLoading: Boolean = false, // Loading saat mengambil detail satu hewan
    val isSubmitting: Boolean = false, // Loading saat simpan, ubah, atau hapus hewan
    val errorMessage: String? = null, // Pesan error untuk dashboard/katalog/detail
    val formErrorMessage: String? = null, // Pesan error khusus di form tambah/edit
    val successMessage: String? = null, // Pesan sukses untuk ditampilkan di Snackbar
    val navigateBackAfterSuccess: Boolean = false // Penanda kembali ke halaman sebelumnya setelah sukses
) {
    val totalCount: Int get() = hewanList.size // Jumlah total seluruh hewan
    val tersediaCount: Int get() = hewanList.count { it.status.equals("tersedia", ignoreCase = true) } // Jumlah hewan berstatus tersedia
    val terjualCount: Int get() = hewanList.count { it.status.equals("terjual", ignoreCase = true) } // Jumlah hewan berstatus terjual

    // Menghasilkan daftar hewan yang sudah disaring berdasarkan pencarian dan status
    val filteredList: List<Hewan>
        get() = hewanList.filter { hewan ->
            val matchesStatus = statusFilter.apiValue == null || // Lolos jika filter "Semua"
                hewan.status.equals(statusFilter.apiValue, ignoreCase = true) // Atau status cocok
            val query = searchQuery.trim() // Ambil kata kunci pencarian tanpa spasi pinggir
            val matchesQuery = query.isEmpty() || // Lolos jika pencarian kosong
                hewan.nama.contains(query, ignoreCase = true) || // Atau nama mengandung kata kunci
                hewan.jenis.contains(query, ignoreCase = true) // Atau jenis mengandung kata kunci
            matchesStatus && matchesQuery // Tampilkan hanya jika cocok keduanya
        }
}

// ViewModel pengelola data katalog hewan dan operasi CRUD
class HewanViewModel(
    private val hewanRepository: HewanRepository // Dependensi repository hewan
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState()) // State internal hewan
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow() // State publik untuk UI

    // Mengambil semua data hewan dari backend
    fun loadHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.hewanList.isEmpty(), // Tampilkan spinner penuh jika data masih kosong
                    isRefreshing = isRefresh, // Aktifkan indikator refresh jika dipicu user
                    errorMessage = null // Bersihkan error lama
                )
            }
            hewanRepository.getAllHewan() // Memanggil API GET /hewan
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            hewanList = list, // Simpan daftar hewan terbaru
                            isLoading = false, // Matikan loading
                            isRefreshing = false, // Matikan indikator refresh
                            errorMessage = null // Pastikan tidak ada pesan error
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false, // Matikan loading
                            isRefreshing = false, // Matikan indikator refresh
                            errorMessage = error.message // Tampilkan pesan gagal dari API
                        )
                    }
                }
        }
    }

    // Mengambil detail satu hewan berdasarkan ID dari backend
    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            val cached = _uiState.value.hewanList.find { it.id == id } // Cari data sementara dari daftar agar langsung tampil
            _uiState.update {
                it.copy(
                    selectedHewan = cached, // Tampilkan data sementara sambil memuat terbaru
                    isDetailLoading = true, // Aktifkan indikator loading detail
                    errorMessage = null // Bersihkan error lama
                )
            }
            hewanRepository.getHewanById(id) // Memanggil API GET /hewan/{id}
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(
                            selectedHewan = hewan, // Perbarui dengan data terbaru dari server
                            isDetailLoading = false // Matikan loading detail
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false, // Matikan loading detail
                            errorMessage = error.message // Tampilkan pesan error
                        )
                    }
                }
        }
    }

    // Memvalidasi input dan mengirim hewan baru ke backend (POST)
    fun createHewan(nama: String, jenis: String, tanggalLahir: String, hargaText: String) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText) // Cek validasi form
        if (validation.error != null) { // Jika ada field salah
            _uiState.update { it.copy(formErrorMessage = validation.error) } // Tampilkan error di form
            return // Hentikan proses
        }

        val request = HewanCreateRequest(
            nama = nama.trim(), // Bersihkan spasi berlebih pada nama
            jenis = jenis.trim(), // Bersihkan spasi berlebih pada jenis
            tanggalLahir = validation.normalizedDate, // Null jika kosong, atau YYYY-MM-DD
            harga = validation.parsedHarga // Harga dalam bentuk angka bulat
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, formErrorMessage = null) } // Nyalakan loading tombol simpan
            hewanRepository.createHewan(request) // Memanggil API POST /hewan
                .onSuccess { created ->
                    _uiState.update { state ->
                        state.copy(
                            hewanList = listOf(created) + state.hewanList, // Tambahkan hewan baru ke daftar teratas
                            isSubmitting = false, // Matikan loading
                            successMessage = "Hewan \"${created.nama}\" berhasil ditambahkan.", // Siapkan pesan Snackbar
                            navigateBackAfterSuccess = true // Tandai agar kembali ke halaman sebelumnya
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, formErrorMessage = error.message) // Tampilkan pesan gagal dari API
                    }
                }
        }
    }

    // Memvalidasi input dan memperbarui data hewan ke backend (PUT)
    fun updateHewan(
        id: Int, // ID hewan yang diperbarui
        nama: String, // Nama baru
        jenis: String, // Jenis baru
        tanggalLahir: String, // Tanggal lahir baru
        hargaText: String, // Harga baru dalam teks
        status: String // Status baru ("tersedia" atau "terjual")
    ) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText) // Cek validasi form
        if (validation.error != null) { // Jika ada field tidak valid
            _uiState.update { it.copy(formErrorMessage = validation.error) } // Tampilkan error di form
            return // Hentikan proses
        }

        val request = HewanUpdateRequest(
            nama = nama.trim(), // Nama yang sudah dirapikan
            jenis = jenis.trim(), // Jenis yang sudah dirapikan
            tanggalLahir = validation.normalizedDate, // Tanggal lahir tervalidasi atau null
            harga = validation.parsedHarga, // Harga angka bulat
            status = status // Status pilihan pengguna
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, formErrorMessage = null) } // Nyalakan loading
            hewanRepository.updateHewan(id, request) // Memanggil API PUT /hewan/{id}
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            hewanList = state.hewanList.map { if (it.id == id) updated else it }, // Perbarui item di daftar katalog
                            selectedHewan = updated, // Perbarui juga data di halaman detail
                            isSubmitting = false, // Matikan loading
                            successMessage = "Data \"${updated.nama}\" berhasil diperbarui.", // Siapkan pesan Snackbar
                            navigateBackAfterSuccess = true // Tandai agar kembali ke halaman sebelumnya
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, formErrorMessage = error.message) // Tampilkan pesan error
                    }
                }
        }
    }

    // Menghapus data hewan berdasarkan ID dari backend (DELETE)
    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) } // Nyalakan loading proses hapus
            hewanRepository.deleteHewan(id) // Memanggil API DELETE /hewan/{id}
                .onSuccess { message ->
                    _uiState.update { state ->
                        state.copy(
                            hewanList = state.hewanList.filterNot { it.id == id }, // Hapus hewan dari daftar lokal
                            selectedHewan = null, // Kosongkan pilihan detail
                            isSubmitting = false, // Matikan loading
                            successMessage = message.ifBlank { "Data hewan berhasil dihapus." }, // Siapkan pesan sukses
                            navigateBackAfterSuccess = true // Tandai agar kembali ke katalog
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = error.message) // Tampilkan error jika gagal hapus
                    }
                }
        }
    }

    // Mengubah kata kunci pencarian saat pengguna mengetik
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // Mengubah filter status saat pengguna memilih chip filter
    fun onStatusFilterChange(filter: StatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    // Membersihkan error dan flag form saat halaman form ditutup
    fun clearFormState() {
        _uiState.update { it.copy(formErrorMessage = null, navigateBackAfterSuccess = false) }
    }

    // Menghapus pesan sukses setelah Snackbar selesai ditampilkan
    fun consumeSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    // Menandai navigasi kembali sudah selesai dijalankan
    fun consumeNavigateBack() {
        _uiState.update { it.copy(navigateBackAfterSuccess = false) }
    }

    // Mengosongkan semua data hewan di memori saat pengguna logout
    fun clearAllData() {
        _uiState.value = HewanUiState()
    }

    // Hasil validasi form hewan
    data class FormValidationResult(
        val error: String? = null, // Pesan error jika ada kesalahan input
        val parsedHarga: Int = 0, // Harga yang sudah diubah ke Int
        val normalizedDate: String? = null // Tanggal valid atau null jika kosong
    )

    companion object {
        private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$") // Pola wajib YYYY-MM-DD

        // Memvalidasi seluruh input form tambah/edit hewan
        fun validateHewanForm(
            nama: String,
            jenis: String,
            tanggalLahir: String,
            hargaText: String
        ): FormValidationResult {
            val trimmedNama = nama.trim() // Hapus spasi di pinggir nama
            if (trimmedNama.isEmpty()) { // Nama tidak boleh kosong
                return FormValidationResult(error = "Nama hewan wajib diisi.")
            }
            if (!isLettersOnly(trimmedNama)) { // Nama tidak boleh mengandung angka atau simbol
                return FormValidationResult(error = "Nama hewan hanya boleh berisi huruf dan spasi.")
            }
            val trimmedJenis = jenis.trim() // Hapus spasi di pinggir jenis
            if (trimmedJenis.isEmpty()) { // Jenis tidak boleh kosong
                return FormValidationResult(error = "Jenis hewan wajib diisi.")
            }
            if (!isLettersOnly(trimmedJenis)) { // Jenis tidak boleh mengandung angka atau simbol
                return FormValidationResult(error = "Jenis hewan hanya boleh berisi huruf dan spasi.")
            }
            val harga = hargaText.trim().toIntOrNull() // Ubah teks harga ke angka
            if (harga == null || harga <= 0) { // Harga harus angka lebih dari 0
                return FormValidationResult(error = "Harga harus berupa angka lebih dari 0.")
            }

            val trimmedDate = tanggalLahir.trim() // Rapikan spasi tanggal
            if (trimmedDate.isNotEmpty() && !isValidDate(trimmedDate)) { // Jika diisi, tanggal harus valid
                return FormValidationResult(error = "Format tanggal lahir harus YYYY-MM-DD yang valid.")
            }

            return FormValidationResult(
                parsedHarga = harga, // Kembalikan harga valid
                normalizedDate = trimmedDate.ifEmpty { null } // Kembalikan null jika tanggal kosong
            )
        }

        // Mengecek apakah teks hanya berisi huruf dan spasi (tanpa angka/simbol)
        private fun isLettersOnly(value: String): Boolean {
            return value.all { it.isLetter() || it == ' ' }
        }

        // Mengecek apakah string tanggal benar-benar tanggal kalender yang sah
        private fun isValidDate(value: String): Boolean {
            if (!DATE_REGEX.matches(value)) return false // Harus sesuai pola 4-2-2 digit
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false // Tolak tanggal tidak sah seperti 2024-02-30
            }
            return runCatching { formatter.parse(value) != null }.getOrDefault(false) // Coba parse tanggal
        }
    }
}
