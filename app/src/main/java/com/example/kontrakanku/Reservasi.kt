package com.example.kontrakanku

data class Reservasi(
    val id: Int,
    val username: String,
    val noHp: String,
    val namaKamar: String,
    val tanggalReservasi: String,
    val catatan: String,
    val status: String
)