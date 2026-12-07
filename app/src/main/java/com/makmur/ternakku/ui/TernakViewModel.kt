package com.makmur.ternakku.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.ternakku.data.TernakRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.makmur.ternakku.data.Hewan

class TernakViewModel : ViewModel() {
    private val repository = TernakRepository()

    var sibuk by mutableStateOf(false)
        private set

    var pesan by mutableStateOf<String?>(null)
        private set

    var sudahLogin by mutableStateOf(false)
        private set

    var daftarHewan by mutableStateOf<List<Hewan>>(emptyList())
        private set

    fun muatHewan() {
        viewModelScope.launch {
            sibuk = true
            try {
                daftarHewan = repository.ambilDaftarHewan(token)
                pesan = ""
            } catch (e: Exception) {
                pesan = "Gagal memuat katalog: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }

    private var token: String = ""

    fun masuk(email: String, sandi: String) {
        if (sibuk) return

        viewModelScope.launch {
            sibuk = true
            pesan = null

            try {
                token = repository.login(email.trim(), sandi)
                sudahLogin = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                pesan = "Login gagal. Periksa email dan kata sandi."
            } catch (e: IOException) {
                pesan = "Tidak bisa terhubung. Pastikan backend berjalan."
            } catch (e: Exception) {
                pesan = "Terjadi kesalahan: ${e.message}"
            } finally {
                sibuk = false
            }
        }
    }
}