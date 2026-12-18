package com.example.sporta.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Satu objek RiwayatEntity = satu baris pada tabel riwayat_latihan
@Entity(
    tableName = "riwayat_latihan",
    indices = [Index(value = ["idSesi"], unique = true)]
)
data class RiwayatEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(defaultValue = "'guest'") val pemilik: String,
    val namaGerakan: String,
    val jumlahSet: Int,
    val jumlahRep: Int,
    val catatan: String = "",
    val tanggal: Long = System.currentTimeMillis(),
    val idSesi: String? = null,
    @ColumnInfo(defaultValue = "0") val durasiMs: Long = 0,
    @ColumnInfo(defaultValue = "0") val detikTahan: Long = 0,
    val repetisiSesi: Long? = null
) {
    // Catatan manual menyimpan repetisi per set. Program bisa memuat target yang berbeda.
    fun totalRep(): Long = repetisiSesi ?: jumlahSet.toLong() * jumlahRep
}