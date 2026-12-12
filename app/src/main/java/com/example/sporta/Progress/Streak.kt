package com.example.sporta.Progress

import com.example.sporta.data.entity.RiwayatEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun streak(riwayat: List<RiwayatEntity>, zona: ZoneId = ZoneId.systemDefault(),
           hariIni: LocalDate = LocalDate.now(zona)): Int {
    val hariLatihan = riwayat.map { Instant.ofEpochMilli(it.tanggal).atZone(zona).toLocalDate() }.toSet()
    var hari = if (hariIni in hariLatihan) hariIni else hariIni.minusDays(1)
    var jumlah = 0
    while (hari in hariLatihan) {
        jumlah++
        hari = hari.minusDays(1)
    }
    return jumlah
}
