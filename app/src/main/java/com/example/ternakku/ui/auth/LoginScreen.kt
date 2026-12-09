package com.example.ternakku.ui.auth // Package halaman autentikasi (Login & Register)

// Import komponen tata letak, ikon, Material 3, dan state Compose
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.AuthUiState

// Halaman Login bergaya minimalis bersih untuk masuk ke Ternakku
@Composable
fun LoginScreen(
    uiState: AuthUiState, // State loading, pesan error, dan pesan info
    onLoginClick: (String, String) -> Unit, // Aksi saat tombol Masuk ditekan
    onNavigateToRegister: () -> Unit, // Aksi pindah ke halaman Daftar
    onClearMessage: () -> Unit // Aksi hapus pesan error/info saat mengetik
) {
    var email by rememberSaveable { mutableStateOf("") } // Menyimpan input email
    var password by rememberSaveable { mutableStateOf("") } // Menyimpan input password
    var passwordVisible by rememberSaveable { mutableStateOf(false) } // Mengatur tampil/sembunyi password

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background // Latar mint pucat bersih
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ikon lingkaran lembut identitas Ternakku
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Agriculture,
                    contentDescription = "Ikon Ternakku",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Judul sapaan utama
            Text(
                text = "Halo Lagi!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Subjudul singkat
            Text(
                text = "Selamat datang kembali di katalog Ternakku",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Tampilkan banner informasi jika ada (misal sukses daftar atau logout)
            if (!uiState.infoMessage.isNullOrBlank()) {
                FeedbackBanner(message = uiState.infoMessage, isError = false)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Tampilkan banner error jika login atau validasi gagal
            if (!uiState.errorMessage.isNullOrBlank()) {
                FeedbackBanner(message = uiState.errorMessage, isError = true)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Label dan input Email berbentuk kartu putih membulat
            AuthInputField(
                label = "Alamat Email",
                value = email,
                onValueChange = {
                    email = it
                    onClearMessage()
                },
                placeholder = "Masukkan email Anda",
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Label dan input Password
            AuthInputField(
                label = "Password",
                value = password,
                onValueChange = {
                    password = it
                    onClearMessage()
                },
                placeholder = "Masukkan password",
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Tombol pill hijau forest penuh
            Button(
                onClick = { onLoginClick(email, password) },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Masuk",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tautan menuju halaman Register
            TextButton(onClick = {
                onClearMessage()
                onNavigateToRegister()
            }) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}

// Komponen input putih membulat dengan label rapi di atasnya
@Composable
fun AuthInputField(
    label: String, // Nama field di atas input
    value: String, // Nilai teks saat ini
    onValueChange: (String) -> Unit, // Callback saat teks berubah
    placeholder: String, // Teks petunjuk di dalam input
    leadingIcon: @Composable (() -> Unit)? = null, // Ikon kiri opsional
    trailingIcon: @Composable (() -> Unit)? = null, // Ikon kanan opsional
    visualTransformation: VisualTransformation = VisualTransformation.None, // Sensor password jika perlu
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default // Pengaturan jenis keyboard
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
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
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

// Komponen banner serbaguna untuk menampilkan pesan sukses/info atau error
@Composable
fun FeedbackBanner(
    message: String, // Teks pesan
    isError: Boolean // True = merah error, False = hijau info
) {
    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp)
        )
    }
}
