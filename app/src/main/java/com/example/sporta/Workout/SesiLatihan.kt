package com.example.sporta.Workout

import java.io.Serializable
import java.util.UUID

data class TargetLatihan(val set: Int, val jumlah: Int, val waktu: Boolean) : Serializable {
    companion object {
        const val ISTIRAHAT = 45
        private val pola = Regex("""(\d+)\s*set\s*[×x]\s*(\d+)\s*(rep|detik)""", RegexOption.IGNORE_CASE)

        fun baca(teks: String): TargetLatihan? {
            val (set, jumlah, satuan) = pola.matchEntire(teks.trim())?.destructured ?: return null
            val banyakSet = set.toIntOrNull()?.takeIf { it in 1..999 } ?: return null
            val nilai = jumlah.toIntOrNull()?.takeIf { it in 1..86400 } ?: return null
            return TargetLatihan(banyakSet, nilai, satuan.equals("detik", true))
        }
    }
}

data class Langkah(
    val nama: String,
    val gambar: Int,
    val deskripsi: String,
    val target: TargetLatihan
) : Serializable

enum class Fase { PERSIAPAN, AKTIF, ISTIRAHAT, TINJAU, RINGKASAN }

// Simpan urutan saat Mulai ditekan agar perubahan jaringan tidak mengubah sesi berjalan.
class SesiLatihan(
    val judul: String,
    val pemilik: String,
    val langkah: List<Langkah>,
    private val istirahat: Int = TargetLatihan.ISTIRAHAT,
    val getaran: Boolean = true
) : Serializable {
    init {
        require(langkah.isNotEmpty() && istirahat > 0)
    }

    val id = UUID.randomUUID().toString()
    private val selesai = IntArray(langkah.size)
    var posisi = 0
        private set
    var fase = Fase.PERSIAPAN
        private set
    var jeda = false
    var durasiMs = 0L
        private set
    var sisaMs = 3000L
        private set

    val sekarang get() = langkah[posisi]
    val setKe get() = minOf(selesai[posisi] + 1, sekarang.target.set)
    val jumlahSet get() = selesai.sum()
    val gerakanTuntas get() = langkah.indices.count { selesai[it] == langkah[it].target.set }
    val totalRep get() = total(false)
    val detikTahan get() = total(true)
    val batasMs get() = when (fase) {
        Fase.PERSIAPAN -> 3000L
        Fase.ISTIRAHAT -> istirahat * 1000L
        Fase.AKTIF -> if (sekarang.target.waktu) sekarang.target.jumlah * 1000L else 0L
        else -> 0L
    }

    fun setSelesai(index: Int) = selesai[index]

    private fun total(waktu: Boolean) = langkah.indices.sumOf { i ->
        val target = langkah[i].target
        if (target.waktu == waktu) selesai[i] * target.jumlah.toLong() else 0L
    }

    private fun pindah(baru: Fase) {
        fase = baru
        sisaMs = batasMs
    }

    // Selisih waktu monoton menjaga hitung mundur tetap tepat saat satu frame terlambat.
    fun hitung(deltaMs: Long) {
        if (jeda || fase == Fase.RINGKASAN || fase == Fase.TINJAU) return
        var sisa = deltaMs
        while (sisa > 0 && fase != Fase.RINGKASAN) {
            if (batasMs == 0L) {
                if (fase == Fase.AKTIF) durasiMs += sisa
                return
            }
            val terpakai = minOf(sisa, sisaMs)
            if (fase != Fase.PERSIAPAN) durasiMs += terpakai
            sisa -= terpakai
            sisaMs -= terpakai
            if (sisaMs == 0L) {
                if (fase == Fase.AKTIF) setTuntas() else pindah(Fase.AKTIF)
            }
        }
    }

    fun konfirmasi() {
        if (jeda) return
        when (fase) {
            Fase.AKTIF -> if (!sekarang.target.waktu) setTuntas()
            Fase.ISTIRAHAT, Fase.PERSIAPAN -> pindah(Fase.AKTIF)
            Fase.TINJAU -> maju()
            Fase.RINGKASAN -> Unit
        }
    }

    private fun setTuntas() {
        selesai[posisi]++
        if (selesai[posisi] == sekarang.target.set) {
            if (posisi == langkah.lastIndex) {
                akhiri()
                return
            }
            posisi++
        }
        pindah(if (selesai[posisi] == sekarang.target.set) Fase.TINJAU else Fase.ISTIRAHAT)
    }

    // Set yang sudah dikonfirmasi tetap tercatat saat berpindah atau meninjau ulang.
    fun pindahKe(index: Int) {
        if (index !in langkah.indices || fase == Fase.RINGKASAN) return
        posisi = index
        pindah(if (selesai[index] == sekarang.target.set) Fase.TINJAU else Fase.PERSIAPAN)
    }

    fun maju() {
        if (posisi == langkah.lastIndex) akhiri() else pindahKe(posisi + 1)
    }

    fun akhiri() {
        jeda = false
        pindah(Fase.RINGKASAN)
    }
}
