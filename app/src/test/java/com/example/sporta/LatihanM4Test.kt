package com.example.sporta

import com.example.sporta.Latihan.GerakanData
import com.example.sporta.Latihan.ProgramData
import com.example.sporta.Progress.streak
import com.example.sporta.data.entity.RiwayatEntity
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class LatihanM4Test {
    private val zona = ZoneId.of("Asia/Jakarta")
    private val hariIni = LocalDate.of(2026, 12, 12)

    private fun catatan(hariLalu: Long) = RiwayatEntity(
        pemilik = "guest", namaGerakan = "Plank", jumlahSet = 2, jumlahRep = 8,
        tanggal = hariIni.minusDays(hariLalu).atStartOfDay(zona).toInstant().toEpochMilli()
    )

    @Test fun streakMemakaiHariKalenderDanMengabaikanSesiGanda() {
        assertEquals(3, streak(listOf(0L, 0L, 1L, 2L, 4L).map(::catatan), zona, hariIni))
        assertEquals(2, streak(listOf(catatan(1), catatan(2)), zona, hariIni))
        assertEquals(0, streak(listOf(catatan(2)), zona, hariIni))
        assertEquals(0, streak(emptyList(), zona, hariIni))
    }

    @Test fun katalogBawaanLengkapDanSetiapLangkahMemilikiIlustrasi() {
        val gerakan = GerakanData.semua
        assertEquals(12, gerakan.size)
        assertEquals(gerakan.size, gerakan.distinctBy { it.nama }.size)
        assertEquals(gerakan.size, gerakan.distinctBy { it.gambar }.size)
        val langkah = ProgramData.semua.flatMap { it.gerakanBerurutan }
        assertEquals(gerakan.toSet(), langkah.toSet())
    }

    @Test fun programOfflineMempertahankanUrutanDanPengulangan() {
        val program = ProgramData.semua
        assertEquals(6, program.map { it.id }.distinct().size)
        assertEquals(35, program.sumOf { it.gerakanBerurutan.size })
        program.forEach { assertEquals(it.jumlahGerakan, it.gerakanBerurutan.size) }
        assertEquals(listOf("Plank", "Side Plank", "Plank Angkat Kaki", "Plank"),
            program.single { it.id == 4L }.gerakanBerurutan.map { it.nama })
    }
}
