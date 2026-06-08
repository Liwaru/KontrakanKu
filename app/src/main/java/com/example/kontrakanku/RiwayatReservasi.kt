package com.example.kontrakanku

data class RiwayatReservasi(
    val id: Int,
    val namaKontrakan: String,
    val namaKamar: String,
    val harga: String,
    val tanggalReservasi: String,
    val catatan: String,
    val status: String
)