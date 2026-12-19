package com.example.sporta.Progress

import android.view.LayoutInflater
import android.widget.ImageView
import androidx.core.view.isVisible
import com.example.sporta.data.Katalog
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sporta.R
import com.example.sporta.data.entity.RiwayatEntity
import com.example.sporta.databinding.ItemRiwayatBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object SelisihRiwayat : DiffUtil.ItemCallback<RiwayatEntity>() {
    // Catatan yang sama = id yang sama
    override fun areItemsTheSame(lama: RiwayatEntity, baru: RiwayatEntity): Boolean =
        lama.id == baru.id

    override fun areContentsTheSame(lama: RiwayatEntity, baru: RiwayatEntity): Boolean =
        lama == baru
}

class RiwayatAdapter(
    private val onHapusClick: (RiwayatEntity) -> Unit,
    private val onItemClick: (RiwayatEntity) -> Unit = {}
) : ListAdapter<RiwayatEntity, RiwayatAdapter.RiwayatViewHolder>(SelisihRiwayat) {

    var katalog: Katalog? = null
        set(value) {
            if (field == value) return
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    // Format tanggal, dibuat sekali saja
    private val formatTanggal = SimpleDateFormat("dd MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

    inner class RiwayatViewHolder(val binding: ItemRiwayatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemRiwayatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val riwayat = getItem(position)

        with(holder.binding) {
            tvNama.text = riwayat.namaGerakan
            val program = katalog?.program?.find { it.nama == riwayat.namaGerakan }
            val gerakan = katalog?.gerakan?.find { it.nama == riwayat.namaGerakan }
            foto.scaleType = if (program != null) ImageView.ScaleType.CENTER_CROP else ImageView.ScaleType.FIT_CENTER
            foto.setImageResource(program?.sampul ?: gerakan?.gambar ?: R.drawable.ic_gerakan)
            tvTarget.text = when {
                riwayat.idSesi != null -> root.context.getString(R.string.ringkas_terpandu,
                    riwayat.jumlahSet, riwayat.durasiMs / 60000, riwayat.durasiMs / 1000 % 60)
                riwayat.detikTahan > 0 -> root.context.getString(R.string.sesi_waktu_set,
                    riwayat.jumlahSet, riwayat.detikTahan / riwayat.jumlahSet)
                else -> root.context.getString(R.string.target_riwayat, riwayat.jumlahSet, riwayat.jumlahRep)
            }
            tvTanggal.text = formatTanggal.format(Date(riwayat.tanggal))

            // Catatan opsional: disembunyikan kalau kosong
            tvCatatan.text = riwayat.catatan
            tvCatatan.isVisible = riwayat.idSesi == null && riwayat.catatan.isNotBlank()

            btnHapus.contentDescription = root.context.getString(R.string.hapus_nama, riwayat.namaGerakan)
            btnHapus.setOnClickListener { onHapusClick(riwayat) }
            root.setOnClickListener { onItemClick(riwayat) }
        }
    }
}