package com.makmur.ternakku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun KatalogScreen(vm: TernakViewModel) {
    var tampilkanForm by rememberSaveable { mutableStateOf(false) }
    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var idDetail by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        vm.muatHewan()
    }

    if (idDetail != null) {
        AlertDialog(
            onDismissRequest = { idDetail = null },
            title = { Text("Detail Hewan") },
            text = {
                val hewan = vm.hewanTerpilih
                if (hewan == null) {
                    Text(if (vm.sibuk) "Memuat detail..." else "Detail gagal dimuat.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ID: ${hewan.id}")
                        Text("Nama: ${hewan.nama}")
                        Text("Jenis: ${hewan.jenis}")
                        Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
                        Text("Harga: Rp ${hewan.harga}")
                        Text("Status: ${hewan.status}")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { idDetail = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Katalog Hewan")

        if (tampilkanForm) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal lahir (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = !vm.sibuk,
                onClick = {
                    vm.tambahHewan(nama, jenis, tanggalLahir, harga) {
                        nama = ""
                        jenis = ""
                        tanggalLahir = ""
                        harga = ""
                        tampilkanForm = false
                    }
                }
            ) {
                Text("Simpan")
            }

            Button(onClick = { tampilkanForm = false }) {
                Text("Batal")
            }
        } else {
            Button(onClick = { tampilkanForm = true }) {
                Text("Tambah hewan")
            }
        }

        Button(onClick = vm::muatHewan, enabled = !vm.sibuk) {
            Text("Muat ulang")
        }

        if (vm.sibuk) {
            Text("Memuat...")
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vm.daftarHewan) { hewan ->
                Column {
                    Text(hewan.nama)
                    Text("${hewan.jenis} • ${hewan.status}")
                    Text("Rp ${hewan.harga}")

                    Button(
                        onClick = {
                            idDetail = hewan.id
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