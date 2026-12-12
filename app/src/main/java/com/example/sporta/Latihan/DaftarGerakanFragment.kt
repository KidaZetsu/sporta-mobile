package com.example.sporta.Latihan

import com.example.sporta.data.KatalogRepository
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sporta.DetailActivity
import com.example.sporta.Gerakan.GerakanModel
import com.example.sporta.R
import com.example.sporta.databinding.FragmentDaftarGerakanBinding
import com.google.android.material.chip.Chip

class DaftarGerakanFragment : Fragment(R.layout.fragment_daftar_gerakan) {

    private var _binding: FragmentDaftarGerakanBinding? = null
    private val binding get() = _binding!!

    private lateinit var gerakanAdapter: GerakanGridAdapter

    // Dua kondisi filter yang sedang aktif
    private var otot = ""
    private var pilihan = emptyList<String>()
    private var kataKunci = ""
    private var levelDipilih = "Semua"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDaftarGerakanBinding.bind(view)

        // 1. Adapter dengan aksi saat kartu diklik
        gerakanAdapter = GerakanGridAdapter { gerakan -> bukaDetail(gerakan) }

        // 2. RecyclerView butuh LayoutManager DAN adapter
        binding.rvGerakan.apply {
            val config = resources.configuration
            val lebarKartu = 154 * config.fontScale.coerceAtLeast(1f)
            layoutManager = GridLayoutManager(requireContext(),
                ((config.screenWidthDp - 20) / lebarKartu).toInt().coerceIn(1, 4))
            adapter = gerakanAdapter
        }

        // 3. Pencarian: setiap teks berubah, filter ulang
        binding.etCari.doAfterTextChanged { teks ->
            kataKunci = teks?.toString().orEmpty().trim()
            terapkanFilter()
        }

        // 4. Filter level lewat Chip
        binding.chipGroupLevel.setOnCheckedStateChangeListener { group, checkedIds ->
            levelDipilih = checkedIds.firstOrNull()
                ?.let { group.findViewById<Chip>(it).text.toString() }
                ?: "Semua"
            terapkanFilter()
        }

        otot = savedInstanceState?.getString("otot").orEmpty()
        parentFragmentManager.setFragmentResultListener("filterOtot", viewLifecycleOwner) { _, data ->
            otot = data.getString("otot").orEmpty()
            binding.otot.setSelection(pilihan.indexOf(otot).coerceAtLeast(0))
            terapkanFilter()
        }
        binding.otot.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, position: Int, id: Long) {
                otot = pilihan.getOrNull(position).takeUnless { position == 0 }.orEmpty()
                terapkanFilter()
            }
        }
        binding.reset.setOnClickListener {
            binding.etCari.text?.clear()
            binding.chipGroupLevel.check(binding.chipSemua.id)
            binding.otot.setSelection(0)
            otot = ""
            terapkanFilter()
        }
        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            binding.sumber.setText(katalog.status)
            val daftar = listOf(getString(R.string.semua_otot)) +
                katalog.gerakan.flatMap { it.otot.split(",").map(String::trim) }.distinct().sorted()
            if (pilihan != daftar || binding.otot.adapter == null) {
                pilihan = daftar
                binding.otot.adapter = android.widget.ArrayAdapter(requireContext(),
                    android.R.layout.simple_spinner_dropdown_item, daftar)
                binding.otot.setSelection(daftar.indexOf(otot).coerceAtLeast(0))
            }
            terapkanFilter()
        }
    }

    // Gabungkan filter level dan kata kunci, lalu kirim hasilnya ke adapter
    private fun terapkanFilter() {
        val hasil = KatalogRepository.katalog.value?.gerakan.orEmpty().filter { gerakan ->
            val cocokLevel = levelDipilih == "Semua" || gerakan.level == levelDipilih
            val cocokKata = gerakan.nama.contains(kataKunci, ignoreCase = true) ||
                    gerakan.otot.contains(kataKunci, ignoreCase = true)
            cocokLevel && cocokKata && (otot.isEmpty() || gerakan.otot.split(",").any { it.trim() == otot })
        }

        gerakanAdapter.submitList(hasil)
        binding.tvJumlah.text = getString(R.string.jumlah_gerakan, hasil.size)
        binding.reset.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        binding.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    // Pindah ke DetailActivity yang sudah ada, bawa data gerakan
    private fun bukaDetail(gerakan: GerakanModel) {
        DetailActivity.buka(requireContext(), gerakan)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("otot", otot)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}