package com.example.sporta.Progress

import com.example.sporta.data.Sesi
import android.widget.Toast
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sporta.R
import com.example.sporta.data.AppDatabase
import com.example.sporta.data.entity.RiwayatEntity
import com.example.sporta.databinding.FragmentProgressBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ProgressFragment : Fragment(R.layout.fragment_progress) {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    private var observation: Job? = null
    private lateinit var db: AppDatabase
    private lateinit var riwayatAdapter: RiwayatAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProgressBinding.bind(view)

        // Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(R.string.nav_progress)

        db = AppDatabase.getInstance(requireContext())

        // Adapter: aksi hapus dikirim ke fungsi konfirmasiHapus
        riwayatAdapter = RiwayatAdapter(
            onHapusClick = { konfirmasiHapus(it) },
            onItemClick = { bukaForm(it) }
        )

        binding.rvRiwayat.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = riwayatAdapter
        }

        // Tombol + membuka form
        binding.fabTambah.setOnClickListener { bukaForm() }

        binding.statusRiwayat.retry.setOnClickListener { amatiDatabase() }
        amatiDatabase()
    }

    // Membuka form. Tanpa parameter = mode tambah, dengan catatan = mode ubah
    private fun bukaForm(riwayat: RiwayatEntity? = null) {
        if (riwayat?.idSesi != null) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(riwayat.namaGerakan)
                .setMessage(riwayat.catatan)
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

    // Mendengarkan Flow dari DAO: setiap tabel berubah, daftar ikut berubah
    private fun amatiDatabase() {
        observation?.cancel()
        observation = viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                tampilkanStatus(R.string.riwayat_loading)
                val pemilik = Sesi.pemilik(requireContext()) ?: return@repeatOnLifecycle
                db.riwayatDao().semuaRiwayat(pemilik)
                    .catch { tampilkanStatus(R.string.riwayat_error) }
                    .collect { daftar ->
                        riwayatAdapter.submitList(daftar)
                        if (daftar.isEmpty()) {
                            tampilkanStatus(R.string.riwayat_empty)
                            binding.tvRingkasan.isVisible = true
                            binding.tvRingkasan.text = getString(R.string.statistik_latihan, 0, 0, 0)
                        } else {
                            binding.statusRiwayat.root.isVisible = false
                            binding.rvRiwayat.isVisible = true
                            binding.tvRingkasan.isVisible = true
                            val totalRep = daftar.sumOf { it.totalRep() }
                            binding.tvRingkasan.text = getString(R.string.statistik_latihan, daftar.size, totalRep, streak(daftar))
                        }
                    }
            }
        }
    }

    private fun tampilkanStatus(@androidx.annotation.StringRes pesan: Int) {
        binding.rvRiwayat.isVisible = false
        binding.tvRingkasan.isVisible = false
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
        super.onDestroyView()
        _binding = null
    }
}