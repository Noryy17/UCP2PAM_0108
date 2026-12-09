package com.makmur.ternakku.ui

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.ternakku.data.Hewan
import com.makmur.ternakku.data.HewanBaru
import com.makmur.ternakku.data.TernakRepository
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class TernakViewModel : ViewModel() {
    private val repository = TernakRepository()
    private var token = ""

    var sibuk by mutableStateOf(false)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set
    var emailTerdaftar by mutableStateOf<String?>(null)
        private set
    var sudahLogin by mutableStateOf(false)
        private set
    var daftarHewan by mutableStateOf<List<Hewan>>(emptyList())
        private set
    var hewanTerpilih by mutableStateOf<Hewan?>(null)
        private set

    private fun jalankan(namaAksi: String, aksi: suspend () -> Unit) {
        if (sibuk) return
        sibuk = true
        pesan = null

        viewModelScope.launch {
            try {
                aksi()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                pesan = when (e.code()) {
                    401, 403 -> {
                        if (sudahLogin) {
                            token = ""
                            sudahLogin = false
                            hewanTerpilih = null
                            daftarHewan = emptyList()
                            "Sesi berakhir. Silakan login lagi."
                        } else {
                            "Login ditolak. Periksa email dan kata sandi."
                        }
                    }
                    404 -> "$namaAksi gagal. Data tidak ditemukan."
                    else -> "$namaAksi gagal. Server memberi kode ${e.code()}."
                }
            } catch (e: IOException) {
                pesan = "Koneksi terputus. Periksa koneksi ke backend, lalu coba lagi."
            } catch (e: Exception) {
                pesan = "$namaAksi gagal: ${e.localizedMessage}"
            } finally {
                sibuk = false
            }
        }
    }

    fun siapkanFormDaftar() {
        emailTerdaftar = null
        pesan = null
    }

    fun daftar(username: String, email: String, sandi: String) {
        if (sibuk) return

        val nama = username.trim()
        val alamat = email.trim()

        pesan = when {
            nama.length < 3 -> "Username minimal 3 karakter."
            nama.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi."
            !Patterns.EMAIL_ADDRESS.matcher(alamat).matches() -> "Masukkan alamat email yang valid."
            sandi.length < 8 -> "Kata sandi minimal 8 karakter."
            else -> null
        }
        if (pesan != null) return

        jalankan("Daftar akun") {
            try {
                emailTerdaftar = repository.daftar(nama, alamat, sandi)
            } catch (e: HttpException) {
                if (e.code() != 400 && e.code() != 409) throw e

                val isi = e.response()?.errorBody()?.string().orEmpty()
                val error = runCatching { JSONObject(isi) }.getOrNull()

                pesan = when (error?.optString("message")) {
                    "Email sudah digunakan" ->
                        "Email sudah digunakan. Coba masuk dengan email itu."

                    "Username sudah digunakan" ->
                        "Username sudah digunakan. Pilih username lain."

                    else -> error?.optJSONArray("errors")
                        ?.optJSONObject(0)
                        ?.optString("msg")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Pendaftaran ditolak. Periksa kembali isianmu."
                }
            }
        }
    }

    fun masuk(email: String, sandi: String) {
        if (email.isBlank() || sandi.isBlank()) {
            pesan = "Isi email dan kata sandi."
            return
        }
        jalankan("Login") {
            token = repository.login(email.trim(), sandi)
            emailTerdaftar = null
            sudahLogin = true
        }
    }

    fun muatHewan() {
        jalankan("Memuat katalog") {
            daftarHewan = repository.ambilDaftarHewan(token)
        }
    }

    fun muatDetailHewan(id: Int) {
        jalankan("Membuka detail") {
            hewanTerpilih = repository.ambilDetailHewan(token, id)
        }
    }

    fun tutupDetail() {
        hewanTerpilih = null
    }

    fun simpanHewan(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaTeks: String,
        status: String,
        selesai: () -> Unit
    ) {
        val harga = hargaTeks.trim().toLongOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            pesan = "Isi nama, jenis, dan harga berupa angka lebih dari 0."
            return
        }

        val tanggal = tanggalLahir.trim().ifEmpty { null }
        if (tanggal != null) {
            try {
                LocalDate.parse(tanggal)
            } catch (e: DateTimeParseException) {
                pesan = "Tanggal tidak valid. Gunakan format YYYY-MM-DD."
                return
            }
        }

        val data = HewanBaru(nama.trim(), jenis.trim(), tanggal, harga, status)
        jalankan("Menyimpan hewan") {
            if (id == null) {
                val baru = repository.tambahHewan(token, data)
                daftarHewan = daftarHewan + baru
            } else {
                val hasil = repository.ubahHewan(token, id, data)
                daftarHewan = daftarHewan.map { if (it.id == id) hasil else it }
            }
            selesai()
        }
    }

    fun hapusHewan(id: Int, selesai: () -> Unit) {
        jalankan("Menghapus hewan") {
            repository.hapusHewan(token, id)
            daftarHewan = daftarHewan.filter { it.id != id }
            hewanTerpilih = null
            selesai()
        }
    }
}