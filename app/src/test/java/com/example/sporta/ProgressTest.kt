package com.example.sporta

import com.example.sporta.Progress.ringkasProgress
import com.example.sporta.data.entity.RiwayatEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ProgressTest {
    private val zona = ZoneId.of("Asia/Jakarta")
    private val kini = LocalDate.of(2027, 1, 3) // Minggu
    private fun catatan(lalu: Long) = RiwayatEntity(
        pemilik = "guest", namaGerakan = "Push Up", jumlahSet = 3, jumlahRep = 12,
        tanggal = kini.minusDays(lalu).atStartOfDay(zona).toInstant().toEpochMilli()
    )

    @Test fun tanpaRiwayat() {
        val data = ringkasProgress(emptyList(), zona, kini)
        assertEquals(List(7) { 0 }, data.sesiPerHari)
        assertEquals(0, data.beruntun)
        assertEquals(0, data.rekor)
        assertEquals(0L, data.durasiMs)
    }

    @Test fun pergantianTahunDanSesiGanda() {
        val daftar = listOf(7L, 6L, 4L, 4L, 3L, 2L, 1L, 0L).map(::catatan)
        val data = ringkasProgress(daftar, zona, kini)
        assertEquals(listOf(1, 0, 2, 1, 1, 1, 1), data.sesiPerHari)
        assertEquals(6, data.hariAktif)
        assertEquals(5, data.beruntun)
        assertEquals(5, data.rekor)
        val senin = ringkasProgress(daftar, zona, kini.plusDays(1))
        assertEquals(0, senin.hariAktif)
        assertEquals(5, senin.beruntun)
    }

    @Test fun rekorBertahanSaatRentetanPutus() {
        val daftar = listOf(13L, 12L, 11L, 10L, 2L, 1L).map(::catatan)
        val data = ringkasProgress(daftar, zona, kini)
        assertEquals(4, data.rekor)
        assertEquals(2, data.beruntun)
        assertEquals(0, ringkasProgress(daftar, zona, kini.plusDays(1)).beruntun)
    }

    @Test fun gabunganRepetisiWaktuDanProgram() {
        val manual = catatan(0)
        val plank = manual.copy(jumlahRep = 0, detikTahan = 135)
        val program = manual.copy(idSesi = "uji", durasiMs = 123456, detikTahan = 45, repetisiSesi = 22)
        val data = ringkasProgress(listOf(manual, plank, program), zona, kini)
        assertEquals(58L, data.repetisi)
        assertEquals(258456L, data.durasiMs)
        assertEquals(1, data.hariAktif)
        assertEquals(3, data.sesiPerHari.last())
    }
}
