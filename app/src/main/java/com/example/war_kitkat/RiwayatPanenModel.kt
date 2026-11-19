package com.example.war_kitkat

data class RiwayatPanenModel(
    val tanggal: String,
    val nettoKg: Double,
    val totalKotor: Double,
    val potonganKasbon: Double,
    val pendapatanBersih: Double,
    val statusKasbon: String // "Lunas" atau "Potong Kasbon"
)