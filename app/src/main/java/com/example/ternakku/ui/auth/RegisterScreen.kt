package com.example.ternakku.ui.auth // Package halaman autentikasi (Login & Register)

// Import komponen Compose, ikon, dan Material 3
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.AuthUiState

// Halaman Registrasi untuk membuat akun pengguna baru
@OptIn(ExperimentalMaterial3Api::class) // Diperlukan untuk penggunaan TopAppBar Material 3
@Composable
fun RegisterScreen(
    uiState: AuthUiState, // State loading, error, dan status sukses register
    onRegisterClick: (String, String, String) -> Unit, // Aksi saat tombol Daftar ditekan
    onRegisterSuccessNavigate: () -> Unit, // Aksi pindah kembali ke Login setelah sukses
    onNavigateBack: () -> Unit, // Aksi tombol kembali ke Login
    onClearMessage: () -> Unit // Aksi bersihkan pesan saat user mengetik
) {
    var username by rememberSaveable { mutableStateOf("") } // Menyimpan input username
    var email by rememberSaveable { mutableStateOf("") } // Menyimpan input email
    var password by rememberSaveable { mutableStateOf("") } // Menyimpan input password
    var passwordVisible by rememberSaveable { mutableStateOf(false) } // Mengatur visibilitas password

    // Otomatis kembali ke LoginScreen ketika registrasi berhasil
    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) { // Cek flag registrasi sukses
            onRegisterSuccessNavigate() // Jalankan navigasi kembali ke Login
        }
    }

    Scaffold(
        topBar = {
            // Bilah judul atas dengan tombol kembali
            TopAppBar(
                title = { Text("Buat Akun") }, // Judul halaman
                navigationIcon = {
                    IconButton(onClick = {
                        onClearMessage() // Bersihkan pesan error sebelum kembali
                        onNavigateBack() // Kembali ke LoginScreen
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // Ikon panah kembali
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        // Tata letak vertikal form registrasi
        Column(
            modifier = Modifier
                .fillMaxSize() // Penuhi layar
                .padding(innerPadding) // Jarak aman TopAppBar
                .verticalScroll(rememberScrollState()) // Bisa di-scroll
                .padding(24.dp), // Jarak tepi 24dp
            verticalArrangement = Arrangement.Top, // Mulai dari atas
            horizontalAlignment = Alignment.CenterHorizontally // Rata tengah horizontal
        ) {
            // Judul form
            Text(
                text = "Daftar Akun Ternakku",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Petunjuk singkat syarat registrasi
            Text(
                text = "Username minimal 3 karakter tanpa spasi, password minimal 8 karakter.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Tampilkan pesan error jika validasi atau API register gagal
            if (!uiState.errorMessage.isNullOrBlank()) {
                FeedbackBanner(
                    message = uiState.errorMessage,
                    isError = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Input Username
            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it // Perbarui nilai username
                    onClearMessage() // Hapus error lama
                },
                label = { Text("Username") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }, // Ikon orang
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), // Lanjut ke kolom Email
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Input Email
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it // Perbarui nilai email
                    onClearMessage() // Hapus error lama
                },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }, // Ikon email
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email, // Keyboard email
                    imeAction = ImeAction.Next // Lanjut ke kolom Password
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Input Password
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it // Perbarui nilai password
                    onClearMessage() // Hapus error lama
                },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }, // Ikon gembok
                trailingIcon = {
                    // Tombol tampil/sembunyi password
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Sensor password jika disembunyikan
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Tombol Daftar
            Button(
                onClick = { onRegisterClick(username, email, password) }, // Kirim data registrasi ke ViewModel
                enabled = !uiState.isLoading, // Matikan tombol saat loading
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) { // Tampilkan spinner saat memproses
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Daftar") // Teks tombol
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tautan kembali ke halaman Login
            TextButton(onClick = {
                onClearMessage()
                onNavigateBack()
            }) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}
