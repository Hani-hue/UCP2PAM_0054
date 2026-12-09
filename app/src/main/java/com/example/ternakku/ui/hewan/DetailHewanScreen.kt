package com.example.ternakku.ui.hewan // Package layar dan komponen fitur hewan ternak

// Import komponen detail, tile ikon berwarna, dan tombol pill Material 3
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.auth.FeedbackBanner
import com.example.ternakku.ui.theme.StatusTerjualBg
import com.example.ternakku.ui.theme.StatusTerjualText
import com.example.ternakku.ui.theme.StatusTersediaBg
import com.example.ternakku.ui.theme.StatusTersediaText
import com.example.ternakku.ui.theme.TileAmberBg
import com.example.ternakku.ui.theme.TileAmberIcon
import com.example.ternakku.ui.theme.TileBlueBg
import com.example.ternakku.ui.theme.TileBlueIcon
import com.example.ternakku.viewmodel.HewanUiState

// Halaman Detail Hewan bergaya kartu putih dengan grid informasi 2x2
@Composable
fun DetailHewanScreen(
    hewanId: Int, // ID hewan yang ingin ditampilkan
    uiState: HewanUiState, // State detail, loading, error, dan pesan sukses
    onLoadDetail: (Int) -> Unit, // Aksi memanggil API detail hewan
    onEditClick: (Int) -> Unit, // Aksi membuka halaman Edit
    onDeleteConfirm: (Int) -> Unit, // Aksi menghapus hewan setelah konfirmasi
    onNavigateBack: () -> Unit, // Aksi kembali ke katalog
    onDeleteSuccessNavigateBack: () -> Unit, // Aksi kembali ke katalog setelah hapus sukses
    onConsumeSuccessMessage: () -> Unit // Aksi menghapus pesan Snackbar setelah tampil
) {
    var showDeleteDialog by remember { mutableStateOf(false) } // Mengatur tampilnya dialog konfirmasi hapus
    val snackbarHostState = remember { SnackbarHostState() } // Pengendali Snackbar notifikasi

    // Memuat detail hewan terbaru dari server saat halaman dibuka
    LaunchedEffect(hewanId) {
        onLoadDetail(hewanId)
    }

    // Kembali ke katalog otomatis setelah hapus berhasil
    LaunchedEffect(uiState.navigateBackAfterSuccess) {
        if (uiState.navigateBackAfterSuccess) {
            onDeleteSuccessNavigateBack()
        }
    }

    // Tampilkan Snackbar jika baru kembali dari Edit Hewan
    LaunchedEffect(uiState.successMessage) {
        val message = uiState.successMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onConsumeSuccessMessage()
        }
    }

    val hewan = uiState.selectedHewan // Ambil objek hewan yang sedang dipilih

    // Dialog konfirmasi sebelum data dihapus permanen
    if (showDeleteDialog && hewan != null) {
        DeleteConfirmationDialog(
            namaHewan = hewan.nama,
            isLoading = uiState.isSubmitting,
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirm(hewan.id)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Header minimalis dengan tombol kembali bulat
            TernakkuTopBar(
                title = "Detail Hewan",
                onNavigateBack = onNavigateBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isDetailLoading && hewan != null) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    FeedbackBanner(message = uiState.errorMessage, isError = true)
                }

                when {
                    uiState.isDetailLoading && hewan == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    hewan == null -> {
                        Button(
                            onClick = { onLoadDetail(hewanId) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Muat Ulang Detail")
                        }
                    }

                    else -> {
                        // Kartu header hewan berisi ikon, nama, jenis, dan badge status
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hewan.jenis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                StatusBadge(status = hewan.status)
                            }
                        }

                        // Judul seksi informasi
                        Text(
                            text = "Informasi Hewan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        // Grid 2x2 informasi lengkap dengan ikon berwarna
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InfoTileCard(
                                label = "Jenis",
                                value = hewan.jenis,
                                icon = Icons.Default.Category,
                                iconBg = TileBlueBg,
                                iconTint = TileBlueIcon,
                                modifier = Modifier.weight(1f)
                            )
                            InfoTileCard(
                                label = "Tanggal Lahir",
                                value = hewan.tanggalLahir?.ifBlank { "-" } ?: "-",
                                icon = Icons.Default.CalendarMonth,
                                iconBg = TileAmberBg,
                                iconTint = TileAmberIcon,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InfoTileCard(
                                label = "Harga",
                                value = formatRupiah(hewan.harga),
                                icon = Icons.Default.AttachMoney,
                                iconBg = StatusTersediaBg,
                                iconTint = StatusTersediaText,
                                modifier = Modifier.weight(1f)
                            )
                            val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
                            InfoTileCard(
                                label = "Status",
                                value = if (isTersedia) "Tersedia" else "Terjual",
                                icon = Icons.Default.Verified,
                                iconBg = if (isTersedia) StatusTersediaBg else StatusTerjualBg,
                                iconTint = if (isTersedia) StatusTersediaText else StatusTerjualText,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tombol Edit Data berbentuk pill hijau forest penuh
                        Button(
                            onClick = { onEditClick(hewan.id) },
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Data Hewan", fontWeight = FontWeight.SemiBold)
                        }

                        // Tombol Hapus Data berbentuk pill merah outline
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hapus Hewan", fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

// Kartu kecil 2 kolom dengan kotak ikon berwarna untuk menampilkan detail atribut hewan
@Composable
private fun InfoTileCard(
    label: String, // Nama atribut
    value: String, // Nilai atribut
    icon: ImageVector, // Ikon atribut
    iconBg: Color, // Warna latar kotak ikon
    iconTint: Color, // Warna ikon
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
