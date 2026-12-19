package com.example.sporta

import com.example.sporta.Latihan.GerakanData
import com.example.sporta.Workout.Fase
import com.example.sporta.Workout.Langkah
import com.example.sporta.Workout.SesiLatihan
import com.example.sporta.Workout.TargetLatihan
import com.example.sporta.data.entity.RiwayatEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SesiLatihanTest {
    private val plank = Langkah("Plank", 0, "", TargetLatihan(1, 45, true))
    private val squat = Langkah("Squat", 0, "", TargetLatihan(2, 15, false))

    @Test fun membacaKatalogDanMenolakTargetRusak() {
        GerakanData.semua.forEach { assertNotNull(TargetLatihan.baca(it.setRep)) }
        assertEquals(TargetLatihan(3, 45, true), TargetLatihan.baca("3 set × 45 detik"))
        assertEquals(TargetLatihan(2, 12, false), TargetLatihan.baca("2 set x 12 rep"))
        assertNull(TargetLatihan.baca("0 set × 30 detik"))
        assertNull(TargetLatihan.baca("2 set × 999999999999 rep"))
        assertNull(TargetLatihan.baca("waktu bebas"))
    }

    @Test fun timerMemisahkanPersiapanJedaDanWaktuTahan() {
        val sesi = SesiLatihan("Plank", "guest", listOf(plank))
        sesi.hitung(4000)
        assertEquals(44000L, sesi.sisaMs)
        sesi.jeda = true
        sesi.hitung(50000)
        assertEquals(44000L, sesi.sisaMs)
        sesi.jeda = false
        sesi.konfirmasi()
        assertEquals(0, sesi.jumlahSet)
        sesi.hitung(44500)
        assertEquals(Fase.RINGKASAN, sesi.fase)
        assertEquals(45000L, sesi.durasiMs)
        assertEquals(45L, sesi.detikTahan)
        assertEquals(0L, sesi.totalRep)
    }

    @Test fun programDenganGerakanBerulangDanIstirahat() {
        val sesi = SesiLatihan("Program", "guest", listOf(plank, squat, plank))
        sesi.hitung(49000)
        assertEquals(Fase.ISTIRAHAT, sesi.fase)
        assertEquals(44000L, sesi.sisaMs)
        sesi.konfirmasi()
        sesi.hitung(12000)
        sesi.konfirmasi()
        assertEquals(2, sesi.setKe)
        sesi.hitung(45000)
        assertEquals(Fase.AKTIF, sesi.fase)
        sesi.konfirmasi()
        sesi.konfirmasi()
        sesi.hitung(45000)
        assertEquals(Fase.RINGKASAN, sesi.fase)
        assertEquals(3, sesi.gerakanTuntas)
        assertEquals(4, sesi.jumlahSet)
        assertEquals(90L, sesi.detikTahan)
        assertEquals(30L, sesi.totalRep)
        assertEquals(148000L, sesi.durasiMs)
    }

    @Test fun kembaliDanLewatiTidakMenggandakanSet() {
        val sesi = SesiLatihan("Program", "guest", listOf(plank, squat))
        sesi.hitung(48000)
        sesi.pindahKe(0)
        assertEquals(Fase.TINJAU, sesi.fase)
        sesi.konfirmasi()
        sesi.hitung(3000)
        sesi.konfirmasi()
        sesi.akhiri()
        assertEquals(1, sesi.gerakanTuntas)
        assertEquals(2, sesi.jumlahSet)
        assertEquals(15L, sesi.totalRep)
        assertEquals(45L, sesi.detikTahan)
    }

    @Test fun pengaturanIstirahatDanGetaranMengikutiSesi() {
        val sesi = SesiLatihan("Squat", "guest", listOf(squat), istirahat = 15, getaran = false)
        sesi.hitung(3000)
        sesi.konfirmasi()
        assertEquals(false, sesi.getaran)
        assertEquals(15000L, sesi.sisaMs)
        sesi.hitung(14999)
        assertEquals(Fase.ISTIRAHAT, sesi.fase)
        sesi.hitung(1)
        assertEquals(Fase.AKTIF, sesi.fase)
        assertEquals(15000L, sesi.durasiMs)
    }

    @Test fun waktuIstirahatAntargerakanTidakMenambahWaktuTahan() {
        val sesi = SesiLatihan("Program", "guest", listOf(plank, squat), istirahat = 120)
        sesi.hitung(48000)
        assertEquals(120000L, sesi.sisaMs)
        sesi.hitung(120000)
        assertEquals(Fase.AKTIF, sesi.fase)
        assertEquals(45L, sesi.detikTahan)
        assertEquals(165000L, sesi.durasiMs)
    }

    @Test fun riwayatManualDanTerpanduBerbedaCaraHitung() {
        val lama = RiwayatEntity(pemilik = "guest", namaGerakan = "Squat", jumlahSet = 2, jumlahRep = 11)
        val program = lama.copy(idSesi = "a", jumlahSet = 6, jumlahRep = 0, repetisiSesi = 30, detikTahan = 45)
        assertEquals(52L, listOf(lama, program).sumOf { it.totalRep() })
    }
}
