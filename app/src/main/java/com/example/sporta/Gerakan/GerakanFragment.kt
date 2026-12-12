package com.example.sporta.Gerakan

import android.content.Intent
import android.os.Bundle
import com.example.sporta.data.KatalogRepository
import com.google.android.material.chip.Chip
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.sporta.DetailActivity
import com.example.sporta.R
import com.example.sporta.databinding.FragmentGerakanBinding

class GerakanFragment : Fragment() {

    private var _binding: FragmentGerakanBinding? = null
    private val binding get() = _binding!!

    // Daftar yang sedang ditampilkan (berubah sesuai chip)
    private val daftarTampil = mutableListOf<GerakanModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGerakanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Gerakan"

        val adapter = GerakanAdapter(requireContext(), daftarTampil)
        binding.listViewGerakan.adapter = adapter
        fun tampilkan(gerakan: List<GerakanModel>) {
            val chip = binding.chipGroupFilter.findViewById<Chip>(binding.chipGroupFilter.checkedChipId)
            val level = chip?.text?.toString()
            daftarTampil.clear()
            daftarTampil.addAll(gerakan.filter { level == null || level == "Semua" || it.level == level })
            adapter.notifyDataSetChanged()
        }

        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            binding.toolbar.setSubtitle(katalog.status)
            tampilkan(katalog.gerakan)
        }
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            KatalogRepository.katalog.value?.let { tampilkan(it.gerakan) }
        }

        // Klik item -> pindah ke DetailActivity membawa data
        binding.listViewGerakan.setOnItemClickListener { _, _, position, _ ->
            val gerakan = daftarTampil[position]
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("nama", gerakan.nama)
            intent.putExtra("otot", gerakan.otot)
            intent.putExtra("setRep", gerakan.setRep)
            intent.putExtra("level", gerakan.level)
            intent.putExtra("gambar", gerakan.gambar)
            intent.putExtra("deskripsi", gerakan.deskripsi)
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}