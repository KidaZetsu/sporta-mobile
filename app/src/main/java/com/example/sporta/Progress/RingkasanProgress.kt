package com.example.sporta.Progress

import com.example.sporta.data.entity.RiwayatEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class RingkasanProgress(
    val beruntun: Int,
    val rekor: Int,
    val repetisi: Long,
    val durasiMs: Long,
    val sesiPerHari: List<Int>
) {
    val hariAktif get() = sesiPerHari.count { it > 0 }
}

fun RiwayatEntity.hari(zona: ZoneId): LocalDate =
    Instant.ofEpochMilli(tanggal).atZone(zona).toLocalDate()

fun ringkasProgress(
    daftar: List<RiwayatEntity>,
    zona: ZoneId = ZoneId.systemDefault(),
    hariIni: LocalDate = LocalDate.now(zona)
): RingkasanProgress {
    val senin = hariIni.with(DayOfWeek.MONDAY)
    val sesi = daftar.groupingBy { it.hari(zona) }.eachCount()
    // Hanya telusuri dari awal tiap rentetan. Dua sesi pada satu hari tetap satu hari aktif.
    var rekor = 0
    for (awal in sesi.keys) {
        if (awal.minusDays(1) in sesi) continue
        var panjang = 1
        while (awal.plusDays(panjang.toLong()) in sesi) panjang++
        rekor = maxOf(rekor, panjang)
    }
    return RingkasanProgress(
        beruntun = streak(daftar, zona, hariIni),
        rekor = rekor,
        repetisi = daftar.sumOf { it.totalRep() },
        // Durasi sesi terpandu sudah mencakup waktu tahan, jangan dijumlahkan dua kali.
        durasiMs = daftar.sumOf { if (it.idSesi == null) it.detikTahan * 1000L else it.durasiMs },
        sesiPerHari = List(7) {
            val hari = senin.plusDays(it.toLong())
            if (hari > hariIni) 0 else sesi[hari] ?: 0
        }
    )
}
