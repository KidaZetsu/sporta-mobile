package com.example.sporta.Program

import com.example.sporta.data.KatalogRepository
import com.example.sporta.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.sporta.databinding.FragmentProgramBinding

class ProgramFragment : Fragment() {

    private var _binding: FragmentProgramBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgramBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Program"

        KatalogRepository.katalog.observe(viewLifecycleOwner) { katalog ->
            binding.toolbar.setSubtitle(katalog.status)
            val baris = katalog.program.map { program ->
                mapOf("title" to program.nama, "desc" to getString(
                    R.string.katalog_info_program, program.durasi, program.level, program.jumlahGerakan
                ))
            }
            binding.listViewProgram.adapter = SimpleAdapter(
                requireContext(), baris, android.R.layout.simple_list_item_2,
                arrayOf("title", "desc"), intArrayOf(android.R.id.text1, android.R.id.text2)
            )
            binding.listViewProgram.setOnItemClickListener { _, _, position, _ ->
                Toast.makeText(requireContext(), katalog.program[position].deskripsi, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}