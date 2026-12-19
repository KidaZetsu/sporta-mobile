package com.example.sporta.Latihan

import com.example.sporta.data.KatalogRepository
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sporta.R
import com.example.sporta.databinding.FragmentProgramLatihanBinding
import androidx.core.view.isVisible
import com.example.sporta.Program.DetailProgramActivity
import com.example.sporta.data.ProgramDiikuti
import com.example.sporta.ui.pasangFilter

class ProgramLatihanFragment : Fragment(R.layout.fragment_program_latihan) {

    private var _binding: FragmentProgramLatihanBinding? = null
    private val binding get() = _binding!!

    private lateinit var programAdapter: ProgramAdapter
    private var pilihan = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProgramLatihanBinding.bind(view)

        programAdapter = ProgramAdapter { program, foto ->
            DetailProgramActivity.buka(requireActivity(), program.id, foto)
        }
        val opsi = listOf(R.string.m4_semua, R.string.program_saya, R.string.m4_pemula,
            R.string.m4_menengah, R.string.m4_mahir).map { getString(it) }
        pilihan = savedInstanceState?.getString("pilihan") ?: opsi.first()
        fun pasangPilihan() {
            binding.filter.pasangFilter(opsi, pilihan) {
                pilihan = it
                tampilkanDaftar()
            }
        }
        pasangPilihan()
        parentFragmentManager.setFragmentResultListener("programDiikuti", viewLifecycleOwner) { _, _ ->
            pilihan = getString(R.string.program_saya)
            pasangPilihan()
            tampilkanDaftar()
        }

        // Berbeda dari tab Gerakan: LinearLayoutManager = daftar vertikal 1 kolom
        binding.rvProgram.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = programAdapter
        }

        KatalogRepository.katalog.observe(viewLifecycleOwner) { tampilkanDaftar() }
    }

    override fun onResume() {
        super.onResume()
        tampilkanDaftar()
    }

    private fun tampilkanDaftar() {
        val katalog = KatalogRepository.katalog.value ?: return
        val ids = ProgramDiikuti.ids(requireContext())
        val daftar = katalog.program.map { it.copy(diikuti = it.id.toString() in ids) }
        val hasil = when (pilihan) {
            getString(R.string.m4_semua) -> daftar
            getString(R.string.program_saya) -> daftar.filter { it.diikuti }
            else -> daftar.filter { it.level == pilihan }
        }
        binding.kosong.isVisible = hasil.isEmpty()
        programAdapter.submitList(hasil)
        binding.tvRingkasan.text = getString(R.string.program_ringkas, getString(katalog.status), daftar.count { it.diikuti })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("pilihan", pilihan)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}