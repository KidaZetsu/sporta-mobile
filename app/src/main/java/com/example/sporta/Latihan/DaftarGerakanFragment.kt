package com.example.sporta.Latihan

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sporta.DetailActivity
import com.example.sporta.R
import com.example.sporta.data.Favorit
import com.example.sporta.data.KatalogRepository
import com.example.sporta.databinding.FragmentDaftarGerakanBinding
import com.example.sporta.ui.pasangFilter
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class DaftarGerakanFragment : Fragment(R.layout.fragment_daftar_gerakan) {
    private var _binding: FragmentDaftarGerakanBinding? = null
    private val binding get() = _binding!!
    private var otot = ""
    private var levelDipilih = 0
    private var hanyaFavorit = false
    private val tingkat by lazy {
        arrayOf(getString(R.string.semua_level), getString(R.string.m4_pemula),
            getString(R.string.m4_menengah), getString(R.string.m4_mahir))
    }
    private lateinit var adapter: GerakanGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDaftarGerakanBinding.bind(view)
        otot = savedInstanceState?.getString("otot").orEmpty()
        levelDipilih = savedInstanceState?.getInt("level") ?: 0
        hanyaFavorit = savedInstanceState?.getBoolean("favorit") ?: false
        adapter = GerakanGridAdapter(
            buka = { gerakan, foto -> DetailActivity.buka(requireActivity(), gerakan, foto) },
            saatBerubah = { terapkanFilter() }
        )
        val config = resources.configuration
        val lebar = 154 * config.fontScale.coerceAtLeast(1f)
        val kolom = ((config.screenWidthDp - 20) / lebar).toInt().coerceIn(1, 4)
        binding.rvGerakan.layoutManager = GridLayoutManager(requireContext(), kolom)
        binding.rvGerakan.adapter = adapter
        binding.etCari.doAfterTextChanged { terapkanFilter() }
        binding.level.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pilih_level)
                .setSingleChoiceItems(tingkat, levelDipilih) { dialog, posisi ->
                    levelDipilih = posisi
                    terapkanFilter()
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.batal, null)
                .show()
        }
        binding.favorit.setOnClickListener {
            hanyaFavorit = !hanyaFavorit
            terapkanFilter()
        }
        binding.reset.setOnClickListener {
            hanyaFavorit = false
            otot = ""
            levelDipilih = 0
            binding.etCari.text?.clear()
            tampilkanKategori()
        }
        parentFragmentManager.setFragmentResultListener("filterOtot", viewLifecycleOwner) { _, data ->
            otot = data.getString("otot").orEmpty()
            hanyaFavorit = data.getBoolean("favorit")
            tampilkanKategori()
        }
        KatalogRepository.katalog.observe(viewLifecycleOwner) {
            binding.sumber.setText(it.status)
            tampilkanKategori()
        }
    }

    private fun tampilkanKategori() {
        val semua = getString(R.string.m4_semua)
        val kategori = KatalogRepository.katalog.value?.gerakan.orEmpty()
            .flatMap { it.otot.split(",").map(String::trim) }.distinct()
        if (otot !in kategori) otot = ""
        binding.filter.pasangFilter(listOf(semua) + kategori, otot.ifEmpty { semua }) {
            otot = if (it == semua) "" else it
            terapkanFilter()
        }
        terapkanFilter()
    }

    private fun terapkanFilter() = with(binding) {
        val kata = etCari.text.toString().trim()
        val tersimpan = Favorit.daftar(requireContext())
        val hasil = KatalogRepository.katalog.value?.gerakan.orEmpty().filter { item ->
            val cocok = item.nama.contains(kata, true) || item.otot.contains(kata, true)
            cocok && (levelDipilih == 0 || item.level == tingkat[levelDipilih]) &&
                (otot.isEmpty() || item.otot.split(",").any { it.trim() == otot }) &&
                (!hanyaFavorit || item.nama in tersimpan)
        }
        adapter.submitList(hasil)
        tvJumlah.text = getString(R.string.jumlah_gerakan, hasil.size)
        kosong.isVisible = hasil.isEmpty()
        binding.level.text = tingkat[levelDipilih]
        favorit.setImageResource(if (hanyaFavorit) R.drawable.ic_disimpan else R.drawable.ic_simpan)
        favorit.contentDescription = getString(if (hanyaFavorit) R.string.semua_katalog else R.string.lihat_favorit)
    }

    override fun onResume() {
        super.onResume()
        terapkanFilter()
        // Favorit dapat berubah di Detail tanpa perubahan isi katalog.
        adapter.notifyItemRangeChanged(0, adapter.itemCount)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("otot", otot)
        outState.putInt("level", levelDipilih)
        outState.putBoolean("favorit", hanyaFavorit)
    }

    override fun onDestroyView() {
        binding.rvGerakan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
