package com.example.sporta.Program

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sporta.DetailActivity
import com.example.sporta.Gerakan.GerakanModel
import com.example.sporta.R
import com.example.sporta.data.KatalogRepository
import com.example.sporta.data.ProgramDiikuti
import com.example.sporta.data.muatKatalogAktif
import com.example.sporta.databinding.ActivityDetailProgramBinding
import com.example.sporta.databinding.ItemLangkahBinding
import kotlinx.coroutines.launch

class DetailProgramActivity : AppCompatActivity() {
    companion object {
        fun buka(context: Context, id: Long) {
            context.startActivity(Intent(context, DetailProgramActivity::class.java).putExtra("programId", id))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityDetailProgramBinding.inflate(layoutInflater)
        setContentView(b.root)
        val pad = b.root.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(b.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(pad + bars.left, pad + bars.top, pad + bars.right, pad + bars.bottom)
            insets
        }
        val id = intent.getLongExtra("programId", -1)
        b.kembali.setOnClickListener { finish() }
        b.langkah.layoutManager = LinearLayoutManager(this)
        fun tombol() = b.ikuti.setText(if (id.toString() in ProgramDiikuti.ids(this))
            R.string.berhenti_program else R.string.ikuti_program)
        b.ikuti.setOnClickListener { ProgramDiikuti.ubah(this, id); tombol() }
        KatalogRepository.katalog.observe(this) { katalog ->
            val program = katalog.program.find { it.id == id }
            b.ikuti.isEnabled = program != null
            b.judul.text = program?.nama ?: getString(R.string.program_tidak_tersedia)
            b.info.text = program?.let { getString(R.string.katalog_info_program, it.durasi, it.level, it.jumlahGerakan) }
            b.deskripsi.text = program?.deskripsi
            b.langkah.adapter = LangkahAdapter(program?.gerakanBerurutan.orEmpty())
            tombol()
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { muatKatalogAktif() }
    }
}

private class LangkahAdapter(private val daftar: List<GerakanModel>) : RecyclerView.Adapter<LangkahAdapter.Holder>() {
    class Holder(val b: ItemLangkahBinding) : RecyclerView.ViewHolder(b.root)
    override fun getItemCount() = daftar.size
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) =
        Holder(ItemLangkahBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.b) {
        val gerakan = daftar[position]
        nama.text = root.context.getString(R.string.nomor_gerakan, position + 1, gerakan.nama)
        target.text = gerakan.setRep
        root.setOnClickListener { DetailActivity.buka(it.context, gerakan) }
    }
}
