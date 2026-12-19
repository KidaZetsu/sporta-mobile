package com.example.sporta.Profil

import android.animation.ValueAnimator
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.sporta.BaseActivity
import com.example.sporta.BuildConfig
import com.example.sporta.Home.tutorial.TutorialHomeActivity
import com.example.sporta.LoginActivity
import com.example.sporta.R
import com.example.sporta.data.Favorit
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.Pengaturan
import com.example.sporta.data.ProgramDiikuti
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.DialogNamaBinding
import com.example.sporta.databinding.FragmentProfilBinding
import com.example.sporta.databinding.ItemMenuProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProfilFragment : Fragment(R.layout.fragment_profil) {
    private val pemilih = registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) perbaruiFoto(uri)
    }

    private lateinit var pemilik: String
    private lateinit var opsi: Pengaturan

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentProfilBinding.bind(view)
        val host = requireActivity() as BaseActivity
        pemilik = Sesi.pemilik(host) ?: return
        opsi = Pengaturan(host, pemilik)
        val tamu = pemilik == Sesi.TAMU
        tampilkanNama(b)
        FotoProfil.tampilkan(b.foto, pemilik)
        b.ubah.setOnClickListener { ubahNama(b) }
        b.avatar.setOnClickListener { ubahFoto(b) }
        b.status.setText(if (tamu) R.string.mode_tamu else R.string.akun_sporta)
        b.penjelasan.setText(if (tamu) R.string.profil_tamu else R.string.riwayat_perangkat)

        b.target.isi(R.string.target_mingguan, R.drawable.ic_program)
        b.program.isi(R.string.program_aktif, R.drawable.ic_lapis, R.color.level_menengah_teks, R.color.sporta_orange_soft)
        b.favorit.isi(R.string.gerakan_favorit, R.drawable.ic_simpan, R.color.sporta_charcoal, R.color.latar_filter)
        fun tampilkanTarget() {
            b.target.nilai.text = getString(R.string.jumlah_hari, opsi.hari)
        }
        tampilkanTarget()
        b.target.root.setOnClickListener { opsi.pilihTarget(host, ::tampilkanTarget) }
        b.program.root.setOnClickListener { host.bukaProgramDiikuti() }
        b.favorit.root.setOnClickListener { host.bukaGerakan(favorit = true) }
        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            val program = ProgramDiikuti.ids(host)
            val favorit = Favorit.daftar(host)
            b.program.nilai.text = katalog.program.count { it.id.toString() in program }.toString()
            b.favorit.nilai.text = katalog.gerakan.count { it.nama in favorit }.toString()
        }

        b.istirahat.isi(R.string.atur_istirahat, R.drawable.ic_durasi)
        b.istirahat.nilai.text = getString(R.string.durasi_istirahat, opsi.istirahat)
        b.istirahat.root.setOnClickListener { pilihIstirahat(b) }
        b.getaran.isi(R.string.getaran, R.drawable.ic_getar, R.color.level_menengah_teks, R.color.sporta_orange_soft)
        b.getaran.panah.isVisible = false
        b.getaran.sakelar.apply {
            isVisible = true
            isChecked = opsi.getaran
            contentDescription = getString(R.string.getaran_info)
            setOnCheckedChangeListener { _, aktif -> opsi.getaran = aktif }
        }
        b.getaran.root.setOnClickListener { b.getaran.sakelar.performClick() }
        b.panduan.isi(R.string.tutorial_sporta, R.drawable.ic_buku, R.color.sporta_charcoal, R.color.latar_filter)
        b.panduan.root.setOnClickListener { startActivity(Intent(host, TutorialHomeActivity::class.java)) }
        b.tentang.isi(R.string.tentang_sporta, R.drawable.ic_tentang, R.color.sporta_charcoal, R.color.latar_filter)
        b.tentang.root.setOnClickListener {
            MaterialAlertDialogBuilder(host)
                .setTitle(R.string.tentang_sporta)
                .setMessage(getString(R.string.tentang_isi, BuildConfig.VERSION_NAME))
                .setPositiveButton(R.string.tutup_sesi, null).show()
        }
        if (tamu) b.sesi.setIconResource(R.drawable.ic_profil)
        b.sesi.setText(if (tamu) R.string.masuk_daftar else R.string.keluar)
        b.sesi.setOnClickListener {
            if (tamu) bukaLogin() else MaterialAlertDialogBuilder(host)
                .setMessage(R.string.konfirmasi_keluar)
                .setPositiveButton(R.string.keluar) { _, _ -> bukaLogin() }
                .setNegativeButton(R.string.batal, null).show()
        }
        if (savedInstanceState == null && ValueAnimator.areAnimatorsEnabled()) {
            listOf(b.identitas, b.kartuLatihanSaya, b.kartuPengaturan).forEachIndexed { i, kartu ->
                kartu.alpha = 0f
                kartu.translationY = 12 * resources.displayMetrics.density
                kartu.animate().alpha(1f).translationY(0f).setStartDelay(45L * i).setDuration(220).start()
            }
        }
    }

    private fun ItemMenuProfilBinding.isi(
        judul: Int, gambar: Int, warna: Int = R.color.sporta_red, latar: Int = R.color.latar_mahir
    ) {
        label.setText(judul)
        ikon.setImageResource(gambar)
        ikon.setColorFilter(requireContext().getColor(warna))
        ikon.backgroundTintList = requireContext().getColorStateList(latar)
    }

    private fun tampilkanNama(b: FragmentProfilBinding) {
        val nama = Sesi.nama(requireContext()).trim().ifBlank { getString(R.string.auth_tamu) }
        b.nama.text = nama
        b.inisial.text = nama.substring(0, nama.offsetByCodePoints(0, 1)).uppercase()
    }

    private fun ubahNama(b: FragmentProfilBinding) {
        val form = DialogNamaBinding.inflate(layoutInflater)
        form.nama.setText(b.nama.text)
        form.nama.selectAll()
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.ubah_nama)
            .setMessage(R.string.nama_lokal)
            .setView(form.root)
            .setNegativeButton(R.string.batal, null)
            .setNeutralButton(R.string.nama_asli) { _, _ ->
                opsi.nama = null
                tampilkanNama(b)
            }
            .setPositiveButton(R.string.simpan, null)
            .show()
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val baru = form.nama.text.toString().trim()
            if (baru.isBlank()) {
                form.root.error = getString(R.string.auth_invalid_nama)
            } else {
                opsi.nama = baru
                tampilkanNama(b)
                dialog.dismiss()
            }
        }
    }

    private fun pilihIstirahat(b: FragmentProfilBinding) {
        val detik = listOf(15, 30, 45, 60, 90, 120)
        val pilihan = detik.map { getString(R.string.durasi_istirahat, it) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.atur_istirahat)
            .setSingleChoiceItems(pilihan, detik.indexOf(opsi.istirahat)) { dialog, i ->
                opsi.istirahat = detik[i]
                b.istirahat.nilai.text = pilihan[i]
                dialog.dismiss()
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun ubahFoto(b: FragmentProfilBinding) {
        fun pilih() {
            try {
                pemilih.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), R.string.foto_gagal, Toast.LENGTH_SHORT).show()
            }
        }
        if (b.foto.drawable == null) return pilih()
        val pilihan = arrayOf(getString(R.string.pilih_foto), getString(R.string.hapus_foto))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.ubah_foto)
            .setItems(pilihan) { _, i -> if (i == 0) pilih() else perbaruiFoto(null) }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun perbaruiFoto(uri: Uri?) {
        val b = FragmentProfilBinding.bind(view ?: return)
        val app = requireContext().applicationContext
        if (Sesi.pemilik(app) != pemilik) return
        viewLifecycleOwner.lifecycleScope.launch {
            b.avatar.isEnabled = false
            try {
                FotoProfil.simpan(app, pemilik, uri)
                FotoProfil.tampilkan(b.foto, pemilik)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast.makeText(app, R.string.foto_gagal, Toast.LENGTH_SHORT).show()
            } finally {
                b.avatar.isEnabled = true
            }
        }
    }

    private fun bukaLogin() {
        Sesi.keluar(requireContext())
        startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
    }
}
