package com.makmur.ternakku.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.ternakku.data.Hewan
import com.makmur.ternakku.data.HewanBaru
import com.makmur.ternakku.data.TernakRepository
import kotlinx.coroutines.launch

class TernakViewModel : ViewModel() {
    private val repository = TernakRepository()
    private var token = ""

    var sibuk by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    var sudahLogin by mutableStateOf(false)
        private set

    var daftarHewan by mutableStateOf<List<Hewan>>(emptyList())
        private set

    var hewanTerpilih by mutableStateOf<Hewan?>(null)
        private set

    fun masuk(email: String, sandi: String) {
        if (email.isBlank() || sandi.isBlank()) {
            pesan = "Isi email dan kata sandi."
            return
        }

        viewModelScope.launch {
            sibuk = true
            pesan = null

            try {
                token = repository.login(email.trim(), sandi)
                sudahLogin = true
            } catch (e: Exception) {
                pesan = "Login gagal: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }

    fun muatHewan() {
        viewModelScope.launch {
            sibuk = true
            pesan = null

            try {
                daftarHewan = repository.ambilDaftarHewan(token)
            } catch (e: Exception) {
                pesan = "Gagal memuat katalog: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }

    fun tambahHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaTeks: String,
        setelahBerhasil: () -> Unit
    ) {
        val harga = hargaTeks.toLongOrNull()

        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            pesan = "Isi nama, jenis, dan harga berupa angka lebih dari 0."
            return
        }

        viewModelScope.launch {
            sibuk = true
            pesan = null

            try {
                repository.tambahHewan(
                    token,
                    HewanBaru(
                        nama = nama.trim(),
                        jenis = jenis.trim(),
                        tanggal_lahir = tanggalLahir.trim().ifEmpty { null },
                        harga = harga
                    )
                )
                daftarHewan = repository.ambilDaftarHewan(token)
                setelahBerhasil()
            } catch (e: Exception) {
                pesan = "Gagal menambah hewan: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }

    fun muatDetailHewan(id: Int) {
        viewModelScope.launch {
            sibuk = true
            pesan = null
            hewanTerpilih = null

            try {
                hewanTerpilih = repository.ambilDetailHewan(token, id)
            } catch (e: Exception) {
                pesan = "Gagal membuka detail: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }
}