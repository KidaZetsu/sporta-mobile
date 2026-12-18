package com.example.sporta.Home

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Matrix
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.sporta.BaseActivity
import com.example.sporta.DetailActivity
import com.example.sporta.Home.tutorial.TutorialHomeActivity
import com.example.sporta.Program.DetailProgramActivity
import com.example.sporta.Progress.streak
import com.example.sporta.R
import com.example.sporta.data.AppDatabase
import com.example.sporta.data.Katalog
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.ProgramDiikuti
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.FragmentHomeBinding
import com.example.sporta.databinding.ItemHariBinding
import com.example.sporta.databinding.ItemOtotBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {
    private val ikonOtot = mapOf(
        "Dada" to R.drawable.otot_dada,
        "Perut" to R.drawable.otot_perut,
        "Kaki" to R.drawable.otot_kaki,
        "Lengan" to R.drawable.otot_lengan,
        "Bahu" to R.drawable.otot_bahu,
        "Bokong" to R.drawable.otot_bokong
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val b = FragmentHomeBinding.bind(view)
        val host = requireActivity() as BaseActivity
        val pemilik = Sesi.pemilik(host) ?: return
        val nama = Sesi.nama(host).trim().ifBlank { getString(R.string.auth_tamu) }
        b.sapaan.text = getString(R.string.halo_nama, nama.substringBefore(' '))
        b.avatar.text = nama.substring(0, nama.offsetByCodePoints(0, 1)).uppercase()
        b.avatar.contentDescription = getString(R.string.aksi_profil, nama)
        b.avatar.setOnClickListener { host.bukaProfil() }
        b.semua.setOnClickListener { host.bukaGerakan() }
        b.tutorial.setOnClickListener { startActivity(Intent(host, TutorialHomeActivity::class.java)) }
        // Pertahankan wajah di sisi kanan saat kartu meninggi akibat ukuran teks.
        b.banner.addOnLayoutChangeListener { foto, _, _, _, _, _, _, _, _ ->
            val gambar = b.banner.drawable
            val skala = maxOf(
                foto.width.toFloat() / gambar.intrinsicWidth,
                foto.height.toFloat() / gambar.intrinsicHeight
            )
            b.banner.imageMatrix = Matrix().apply {
                setScale(skala, skala)
                postTranslate(foto.width - gambar.intrinsicWidth * skala, 0f)
            }
        }
        amatiPekan(b, pemilik)

        val hari = LocalDate.now().dayOfYear - 1
        val judul = resources.getStringArray(R.array.judul_tips)
        val isi = resources.getStringArray(R.array.isi_tips)
        b.judulTip.text = judul[hari % judul.size]
        b.isiTip.text = isi[hari % isi.size]
        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            tampilkanKatalog(b, katalog, host, hari)
        }

        if (savedInstanceState == null && ValueAnimator.areAnimatorsEnabled()) {
            listOf(b.minggu, b.utama, b.kategori, b.kartu).forEachIndexed { index, kartu ->
                kartu.alpha = 0f
                kartu.translationY = 12 * resources.displayMetrics.density
                kartu.animate().alpha(1f).translationY(0f)
                    .setStartDelay(index * 45L).setDuration(220).start()
            }
        }
    }

    private fun amatiPekan(b: FragmentHomeBinding, pemilik: String) {
        val host = requireActivity()
        val target = host.getSharedPreferences("target_mingguan", Context.MODE_PRIVATE)
        val bahasa = Locale.forLanguageTag("id-ID")
        val hariPekan = DayOfWeek.values().map { hari ->
            val item = ItemHariBinding.inflate(layoutInflater, b.pekan, false)
            item.hari.text = hari.getDisplayName(TextStyle.SHORT, bahasa)
            b.pekan.addView(item.root)
            item
        }
        var jumlah = 0
        fun tampilkanTarget() {
            b.target.text = getString(R.string.target_hasil, jumlah, target.getInt(pemilik, 4))
        }
        b.minggu.setOnClickListener {
            val opsi = Array(7) { getString(R.string.jumlah_hari, it + 1) }
            MaterialAlertDialogBuilder(host)
                .setTitle(R.string.target_dialog)
                .setSingleChoiceItems(opsi, target.getInt(pemilik, 4) - 1) { dialog, posisi ->
                    target.edit().putInt(pemilik, posisi + 1).apply()
                    tampilkanTarget()
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.batal, null)
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppDatabase.getInstance(host).riwayatDao().semuaRiwayat(pemilik)
                    .catch {
                        b.minggu.isVisible = false
                        b.streak.contentDescription = null
                        b.streak.setText(R.string.riwayat_error)
                    }
                    .collect { riwayat ->
                        val zona = ZoneId.systemDefault()
                        val sekarang = LocalDate.now(zona)
                        val senin = sekarang.with(DayOfWeek.MONDAY)
                        // Beberapa catatan pada tanggal yang sama hanya mengisi satu lingkaran.
                        val aktif = riwayat.map { Instant.ofEpochMilli(it.tanggal).atZone(zona).toLocalDate() }.toSet()
                        b.minggu.isVisible = true
                        val rentetan = streak(riwayat, zona, sekarang)
                        b.streak.text = getString(R.string.jumlah_hari, rentetan)
                        b.streak.contentDescription = getString(R.string.streak_hari, rentetan)
                        jumlah = aktif.count { it in senin..sekarang }
                        tampilkanTarget()
                        hariPekan.forEachIndexed { index, item ->
                            val tanggal = senin.plusDays(index.toLong())
                            val selesai = tanggal in aktif && tanggal <= sekarang
                            item.tanda.setBackgroundResource(when {
                                selesai -> R.drawable.bg_aktif
                                tanggal == sekarang -> R.drawable.bg_ini
                                else -> R.drawable.bg_kosong
                            })
                            item.tanda.setImageResource(if (selesai) R.drawable.ic_centang else 0)
                            item.hari.contentDescription = when {
                                selesai -> getString(R.string.hari_selesai, item.hari.text)
                                tanggal == sekarang -> getString(R.string.hari_ini, item.hari.text)
                                else -> item.hari.text
                            }
                        }
                    }
            }
        }
    }

    private fun tampilkanKatalog(b: FragmentHomeBinding, katalog: Katalog, host: BaseActivity, hari: Int) {
        val ids = ProgramDiikuti.ids(host)
        val diikuti = katalog.program.firstOrNull { it.id.toString() in ids }
        val program = diikuti ?: katalog.program.firstOrNull()
        b.utama.isVisible = program != null
        if (program != null) {
            b.labelProgram.setText(if (diikuti == null) R.string.program_pilihan else R.string.program_aktif)
            b.namaProgram.text = program.nama
            val durasi = program.durasi.substringAfter('·').trim().removeSuffix(" per hari")
            b.infoProgram.text = getString(R.string.program_info, durasi, program.jumlahGerakan)
            b.utama.setOnClickListener { DetailProgramActivity.buka(host, program.id) }
        }

        val gerakan = katalog.gerakan
        b.kartu.isVisible = gerakan.isNotEmpty()
        b.judulRekom.isVisible = gerakan.isNotEmpty()
        if (gerakan.isNotEmpty()) {
            val pilihan = gerakan[hari % gerakan.size]
            b.foto.setImageResource(pilihan.gambar)
            b.rekomendasi.text = pilihan.nama
            b.targetRekom.text = pilihan.setRep
            b.kartu.setOnClickListener { DetailActivity.buka(host, pilihan) }
        }

        val kategori = gerakan.flatMap { it.otot.split(",").map(String::trim) }.distinct()
        b.kategori.removeAllViews()
        val urutan = ikonOtot.keys.filter { it in kategori } + kategori.filterNot { it in ikonOtot }
        urutan.forEach { nama ->
            val item = ItemOtotBinding.inflate(layoutInflater, b.kategori, false)
            item.ikon.setImageResource(ikonOtot[nama] ?: R.drawable.ic_gerakan)
            item.nama.text = nama
            item.root.setOnClickListener { host.bukaGerakan(nama) }
            b.kategori.addView(item.root)
        }
    }
}
