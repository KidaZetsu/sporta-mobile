package com.example.sporta.Home

import android.content.Intent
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
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.ProgramDiikuti
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.FragmentHomeBinding
import com.google.android.material.chip.Chip
import java.time.LocalDate
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentHomeBinding.bind(view)
        val host = requireActivity() as BaseActivity
        val pemilik = Sesi.pemilik(host) ?: return
        b.sapaan.text = getString(R.string.auth_sapaan, Sesi.nama(host))
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppDatabase.getInstance(host).riwayatDao().semuaRiwayat(pemilik)
                    .catch { b.streak.setText(R.string.riwayat_error) }
                    .collect { b.streak.text = getString(R.string.streak_hari, streak(it)) }
            }
        }
        val hari = LocalDate.now().dayOfYear - 1
        val judul = resources.getStringArray(R.array.judul_tips)
        val isi = resources.getStringArray(R.array.isi_tips)
        b.judulTip.text = judul[hari % judul.size]
        b.isiTip.text = isi[hari % isi.size]
        b.tutorial.setOnClickListener { startActivity(Intent(host, TutorialHomeActivity::class.java)) }
        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            val ids = ProgramDiikuti.ids(host)
            val program = katalog.program.firstOrNull { it.id.toString() in ids }
            b.utama.text = program?.let { getString(R.string.lanjut_program, it.nama) } ?: getString(R.string.pilih_gerakan)
            b.utama.setOnClickListener {
                if (program == null) host.bukaGerakan() else DetailProgramActivity.buka(host, program.id)
            }
            val gerakan = katalog.gerakan
            val pilihan = if (gerakan.isEmpty()) null else gerakan[hari % gerakan.size]
            b.kartu.isVisible = pilihan != null
            b.judulRekom.isVisible = pilihan != null
            if (pilihan != null) {
                b.foto.setImageResource(pilihan.gambar)
                b.rekomendasi.text = getString(R.string.rekomendasi_info, pilihan.nama, pilihan.setRep)
                b.kartu.setOnClickListener { DetailActivity.buka(host, pilihan) }
            }
            b.kategori.removeAllViews()
            gerakan.flatMap { it.otot.split(",").map(String::trim) }.distinct().forEach { nama ->
                b.kategori.addView(Chip(host).apply {
                    setEnsureMinTouchTargetSize(true)
                    text = nama
                    setOnClickListener { host.bukaGerakan(nama) }
                })
            }
        }
    }
}
