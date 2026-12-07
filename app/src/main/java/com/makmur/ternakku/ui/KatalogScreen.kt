package com.makmur.ternakku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.makmur.ternakku.data.Hewan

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
    val hasilPencarian = vm.daftarHewan.filter { hewan ->
        hewan.nama.contains(kata, ignoreCase = true) ||
                hewan.jenis.contains(kata, ignoreCase = true)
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
            onDismissRequest = {
                if (!vm.sibuk) konfirmasiHapus = false
            },
            title = { Text("Hapus ${pilihan.nama}?") },
            text = { Text("Hewan ini akan dihapus dari katalog dan database.") },
            confirmButton = {
                TextButton(
                    enabled = !vm.sibuk,
                    onClick = {
                        vm.hapusHewan(pilihan.id) {
                            konfirmasiHapus = false
                        }
                    }
                ) {
                    Text(if (vm.sibuk) "Menghapus..." else "Ya, hapus")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !vm.sibuk,
                    onClick = { konfirmasiHapus = false }
                ) {
                    Text("Batal")
                }
            }
        )
    } else if (pilihan != null) {
        AlertDialog(
            onDismissRequest = vm::tutupDetail,
            title = { Text("Detail ${pilihan.nama}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ID: ${pilihan.id}")
                    Text("Jenis: ${pilihan.jenis}")
                    Text("Tanggal lahir: ${pilihan.tanggal_lahir ?: "-"}")
                    Text("Harga: Rp ${pilihan.harga}")
                    Text("Status: ${pilihan.status}")

                    Row {
                        TextButton(onClick = { bukaForm(pilihan) }) {
                            Text("Edit")
                        }
                        TextButton(onClick = { konfirmasiHapus = true }) {
                            Text("Hapus")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = vm::tutupDetail) {
                    Text("Tutup")
                }
            }
        )
    }

    if (formTerbuka) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (idEdit == null) "Tambah hewan" else "Edit hewan")

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = it },
                label = { Text("Tanggal lahir (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (Rp)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status")

            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf("tersedia", "terjual").forEach { opsi ->
                    RadioButton(
                        selected = status == opsi,
                        onClick = { status = opsi }
                    )
                    Text(opsi)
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
                ) {
                    Text(if (vm.sibuk) "Menyimpan..." else "Simpan")
                }

                TextButton(
                    enabled = !vm.sibuk,
                    onClick = { formTerbuka = false }
                ) {
                    Text("Batal")
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Katalog Hewan")

                OutlinedTextField(
                    value = pencarian,
                    onValueChange = { pencarian = it },
                    label = { Text("Cari nama atau jenis hewan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !vm.sibuk,
                        onClick = { bukaForm(null) }
                    ) {
                        Text("Tambah hewan")
                    }

                    TextButton(
                        enabled = !vm.sibuk,
                        onClick = vm::muatHewan
                    ) {
                        Text("Muat ulang")
                    }
                }

                when {
                    vm.sibuk -> Text("Memuat...")
                    hasilPencarian.isEmpty() && kata.isNotEmpty() ->
                        Text("Tidak ada hewan yang cocok.")
                    vm.daftarHewan.isEmpty() && vm.pesan == null ->
                        Text("Katalog masih kosong.")
                }
            }

            items(hasilPencarian, key = { it.id }) { hewan ->
                Column {
                    Text(hewan.nama)
                    Text("${hewan.jenis} • ${hewan.status}")
                    Text("Rp ${hewan.harga}")

                    TextButton(
                        enabled = !vm.sibuk,
                        onClick = {
                            konfirmasiHapus = false
                            vm.muatDetailHewan(hewan.id)
                        }
                    ) {
                        Text("Detail")
                    }
                }
            }
        }
    }
}