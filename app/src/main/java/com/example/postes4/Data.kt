package com.example.postes4

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "data_warga")
data class Data(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val nik: String,
    val kabupaten: String,
    val kecamatan: String,
    val desa: String,
    val rt: String,
    val rw: String,
    val jenisKelamin: String,
    val statusPernikahan: String
)
