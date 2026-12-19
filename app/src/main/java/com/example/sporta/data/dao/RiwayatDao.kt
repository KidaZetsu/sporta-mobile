package com.example.sporta.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sporta.data.entity.RiwayatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RiwayatDao {

    // Membaca semua catatan, terbaru di atas. Flow: otomatis mengirim daftar baru setiap tabel berubah
    @Query("SELECT * FROM riwayat_latihan WHERE pemilik = :pemilik ORDER BY tanggal DESC")
    fun semuaRiwayat(pemilik: String): Flow<List<RiwayatEntity>>

    // Mengambil satu catatan berdasarkan id (dipakai saat mengubah catatan)
    @Query("SELECT * FROM riwayat_latihan WHERE id = :id AND pemilik = :pemilik")
    suspend fun cariById(id: Int, pemilik: String): RiwayatEntity?

    @Insert
    suspend fun insert(riwayat: RiwayatEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun simpanSesi(riwayat: RiwayatEntity): Long

    @Query("""UPDATE riwayat_latihan SET namaGerakan = :nama, jumlahSet = :setBaru,
              jumlahRep = :rep, detikTahan = :detik, catatan = :catatan WHERE id = :id AND pemilik = :pemilik AND idSesi IS NULL""")
    suspend fun update(id: Int, pemilik: String, nama: String, setBaru: Int, rep: Int, detik: Long, catatan: String): Int

    @Query("DELETE FROM riwayat_latihan WHERE id = :id AND pemilik = :pemilik")
    suspend fun delete(id: Int, pemilik: String): Int
}
