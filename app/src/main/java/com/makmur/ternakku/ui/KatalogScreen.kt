package com.makmur.ternakku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun KatalogScreen(vm: TernakViewModel) {
    LaunchedEffect(Unit) {
        vm.muatHewan()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Katalog Hewan")

        Button(onClick = vm::muatHewan) {
            Text("Muat ulang")
        }

        if (vm.sibuk) {
            Text("Memuat hewan...")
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
                }
            }
        }
    }
}