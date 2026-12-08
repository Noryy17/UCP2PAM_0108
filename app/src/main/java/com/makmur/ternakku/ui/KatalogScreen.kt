package com.makmur.ternakku.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.makmur.ternakku.data.Hewan
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Biru = Color(0xFF096CA8)
private val Langit = Color(0xFFD8F3FF)
private val Tinta = Color(0xFF173447)
private val Latar = Color(0xFFF3FAFD)
private val HijauMuda = Color(0xFFDCF5DF)
private val HijauTua = Color(0xFF205D36)
private val KuningMuda = Color(0xFFFFEDC7)
private val Cokelat = Color(0xFF714C09)

private val indonesia = Locale.forLanguageTag("id-ID")
private val formatTanggal = DateTimeFormatter.ofPattern("d MMMM yyyy", indonesia)

private val warnaTernak = lightColorScheme(
    primary = Biru,
    onPrimary = Color.White,
    primaryContainer = Langit,
    onPrimaryContainer = Tinta,
    secondary = HijauTua,
    secondaryContainer = HijauMuda,
    onSecondaryContainer = HijauTua,
    background = Latar,
    onBackground = Tinta,
    surface = Color.White,
    onSurface = Tinta,
    surfaceVariant = Color(0xFFE7F1F5),
    onSurfaceVariant = Color(0xFF425D6A),
    outline = Color(0xFF718995)
)

@Composable
fun TemaTernak(content: @Composable () -> Unit) {
    val dasar = Typography()
    val huruf = FontFamily.SansSerif
    MaterialTheme(
        colorScheme = warnaTernak,
        typography = dasar.copy(
            headlineMedium = dasar.headlineMedium.copy(
                fontFamily = huruf,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            ),
            titleLarge = dasar.titleLarge.copy(
                fontFamily = huruf,
                fontWeight = FontWeight.Bold
            ),
            titleMedium = dasar.titleMedium.copy(
                fontFamily = huruf,
                fontWeight = FontWeight.SemiBold
            ),
            labelLarge = dasar.labelLarge.copy(
                fontFamily = huruf,
                fontWeight = FontWeight.SemiBold
            )
        ),
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}

private fun rupiah(harga: Long): String =
    "Rp ${NumberFormat.getIntegerInstance(indonesia).format(harga)}"

private fun bacaTanggal(teks: String?): LocalDate? =
    teks?.takeIf { it.isNotBlank() }?.let {
        runCatching { LocalDate.parse(it.take(10)) }.getOrNull()
    }

@Composable
private fun LabelStatus(status: String) {
    val tersedia = status.equals("tersedia", ignoreCase = true)
    Surface(
        color = if (tersedia) HijauMuda else KuningMuda,
        contentColor = if (tersedia) HijauTua else Cokelat,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KolomTanggal(
    nilai: String,
    aktif: Boolean,
    saatBerubah: (String) -> Unit
) {
    var kalenderTerbuka by rememberSaveable { mutableStateOf(false) }
    val tanggal = bacaTanggal(nilai)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Tanggal lahir", style = MaterialTheme.typography.labelLarge)

        OutlinedButton(
            onClick = { kalenderTerbuka = true },
            enabled = aktif,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(tanggal?.format(formatTanggal) ?: "Pilih tanggal lahir")
        }

        if (nilai.isNotBlank()) {
            TextButton(onClick = { saatBerubah("") }, enabled = aktif) {
                Text("Kosongkan tanggal")
            }
        }
    }

    if (kalenderTerbuka) {
        val awal = tanggal?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val kalender = rememberDatePickerState(initialSelectedDateMillis = awal)

        DatePickerDialog(
            onDismissRequest = { kalenderTerbuka = false },
            confirmButton = {
                TextButton(
                    enabled = kalender.selectedDateMillis != null,
                    onClick = {
                        kalender.selectedDateMillis?.let { millis ->
                            val pilihan = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            saatBerubah(pilihan.toString())
                        }
                        kalenderTerbuka = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { kalenderTerbuka = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = kalender, showModeToggle = false)
        }
    }
}

@Composable
private fun KartuHewan(hewan: Hewan, aktif: Boolean, bukaDetail: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(hewan.nama, style = MaterialTheme.typography.titleLarge)
                    Text(
                        hewan.jenis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LabelStatus(hewan.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    rupiah(hewan.harga),
                    color = Biru,
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = bukaDetail, enabled = aktif) {
                    Text("Detail")
                }
            }
        }
    }
}

@Composable
fun KatalogScreen(vm: TernakViewModel) {
    var pencarian by rememberSaveable { mutableStateOf("") }
    var formTerbuka by rememberSaveable { mutableStateOf(false) }
    var idEdit by rememberSaveable { mutableStateOf<Int?>(null) }
    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    val kata = pencarian.trim()
    val hasil = vm.daftarHewan.filter {
        it.nama.contains(kata, ignoreCase = true) ||
                it.jenis.contains(kata, ignoreCase = true)
    }

    fun bukaForm(hewan: Hewan?) {
        idEdit = hewan?.id
        nama = hewan?.nama.orEmpty()
        jenis = hewan?.jenis.orEmpty()
        tanggal = hewan?.tanggal_lahir.orEmpty()
        harga = hewan?.harga?.toString().orEmpty()
        status = hewan?.status ?: "tersedia"
        vm.tutupDetail()
        formTerbuka = true
    }

    LaunchedEffect(Unit) {
        vm.muatHewan()
    }

    val pilihan = vm.hewanTerpilih
    if (pilihan != null && konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { if (!vm.sibuk) konfirmasiHapus = false },
            title = { Text("Hapus ${pilihan.nama}?") },
            text = { Text("Data hewan ini akan dihapus dari katalog dan database.") },
            confirmButton = {
                TextButton(
                    enabled = !vm.sibuk,
                    onClick = {
                        vm.hapusHewan(pilihan.id) { konfirmasiHapus = false }
                    }
                ) {
                    Text(
                        if (vm.sibuk) "Menghapus..." else "Ya, hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !vm.sibuk,
                    onClick = { konfirmasiHapus = false }
                ) { Text("Batal") }
            }
        )
    } else if (pilihan != null) {
        AlertDialog(
            onDismissRequest = vm::tutupDetail,
            title = { Text(pilihan.nama, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabelStatus(pilihan.status)
                    Text("ID: ${pilihan.id}")
                    Text("Jenis: ${pilihan.jenis}")
                    val lahir = bacaTanggal(pilihan.tanggal_lahir)
                    Text("Tanggal lahir: ${lahir?.format(formatTanggal) ?: "—"}")
                    Text("Harga: ${rupiah(pilihan.harga)}")
                    Row {
                        TextButton(onClick = { bukaForm(pilihan) }) { Text("Edit") }
                        TextButton(onClick = { konfirmasiHapus = true }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = vm::tutupDetail) { Text("Tutup") }
            }
        )
    }

    if (formTerbuka) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                if (idEdit == null) "Tambah hewan" else "Edit hewan",
                style = MaterialTheme.typography.headlineMedium
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama hewan") },
                        enabled = !vm.sibuk,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { jenis = it },
                        label = { Text("Jenis hewan") },
                        enabled = !vm.sibuk,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    KolomTanggal(tanggal, !vm.sibuk) { tanggal = it }

                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it },
                        label = { Text("Harga (Rp)") },
                        enabled = !vm.sibuk,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Status", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("tersedia", "terjual").forEach { opsi ->
                            FilterChip(
                                selected = status == opsi,
                                onClick = { status = opsi },
                                enabled = !vm.sibuk,
                                label = { Text(opsi.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !vm.sibuk,
                    onClick = {
                        vm.simpanHewan(idEdit, nama, jenis, tanggal, harga, status) {
                            pencarian = ""
                            formTerbuka = false
                        }
                    }
                ) { Text(if (vm.sibuk) "Menyimpan..." else "Simpan") }

                TextButton(enabled = !vm.sibuk, onClick = { formTerbuka = false }) {
                    Text("Batal")
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Langit, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Katalog Hewan", style = MaterialTheme.typography.headlineMedium)

                    OutlinedTextField(
                        value = pencarian,
                        onValueChange = { pencarian = it },
                        label = { Text("Cari nama atau jenis") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !vm.sibuk,
                            onClick = { bukaForm(null) }
                        ) { Text("Tambah hewan") }

                        TextButton(enabled = !vm.sibuk, onClick = vm::muatHewan) {
                            Text("Muat ulang")
                        }
                    }
                }
            }

            if (vm.sibuk) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            } else if (hasil.isEmpty() && vm.pesan == null) {
                item {
                    Text(
                        if (kata.isEmpty()) "Katalog masih kosong."
                        else "Tidak ada hewan yang cocok."
                    )
                }
            }

            items(hasil, key = { it.id }) { hewan ->
                KartuHewan(hewan, aktif = !vm.sibuk) {
                    konfirmasiHapus = false
                    vm.muatDetailHewan(hewan.id)
                }
            }
        }
    }
}