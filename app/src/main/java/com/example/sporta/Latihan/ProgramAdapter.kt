package com.example.sporta.Latihan

import androidx.core.view.isVisible
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.sporta.ui.tampilkanLevel
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sporta.R
import com.example.sporta.databinding.ItemProgramBinding

private object SelisihProgram : DiffUtil.ItemCallback<ProgramModel>() {
    override fun areItemsTheSame(lama: ProgramModel, baru: ProgramModel): Boolean =
        lama.id == baru.id

    // diikuti berubah -> isi berbeda -> kartu ini digambar ulang
    override fun areContentsTheSame(lama: ProgramModel, baru: ProgramModel): Boolean =
        lama == baru
}

class ProgramAdapter(
    private val buka: (ProgramModel, View) -> Unit
) : ListAdapter<ProgramModel, ProgramAdapter.ProgramViewHolder>(SelisihProgram) {

    inner class ProgramViewHolder(val binding: ItemProgramBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgramViewHolder {
        val binding = ItemProgramBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProgramViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProgramViewHolder, position: Int) {
        val program = getItem(position)
        val context = holder.itemView.context

        with(holder.binding) {
            tvNama.text = program.nama
            tvInfo.text = context.getString(R.string.program_info, program.durasi, program.jumlahGerakan)
            tvLevel.tampilkanLevel(program.level)
            diikuti.isVisible = program.diikuti
            foto.setImageResource(program.sampul)
            foto.transitionName = "program-" + program.id
            root.setOnClickListener { buka(program, foto) }
        }
    }
}
