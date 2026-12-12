package com.example.sporta.Latihan

import com.example.sporta.data.KatalogRepository
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sporta.R
import com.example.sporta.databinding.FragmentProgramLatihanBinding
import com.google.android.material.snackbar.Snackbar

class ProgramLatihanFragment : Fragment(R.layout.fragment_program_latihan) {

    private var _binding: FragmentProgramLatihanBinding? = null
    private val binding get() = _binding!!

    private lateinit var programAdapter: ProgramAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProgramLatihanBinding.bind(view)

        programAdapter = ProgramAdapter { program -> com.example.sporta.Program.DetailProgramActivity.buka(requireContext(), program.id) }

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
        val ids = com.example.sporta.data.ProgramDiikuti.ids(requireContext())
        val daftar = katalog.program.map { it.copy(diikuti = it.id.toString() in ids) }
        programAdapter.submitList(daftar)
        binding.tvRingkasan.text = getString(R.string.program_ringkas, getString(katalog.status), daftar.count { it.diikuti })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}