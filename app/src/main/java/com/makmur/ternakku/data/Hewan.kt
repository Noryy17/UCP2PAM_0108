package com.makmur.ternakku.data

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Long,
    val status: String
)

data class DaftarHewanResponse(
    val success: Boolean,
    val data: List<Hewan>
)

data class HewanBaru(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Long,
    val status: String = "tersedia"
)

data class DetailHewanResponse(
    val success: Boolean,
    val data: Hewan
)