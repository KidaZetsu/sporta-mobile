package com.example.sporta.Workout

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.sporta.BaseActivity
import com.example.sporta.R
import com.example.sporta.data.AppDatabase
import com.example.sporta.data.Pengaturan
import com.example.sporta.data.Sesi
import com.example.sporta.data.entity.RiwayatEntity
import com.example.sporta.databinding.ActivityLatihanBinding
import com.example.sporta.ui.pasangInset
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LatihanActivity : AppCompatActivity() {
    companion object {
        private const val SESI = "sesi"

        fun buka(context: Context, nama: String, langkah: List<Langkah>) {
            val pemilik = Sesi.pemilik(context) ?: return
            val opsi = Pengaturan(context, pemilik)
            val sesi = SesiLatihan(nama, pemilik, langkah, opsi.istirahat, opsi.getaran)
            context.startActivity(Intent(context, LatihanActivity::class.java).putExtra(SESI, sesi))
        }
    }

    private lateinit var b: ActivityLatihanBinding
    private lateinit var sesi: SesiLatihan
    private var terakhir = 0L
    private var menyimpan = false
    private var detikTerakhir = -1L
    private var faseTerakhir: Fase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sesi = savedInstanceState?.let { BundleCompat.getSerializable(it, SESI, SesiLatihan::class.java) }
            ?: IntentCompat.getSerializableExtra(intent, SESI, SesiLatihan::class.java)
            ?: run { finish(); return }
        b = ActivityLatihanBinding.inflate(layoutInflater)
        setContentView(b.root)
        pasangInset(b.root)
        onBackPressedDispatcher.addCallback(this) { keluar() }
        b.keluar.setOnClickListener { keluar() }
        b.info.setOnClickListener {
            aturJeda(true)
            MaterialAlertDialogBuilder(this)
                .setTitle(sesi.sekarang.nama)
                .setMessage(sesi.sekarang.deskripsi)
                .setPositiveButton(R.string.tutup_sesi, null)
                .show()
        }
        b.jeda.setOnClickListener { aturJeda(!sesi.jeda) }
        b.aksi.setOnClickListener {
            val fase = sesi.fase
            if (sesi.jeda || (fase == Fase.AKTIF && sesi.sekarang.target.waktu)) {
                keluar()
            } else {
                perbaruiWaktu()
                // Jangan mengonfirmasi set baru jika hitung mundur berakhir saat tombol ditekan.
                if (sesi.fase == fase) {
                    sesi.konfirmasi()
                    tampilkan()
                }
            }
        }
        b.mundur.setOnClickListener { pindah(sesi.posisi - 1) }
        b.maju.setOnClickListener { pindah(sesi.posisi + 1) }
        b.hasil.simpan.setOnClickListener { simpan() }
        tampilkan()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                terakhir = SystemClock.elapsedRealtime()
                while (sesi.fase != Fase.RINGKASAN) {
                    if (!sesi.jeda) perbaruiWaktu()
                    delay(100)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::sesi.isInitialized && sesi.pemilik != Sesi.pemilik(this)) finish()
    }

    override fun onPause() {
        if (::sesi.isInitialized && sesi.fase != Fase.RINGKASAN) aturJeda(true)
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::sesi.isInitialized) outState.putSerializable(SESI, sesi)
        super.onSaveInstanceState(outState)
    }

    private fun perbaruiWaktu() {
        val kini = SystemClock.elapsedRealtime()
        val faseLama = sesi.fase
        if (terakhir > 0) sesi.hitung(kini - terakhir)
        terakhir = kini
        if (sesi.fase != faseLama) tampilkan() else tampilkanAngka()
    }

    private fun aturJeda(jeda: Boolean) {
        if (sesi.fase == Fase.RINGKASAN) return
        perbaruiWaktu()
        sesi.jeda = jeda
        tampilkan()
    }

    private fun pindah(tujuan: Int) {
        if (tujuan > sesi.langkah.lastIndex) {
            keluar()
            return
        }
        aturJeda(true)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.sesi_pindah)
            .setMessage(R.string.sesi_pindah_info)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.sesi_pindah_ya) { _, _ ->
                sesi.pindahKe(tujuan)
                aturJeda(false)
            }
            .show()
    }

    private fun keluar() {
        if (menyimpan) return
        aturJeda(true)
        val ringkasan = sesi.fase == Fase.RINGKASAN
        val kosong = sesi.jumlahSet == 0
        val pesan = when {
            ringkasan -> R.string.sesi_buang_info
            kosong -> R.string.sesi_kosong
            else -> R.string.sesi_keluar_info
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(if (ringkasan) R.string.sesi_buang else R.string.sesi_keluar)
            .setMessage(pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(if (ringkasan || kosong) R.string.keluar else R.string.sesi_ringkas) { _, _ ->
                if (ringkasan || kosong) finish()
                else {
                    sesi.akhiri()
                    tampilkan()
                }
            }
            .show()
    }

    private fun tampilkan() = with(b) {
        val fase = sesi.fase
        // Hanya beri tanda saat fase berubah, bukan pada setiap detik atau saat layar dibuat ulang.
        if (sesi.getaran && faseTerakhir != null && faseTerakhir != fase &&
            fase != Fase.TINJAU && fase != Fase.PERSIAPAN && hasWindowFocus()) {
            root.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        faseTerakhir = fase
        val selesai = fase == Fase.RINGKASAN
        aktif.isVisible = !selesai
        info.visibility = if (selesai) View.INVISIBLE else View.VISIBLE
        root.keepScreenOn = !selesai && !sesi.jeda
        if (selesai) {
            tampilkanHasil()
            return@with
        }
        val langkah = sesi.sekarang
        judul.text = if (sesi.langkah.size == 1) getString(R.string.sesi_tunggal) else sesi.judul
        progres.max = sesi.langkah.size
        progres.progress = sesi.posisi + 1
        posisi.text = getString(R.string.sesi_posisi, sesi.posisi + 1, sesi.langkah.size)
        if (nama.text != langkah.nama) {
            foto.setImageResource(langkah.gambar)
            nama.text = langkah.nama
            root.scrollTo(0, 0)
            if (ValueAnimator.areAnimatorsEnabled()) {
                foto.translationX = 20 * resources.displayMetrics.density
                foto.animate().translationX(0f).setDuration(220).start()
            }
        }
        setKe.text = getString(R.string.sesi_set, sesi.setKe, langkah.target.set)
        status.setText(when {
            sesi.jeda -> R.string.sesi_jeda
            fase == Fase.PERSIAPAN -> R.string.sesi_siap
            fase == Fase.ISTIRAHAT -> R.string.sesi_istirahat
            fase == Fase.TINJAU -> R.string.sesi_tuntas
            else -> R.string.sesi_aktif
        })
        mundur.isEnabled = sesi.posisi > 0
        mundur.alpha = if (mundur.isEnabled) 1f else 0.3f
        maju.contentDescription = getString(if (sesi.posisi == sesi.langkah.lastIndex)
            R.string.sesi_keluar else R.string.sesi_berikut)
        jeda.setImageResource(if (sesi.jeda) R.drawable.ic_mainkan else R.drawable.ic_jeda)
        jeda.contentDescription = getString(if (sesi.jeda) R.string.sesi_lanjut else R.string.sesi_pause)
        val repetisi = fase == Fase.AKTIF && !langkah.target.waktu
        satuan.isVisible = repetisi
        val bisaAkhiri = sesi.jeda || (fase == Fase.AKTIF && !repetisi)
        aksi.backgroundTintList = getColorStateList(if (bisaAkhiri) R.color.latar_filter else R.color.sporta_red)
        aksi.setTextColor(getColor(if (bisaAkhiri) R.color.sporta_charcoal else R.color.white))
        aksi.setText(when {
            bisaAkhiri -> R.string.akhiri_sesi
            fase == Fase.PERSIAPAN -> R.string.sesi_sekarang
            fase == Fase.ISTIRAHAT -> R.string.sesi_lewati
            fase == Fase.TINJAU -> R.string.berikutnya
            else -> R.string.sesi_konfirmasi
        })
        val nanti = sesi.langkah.getOrNull(sesi.posisi + 1)
        berikut.isVisible = nanti != null
        if (nanti != null) {
            fotoBerikut.setImageResource(nanti.gambar)
            namaBerikut.text = nanti.nama
            val format = if (nanti.target.waktu) R.string.sesi_waktu_set else R.string.target_riwayat
            targetBerikut.text = getString(format, nanti.target.set, nanti.target.jumlah)
        }
        detikTerakhir = -1
        tampilkanAngka()
    }

    private fun jam(detik: Long) = getString(R.string.sesi_jam, detik / 60, detik % 60)

    private fun tampilkanAngka() = with(b) {
        val sisa = (sesi.sisaMs + 999) / 1000
        val batas = sesi.batasMs
        cincin.progress = if (batas == 0L) 1000 else (sesi.sisaMs * 1000 / batas).toInt()
        if (sisa == detikTerakhir) return@with
        detikTerakhir = sisa
        angka.text = when {
            sesi.fase == Fase.TINJAU -> getString(R.string.selesai)
            batas > 0 -> jam(sisa)
            else -> sesi.sekarang.target.jumlah.toString()
        }
    }

    private fun tampilkanHasil() = with(b.hasil) {
        if (root.isVisible) return@with
        b.judul.setText(R.string.sesi_ringkas)
        root.isVisible = true
        b.root.scrollTo(0, 0)
        val lengkap = sesi.gerakanTuntas == sesi.langkah.size
        judulHasil.setText(if (lengkap) R.string.sesi_sukses else R.string.sesi_sebagian)
        namaSesi.text = sesi.judul
        tuntas.text = getString(R.string.sesi_gerakan, sesi.gerakanTuntas, sesi.langkah.size)
        durasi.nilai.text = jam(sesi.durasiMs / 1000)
        durasi.label.setText(R.string.sesi_durasi)
        setTotal.nilai.text = sesi.jumlahSet.toString()
        setTotal.label.setText(R.string.sesi_total_set)
        rep.nilai.text = sesi.totalRep.toString()
        rep.label.setText(R.string.label_rep)
        tahan.nilai.text = sesi.detikTahan.toString()
        tahan.label.setText(R.string.sesi_tahan)
        rincian.text = sesi.langkah.indices.filter { sesi.setSelesai(it) > 0 }.joinToString("\n") { i ->
            val gerakan = sesi.langkah[i]
            val format = if (gerakan.target.waktu) R.string.sesi_waktu_set else R.string.target_riwayat
            val target = getString(format, sesi.setSelesai(i), gerakan.target.jumlah)
            getString(R.string.sesi_baris, gerakan.nama, target)
        }
        if (ValueAnimator.areAnimatorsEnabled()) {
            medali.scaleX = 0.6f
            medali.scaleY = 0.6f
            medali.animate().scaleX(1f).scaleY(1f).setDuration(300).start()
        }
    }

    private fun simpan() {
        if (menyimpan || sesi.fase != Fase.RINGKASAN || sesi.jumlahSet == 0) return
        if (sesi.pemilik != Sesi.pemilik(this)) {
            finish()
            return
        }
        menyimpan = true
        b.hasil.simpan.isEnabled = false
        val catatan = RiwayatEntity(
            pemilik = sesi.pemilik,
            namaGerakan = sesi.judul,
            jumlahSet = sesi.jumlahSet,
            jumlahRep = 0,
            catatan = b.hasil.rincian.text.toString(),
            idSesi = sesi.id,
            durasiMs = sesi.durasiMs,
            detikTahan = sesi.detikTahan,
            repetisiSesi = sesi.totalRep
        )
        lifecycleScope.launch {
            try {
                AppDatabase.getInstance(applicationContext).riwayatDao().simpanSesi(catatan)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                menyimpan = false
                b.hasil.simpan.isEnabled = true
                Toast.makeText(this@LatihanActivity, R.string.gagal_simpan, Toast.LENGTH_LONG).show()
                return@launch
            }
            startActivity(Intent(this@LatihanActivity, BaseActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("bukaProgress", true))
            finish()
        }
    }
}
