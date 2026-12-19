package com.example.sporta.Progress

import android.animation.ValueAnimator
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Matrix
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sporta.R
import com.example.sporta.data.AppDatabase
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.Sesi
import com.example.sporta.data.entity.RiwayatEntity
import com.example.sporta.databinding.ItemBatangBinding
import com.example.sporta.databinding.ViewProgressBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class ProgressFragment : Fragment(R.layout.fragment_progress) {
    private var _binding: ViewProgressBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var riwayatAdapter: RiwayatAdapter
    private var observation: Job? = null
    private val bahasa = Locale.forLanguageTag("id-ID")
    private val formatHari = DateTimeFormatter.ofPattern("d MMM yyyy", bahasa)
    private var tanggal: LocalDate? = null
    private var tampilSemua = false
    private var daftar = emptyList<RiwayatEntity>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val list = view as RecyclerView
        list.layoutManager = LinearLayoutManager(requireContext())
        _binding = ViewProgressBinding.inflate(layoutInflater, list, false)
        tanggal = savedInstanceState?.getString("tanggal")?.let { LocalDate.parse(it) }
        tampilSemua = savedInstanceState?.getBoolean("semua") == true
        db = AppDatabase.getInstance(requireContext())
        riwayatAdapter = RiwayatAdapter(::konfirmasiHapus, ::bukaForm)
        list.adapter = ConcatAdapter(KepalaProgress(binding.root), riwayatAdapter)
        KatalogRepository.katalog.observe(viewLifecycleOwner) { riwayatAdapter.katalog = it }

        binding.api.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            val foto = binding.api
            val skala = maxOf(foto.width.toFloat() / foto.drawable.intrinsicWidth,
                foto.height.toFloat() / foto.drawable.intrinsicHeight)
            foto.imageMatrix = Matrix().apply {
                setScale(skala, skala)
                postTranslate(foto.width - foto.drawable.intrinsicWidth * skala,
                    (foto.height - foto.drawable.intrinsicHeight * skala) / 2)
            }
        }
        binding.tambah.setOnClickListener {
            // Catatan baru memakai tanggal hari ini.
            tanggal = null
            bukaForm()
        }
        binding.kalender.isEnabled = false
        binding.kalender.setOnClickListener {
            val awal = tanggal ?: LocalDate.now()
            val dialog = DatePickerDialog(requireContext(), { _, tahun, bulan, hari ->
                pilihHari(LocalDate.of(tahun, bulan + 1, hari))
            }, awal.year, awal.monthValue - 1, awal.dayOfMonth)
            dialog.datePicker.maxDate = System.currentTimeMillis()
            dialog.show()
        }
        binding.semua.setOnClickListener {
            tampilSemua = tanggal != null || !tampilSemua
            tanggal = null
            tampilkanDaftar()
        }
        binding.statusRiwayat.retry.setOnClickListener { amatiDatabase() }
        amatiDatabase()
    }

    private fun amatiDatabase() {
        observation?.cancel()
        observation = viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val pemilik = Sesi.pemilik(requireContext()) ?: return@repeatOnLifecycle
                if (daftar.isEmpty()) tampilkanStatus(R.string.riwayat_loading)
                db.riwayatDao().semuaRiwayat(pemilik)
                    .catch {
                        binding.kalender.isEnabled = false
                        daftar = emptyList()
                        riwayatAdapter.submitList(emptyList())
                        binding.semua.isVisible = false
                        tampilkanStatus(R.string.riwayat_error)
                    }
                    .collect {
                        binding.kalender.isEnabled = true
                        daftar = it
                        tampilkanRingkasan(pemilik)
                        tampilkanDaftar()
                    }
            }
        }
    }

    private fun tampilkanRingkasan(pemilik: String) = with(binding) {
        ringkasan.isVisible = true
        val kini = LocalDate.now()
        val data = ringkasProgress(daftar, hariIni = kini)
        rentetan.text = getString(R.string.jumlah_hari, data.beruntun)
        rekor.text = getString(R.string.rekor_terbaik, data.rekor)
        sesi.nilai.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_program, 0, 0, 0)
        sesi.nilai.text = daftar.size.toString()
        sesi.label.setText(R.string.total_sesi)
        repetisi.nilai.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_gerakan, 0, 0, 0)
        repetisi.nilai.text = data.repetisi.toString()
        repetisi.label.setText(R.string.label_rep)
        val detik = data.durasiMs / 1000
        durasi.nilai.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_durasi, 0, 0, 0)
        durasi.nilai.text = (if (detik < 60) detik else detik / 60).toString()
        durasi.label.setText(if (detik < 60) R.string.unit_detik else R.string.unit_menit)
        statistik.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.statistik_judul)
                .setMessage(getString(R.string.statistik_info, daftar.size, data.repetisi, detik / 60, detik % 60))
                .setPositiveButton(R.string.tutup_sesi, null)
                .show()
        }
        val tujuan = requireContext().getSharedPreferences("target_mingguan", Context.MODE_PRIVATE)
        target.text = getString(R.string.target_hasil, data.hariAktif, tujuan.getInt(pemilik, 4))
        val senin = kini.with(DayOfWeek.MONDAY)
        val pendek = DateTimeFormatter.ofPattern("d MMM", bahasa)
        periode.text = getString(R.string.periode_pekan, senin.format(pendek), senin.plusDays(6).format(pendek))
        grafik.removeAllViews()
        val maks = maxOf(1, data.sesiPerHari.max())
        data.sesiPerHari.forEachIndexed { indeks, n ->
            val tgl = senin.plusDays(indeks.toLong())
            val bar = ItemBatangBinding.inflate(layoutInflater, grafik, false)
            grafik.addView(bar.root)
            bar.hari.text = tgl.dayOfWeek.getDisplayName(TextStyle.SHORT, bahasa)
            if (tgl == kini) bar.hari.setTextColor(requireContext().getColor(R.color.sporta_red))
            bar.root.contentDescription = getString(R.string.sesi_harian, tgl.format(formatHari), n)
            if (tgl <= kini) bar.root.setOnClickListener { pilihHari(tgl) }
            bar.isi.isVisible = n > 0
            if (n > 0) {
                bar.jumlah.text = n.toString()
                val tinggi = (84 * resources.displayMetrics.density * n / maks).toInt().coerceAtLeast(1)
                bar.isi.updateLayoutParams { height = tinggi }
                if (tinggi < bar.jumlah.textSize * 1.8f) {
                    bar.jumlah.translationY = -tinggi.toFloat()
                    bar.jumlah.setTextColor(requireContext().getColor(R.color.sporta_charcoal))
                }
                if (ValueAnimator.areAnimatorsEnabled()) {
                    bar.isi.pivotY = tinggi.toFloat()
                    bar.isi.scaleY = 0f
                    bar.isi.animate().scaleY(1f).setStartDelay(indeks * 32L).setDuration(280).start()
                }
            }
        }
    }

    private fun pilihHari(hari: LocalDate) {
        tanggal = hari
        tampilkanDaftar()
        val list = view as? RecyclerView ?: return
        list.post {
            if (_binding != null) {
                val jarak = binding.root.top + binding.judul.top
                if (ValueAnimator.areAnimatorsEnabled()) list.smoothScrollBy(0, jarak)
                else list.scrollBy(0, jarak)
            }
        }
    }

    private fun tampilkanDaftar() = with(binding) {
        val dipilih = tanggal
        val zona = ZoneId.systemDefault()
        val hasil = when {
            dipilih != null -> daftar.filter { it.hari(zona) == dipilih }
            tampilSemua -> daftar
            else -> daftar.take(3)
        }
        judul.text = dipilih?.format(formatHari) ?: getString(R.string.judul_riwayat)
        semua.isVisible = dipilih != null || daftar.size > 3
        semua.setText(if (dipilih == null && tampilSemua) R.string.ringkas_riwayat else R.string.lihat_riwayat)
        statusRiwayat.root.isVisible = false
        if (hasil.isEmpty()) tampilkanStatus(if (dipilih == null) R.string.riwayat_empty else R.string.tanggal_kosong)
        riwayatAdapter.submitList(hasil)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tanggal", tanggal?.toString())
        outState.putBoolean("semua", tampilSemua)
    }

    // Membuka form. Tanpa parameter = mode tambah, dengan catatan = mode ubah
    private fun bukaForm(riwayat: RiwayatEntity? = null) {
        if (riwayat?.idSesi != null) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(riwayat.namaGerakan)
                .setMessage(getString(R.string.hasil_sesi, riwayat.jumlahSet,
                    riwayat.totalRep(), riwayat.detikTahan, riwayat.durasiMs / 60000,
                    riwayat.durasiMs / 1000 % 60) + "\n\n" + riwayat.catatan)
                .setPositiveButton(R.string.tutup_sesi, null)
                .show()
            return
        }
        val intent = Intent(requireContext(), RiwayatFormActivity::class.java)
        if (riwayat != null) {
            intent.putExtra(RiwayatFormActivity.EXTRA_ID, riwayat.id)
        }
        startActivity(intent)
    }

    private fun tampilkanStatus(@androidx.annotation.StringRes pesan: Int) {
        binding.ringkasan.isVisible = pesan == R.string.riwayat_empty || pesan == R.string.tanggal_kosong
        binding.statusRiwayat.apply {
            root.isVisible = true
            message.setText(pesan)
            progress.isVisible = pesan == R.string.riwayat_loading
            retry.isVisible = pesan == R.string.riwayat_error
        }
    }

    // Dialog konfirmasi sebelum menghapus
    private fun konfirmasiHapus(riwayat: RiwayatEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.hapus_catatan)
            .setMessage(getString(R.string.konfirmasi_hapus, riwayat.namaGerakan))
            .setPositiveButton(R.string.hapus) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val pemilik = Sesi.pemilik(requireContext()) ?: return@launch
                    try {
                        check(db.riwayatDao().delete(riwayat.id, pemilik) == 1)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), R.string.riwayat_hapus_gagal, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    override fun onDestroyView() {
        (view as? RecyclerView)?.adapter = null
        super.onDestroyView()
        _binding = null
    }
}

// Satu daftar bergulir agar hanya baris riwayat yang terlihat yang perlu dibuat.
private class KepalaProgress(private val kepala: View) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun getItemCount() = 1
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        object : RecyclerView.ViewHolder(kepala) {}
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
}
