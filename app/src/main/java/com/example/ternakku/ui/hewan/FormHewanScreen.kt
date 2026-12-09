package com.example.ternakku.ui.hewan // Package layar dan komponen fitur hewan ternak

// Import komponen form membulat, DatePicker Material 3, dan pemformat tanggal
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.auth.FeedbackBanner
import com.example.ternakku.viewmodel.HewanUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Halaman Form bersih untuk Tambah Hewan (hewanId == null) dan Edit Hewan (hewanId != null)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?, // Null berarti mode Tambah, angka berarti mode Edit
    existingHewan: Hewan?, // Data lama untuk isi awal field saat mode Edit
    uiState: HewanUiState, // State loading submit, error form, dan flag kembali
    onSubmitCreate: (nama: String, jenis: String, tanggalLahir: String, harga: String) -> Unit, // Aksi simpan baru
    onSubmitUpdate: (id: Int, nama: String, jenis: String, tanggalLahir: String, harga: String, status: String) -> Unit, // Aksi simpan edit
    onSuccessNavigateBack: () -> Unit, // Aksi kembali setelah sukses
    onNavigateBack: () -> Unit, // Aksi kembali tanpa menyimpan
    onClearFormState: () -> Unit // Aksi bersihkan error form saat keluar layar
) {
    val isEditMode = hewanId != null // Penanda mode Edit atau Tambah

    // State isi form yang terisi otomatis jika mode Edit
    var nama by rememberSaveable(hewanId) { mutableStateOf(existingHewan?.nama ?: "") }
    var jenis by rememberSaveable(hewanId) { mutableStateOf(existingHewan?.jenis ?: "") }
    var tanggalLahir by rememberSaveable(hewanId) { mutableStateOf(existingHewan?.tanggalLahir ?: "") }
    var harga by rememberSaveable(hewanId) { mutableStateOf(existingHewan?.harga?.toString() ?: "") }
    var status by rememberSaveable(hewanId) { mutableStateOf(existingHewan?.status ?: "tersedia") }
    var showDatePicker by remember { mutableStateOf(false) } // Mengatur tampilnya dialog kalender

    // Bersihkan pesan error form ketika halaman ditinggalkan
    DisposableEffect(Unit) {
        onDispose { onClearFormState() }
    }

    // Kembali ke halaman sebelumnya secara otomatis setelah simpan/update berhasil
    LaunchedEffect(uiState.navigateBackAfterSuccess) {
        if (uiState.navigateBackAfterSuccess) {
            onSuccessNavigateBack()
        }
    }

    // Dialog pemilih tanggal Material 3 agar format tanggal selalu YYYY-MM-DD
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        tanggalLahir = formatter.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Header minimalis dengan tombol kembali bulat
            TernakkuTopBar(
                title = if (isEditMode) "Edit Hewan" else "Tambah Hewan",
                onNavigateBack = onNavigateBack
            )

            // Konten form yang bisa di-scroll
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tampilkan pesan error jika validasi atau API gagal
                if (!uiState.formErrorMessage.isNullOrBlank()) {
                    FeedbackBanner(message = uiState.formErrorMessage, isError = true)
                }

                // Input Nama Hewan (hanya huruf dan spasi, tanpa angka)
                FormLabeledInput(
                    label = "Nama Hewan *",
                    value = nama,
                    onValueChange = { newValue ->
                        nama = newValue.filter { it.isLetter() || it == ' ' } // Saring agar hanya huruf dan spasi yang masuk
                    },
                    placeholder = "Contoh: Sapi Limousin",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                // Input Jenis Hewan (hanya huruf dan spasi, tanpa angka)
                FormLabeledInput(
                    label = "Jenis Hewan *",
                    value = jenis,
                    onValueChange = { newValue ->
                        jenis = newValue.filter { it.isLetter() || it == ' ' } // Saring agar hanya huruf dan spasi yang masuk
                    },
                    placeholder = "Contoh: Sapi / Kambing / Domba",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                // Input Tanggal Lahir dengan tombol hapus & kalender
                FormLabeledInput(
                    label = "Tanggal Lahir (Opsional)",
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it },
                    placeholder = "YYYY-MM-DD",
                    supportingText = "Format: YYYY-MM-DD atau kosongkan jika belum diketahui",
                    trailingIcon = {
                        Row {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Kosongkan tanggal")
                                }
                            }
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                // Input Harga Hewan (hanya angka)
                FormLabeledInput(
                    label = "Harga (Rp) *",
                    value = harga,
                    onValueChange = { newValue ->
                        harga = newValue.filter { it.isDigit() }
                    },
                    placeholder = "Contoh: 15000000",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )

                // Pemilih Status bergaya kapsul hanya pada mode Edit
                if (isEditMode) {
                    Column {
                        Text(
                            text = "Status Hewan",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("tersedia" to "Tersedia", "terjual" to "Terjual").forEach { (value, label) ->
                                    val isSelected = status.equals(value, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .clickable { status = value }
                                    ) {
                                        Text(
                                            text = label,
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Tombol Simpan / Perbarui pill hijau forest di bagian bawah layar
            Button(
                onClick = {
                    if (hewanId != null) {
                        onSubmitUpdate(hewanId, nama, jenis, tanggalLahir, harga, status)
                    } else {
                        onSubmitCreate(nama, jenis, tanggalLahir, harga)
                    }
                },
                enabled = !uiState.isSubmitting,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .height(52.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Perbarui" else "Simpan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// Komponen input putih membulat dengan label rapi di atas field
@Composable
private fun FormLabeledInput(
    label: String, // Judul field
    value: String, // Nilai teks
    onValueChange: (String) -> Unit, // Callback saat berubah
    placeholder: String, // Petunjuk isi
    supportingText: String? = null, // Teks bantuan opsional di bawah input
    trailingIcon: @Composable (() -> Unit)? = null, // Ikon kanan opsional
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default // Jenis keyboard
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            supportingText = supportingText?.let { text -> { Text(text) } },
            trailingIcon = trailingIcon,
            singleLine = true,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
