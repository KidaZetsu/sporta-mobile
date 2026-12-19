package com.example.sporta.Progress

import com.example.sporta.data.muatKatalogAktif
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.Sesi
import com.example.sporta.ui.pasangInset
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.example.sporta.Workout.TargetLatihan
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sporta.R
import com.example.sporta.data.AppDatabase
import com.example.sporta.data.entity.RiwayatEntity
import com.example.sporta.databinding.ActivityRiwayatFormBinding
import kotlinx.coroutines.launch

class RiwayatFormActivity : AppCompatActivity() {

    companion object {
        // Kunci Intent untuk id catatan yang akan diubah
        const val EXTRA_ID = "extra_id"
    }

    private lateinit var binding: ActivityRiwayatFormBinding
    private lateinit var db: AppDatabase

    // -1 berarti mode tambah, selain itu mode ubah
    private lateinit var pemilik: String
    private var idUbah = -1
    // Catatan lama yang dimuat dari database (hanya terisi di mode ubah)
    private var riwayatLama: RiwayatEntity? = null

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { muatKatalogAktif() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pasangInset(binding.root)

        pemilik = Sesi.pemilik(this) ?: run { finish(); return }
        db = AppDatabase.getInstance(this)

        // Toolbar dengan tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.form_toolbar)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.actGerakan.doAfterTextChanged { tampilkanSatuan() }
        KatalogRepository.katalog.observe(this) { katalog ->
            tampilkanSatuan()
            supportActionBar?.setSubtitle(katalog.status)
            binding.actGerakan.setAdapter(ArrayAdapter(
                this, android.R.layout.simple_dropdown_item_1line, katalog.gerakan.map { it.nama }
            ))
        }

        // Kalau ada id di Intent, berarti mode ubah
        idUbah = intent.getIntExtra(EXTRA_ID, -1)
        if (idUbah != -1) siapkanModeUbah(idUbah)
        else if (savedInstanceState == null) intent.getStringExtra("namaGerakan")?.let {
            binding.actGerakan.setText(it, false)
        }

        binding.btnSimpan.setOnClickListener { simpan() }
    }

    // Mode ubah: ganti teks, lalu isi kolom dengan data lama dari database
    private fun siapkanModeUbah(id: Int) {
        supportActionBar?.title = getString(R.string.ubah_catatan)
        binding.tvJudulForm.text = getString(R.string.ubah_sesi)
        binding.btnSimpan.text = getString(R.string.simpan_perubahan)

        lifecycleScope.launch {
            val data = try {
                db.riwayatDao().cariById(id, pemilik)
            } catch (e: android.database.SQLException) {
                null
            }
            if (data == null || data.idSesi != null) {
                Toast.makeText(this@RiwayatFormActivity, R.string.riwayat_gagal_akses, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            riwayatLama = data
            // false = jangan memfilter dropdown, supaya semua pilihan tetap muncul
            binding.actGerakan.setText(data.namaGerakan, false)
            binding.etSet.setText(data.jumlahSet.toString())
            val nilai = if (data.detikTahan > 0) data.detikTahan / data.jumlahSet else data.jumlahRep
            binding.etRep.setText(nilai.toString())
            binding.etCatatan.setText(data.catatan)
        }
    }

    // Catatan lama mempertahankan satuan asli meskipun target katalog berubah.
    private fun berbasisWaktu(): Boolean {
        val nama = binding.actGerakan.text.toString()
        val lama = riwayatLama
        if (lama != null && nama == lama.namaGerakan) return lama.detikTahan > 0
        val gerakan = KatalogRepository.katalog.value?.gerakan?.find { it.nama == nama }
        return gerakan != null && TargetLatihan.baca(gerakan.setRep)?.waktu == true
    }

    private fun tampilkanSatuan() {
        val pilihan = KatalogRepository.katalog.value?.gerakan?.find { it.nama == binding.actGerakan.text.toString() }
        binding.ilustrasi.isVisible = pilihan != null
        binding.ilustrasi.setImageResource(pilihan?.gambar ?: 0)
        binding.tilRep.hint = getString(if (berbasisWaktu()) R.string.form_detik else R.string.form_rep)
    }

    private fun simpan() {
        // Mode ubah tapi data lama belum selesai dimuat: tunggu dulu
        if (pemilik != Sesi.pemilik(this)) { finish(); return }
        if (idUbah != -1 && riwayatLama == null) return

        val gerakan = binding.actGerakan.text.toString().trim()
        val jumlahSet = binding.etSet.text.toString().toIntOrNull()
        val nilai = binding.etRep.text.toString().toIntOrNull()
        val catatan = binding.etCatatan.text.toString().trim()

        // Validasi: tampilkan pesan di bawah kolom yang bermasalah
        binding.tilGerakan.error = if (gerakan.isEmpty()) getString(R.string.pilih_gerakan_dulu) else null
        binding.tilSet.error = if (jumlahSet == null || jumlahSet < 1) getString(R.string.minimal_satu) else null
        binding.tilRep.error = if (nilai == null || nilai < 1) getString(R.string.minimal_satu) else null

        if (gerakan.isEmpty() || jumlahSet == null || jumlahSet < 1 ||
            nilai == null || nilai < 1
        ) return

        val waktu = berbasisWaktu()
        val jumlahRep = if (waktu) 0 else nilai
        val detik = if (waktu) jumlahSet.toLong() * nilai else 0L
        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            try {
                val lama = riwayatLama
                if (lama == null) {
                    // Mode tambah: baris baru
                    db.riwayatDao().insert(
                        RiwayatEntity(
                            pemilik = pemilik,
                            namaGerakan = gerakan,
                            jumlahSet = jumlahSet,
                            jumlahRep = jumlahRep,
                            detikTahan = detik,
                            catatan = catatan
                        )
                    )
                    Toast.makeText(this@RiwayatFormActivity, getString(R.string.catatan_tersimpan), Toast.LENGTH_SHORT).show()
                } else {
                    check(db.riwayatDao().update(lama.id, pemilik, gerakan, jumlahSet, jumlahRep, detik, catatan) == 1)
                    Toast.makeText(this@RiwayatFormActivity, getString(R.string.catatan_diperbarui), Toast.LENGTH_SHORT).show()
                }
                if (intent.hasExtra("namaGerakan")) {
                    startActivity(android.content.Intent(this@RiwayatFormActivity, com.example.sporta.BaseActivity::class.java)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        .putExtra("bukaProgress", true))
                }
                finish()
            } catch (e: Exception) {
                binding.btnSimpan.isEnabled = true
                Toast.makeText(this@RiwayatFormActivity, getString(R.string.gagal_simpan), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Tombol back di Toolbar
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}