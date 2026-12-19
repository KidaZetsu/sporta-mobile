package com.example.sporta

import android.animation.ValueAnimator
import android.app.Activity
import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.sporta.Gerakan.GerakanModel
import com.example.sporta.Progress.RiwayatFormActivity
import com.example.sporta.Workout.Langkah
import com.example.sporta.Workout.LatihanActivity
import com.example.sporta.Workout.TargetLatihan
import com.example.sporta.data.Favorit
import com.example.sporta.data.Pengaturan
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.ActivityDetailBinding
import com.example.sporta.databinding.ItemPetunjukBinding
import com.example.sporta.ui.ikonOtot
import com.example.sporta.ui.pasangInset
import com.example.sporta.ui.tampilkanLevel
import com.google.android.material.snackbar.Snackbar

class DetailActivity : AppCompatActivity() {
    companion object {
        fun buka(context: Context, gerakan: GerakanModel, foto: View? = null) {
            val intent = Intent(context, DetailActivity::class.java).apply {
                putExtra("nama", gerakan.nama)
                putExtra("otot", gerakan.otot)
                putExtra("setRep", gerakan.setRep)
                putExtra("level", gerakan.level)
                putExtra("gambar", gerakan.gambar)
                putExtra("deskripsi", gerakan.deskripsi)
            }
            val opsi = if (context is Activity && foto != null && ValueAnimator.areAnimatorsEnabled()) {
                ActivityOptions.makeSceneTransitionAnimation(context, foto, gerakan.nama).toBundle()
            } else null
            context.startActivity(intent, opsi)
        }
    }

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        pasangInset(binding.root)

        val nama = intent.getStringExtra("nama").orEmpty()
        val otot = intent.getStringExtra("otot").orEmpty()
        binding.judul.text = nama
        binding.level.tampilkanLevel(intent.getStringExtra("level").orEmpty())
        binding.foto.transitionName = nama
        binding.foto.setImageResource(intent.getIntExtra("gambar", R.drawable.ic_gerakan))
        binding.otot.text = otot
        binding.ikonOtot.setImageResource(ikonOtot[otot.substringBefore(',').trim()] ?: R.drawable.ic_gerakan)
        Favorit.pasang(binding.favorit, nama)
        val teks = intent.getStringExtra("setRep").orEmpty()
        val target = TargetLatihan.baca(teks)
        tampilkanTarget(teks, target)
        val deskripsi = intent.getStringExtra("deskripsi").orEmpty()
        deskripsi.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }.forEachIndexed { i, teks ->
            val baris = ItemPetunjukBinding.inflate(layoutInflater, binding.petunjuk, false)
            baris.nomor.text = getString(R.string.nomor_langkah, i + 1)
            baris.isi.text = teks
            binding.petunjuk.addView(baris.root)
        }
        binding.mulai.setOnClickListener {
            if (target == null) {
                Snackbar.make(binding.root, R.string.sesi_tidak_valid, Snackbar.LENGTH_LONG).show()
            } else {
                val langkah = Langkah(nama, intent.getIntExtra("gambar", R.drawable.ic_gerakan), deskripsi, target)
                LatihanActivity.buka(this, nama, listOf(langkah))
            }
        }
        binding.kembali.setOnClickListener { finishAfterTransition() }
        binding.btnCatat.setOnClickListener {
            startActivity(Intent(this, RiwayatFormActivity::class.java).putExtra("namaGerakan", nama))
        }
        binding.btnPanduan.setOnClickListener { bukaYoutube(nama) }
    }

    private fun tampilkanTarget(teks: String, hasil: TargetLatihan?) = with(binding) {
        target.isVisible = hasil == null
        statistik.isVisible = hasil != null
        target.text = teks
        if (hasil != null) {
            setLatihan.nilai.text = hasil.set.toString()
            setLatihan.label.setText(R.string.label_set)
            jumlah.nilai.text = hasil.jumlah.toString()
            jumlah.label.setText(if (hasil.waktu) R.string.label_durasi else R.string.label_rep)
            val detik = Sesi.pemilik(this@DetailActivity)?.let { Pengaturan(this@DetailActivity, it).istirahat }
            istirahat.nilai.text = getString(R.string.waktu_istirahat, detik ?: TargetLatihan.ISTIRAHAT)
            istirahat.label.setText(R.string.label_istirahat)
        }
    }

    private fun bukaYoutube(nama: String) {
        val hasil = Uri.parse("https://www.youtube.com/results").buildUpon()
            .appendQueryParameter("search_query", getString(R.string.pencarian_youtube, nama))
            .build()
        val tautan = Intent(Intent.ACTION_VIEW, hasil)
        try {
            startActivity(Intent(tautan).setPackage("com.google.android.youtube"))
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(tautan)
            } catch (_: ActivityNotFoundException) {
                Snackbar.make(binding.root, R.string.youtube_gagal, Snackbar.LENGTH_LONG).show()
            }
        }
    }
}
