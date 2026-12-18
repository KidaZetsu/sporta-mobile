package com.example.sporta.Program

import android.animation.ValueAnimator
import android.app.Activity
import android.app.ActivityOptions
import android.view.View
import androidx.core.view.isVisible
import com.example.sporta.ui.tampilkanLevel
import android.content.Context
import android.content.Intent
import com.example.sporta.ui.pasangInset
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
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
import com.example.sporta.Workout.Langkah
import com.example.sporta.Workout.LatihanActivity
import com.example.sporta.Workout.TargetLatihan
import com.google.android.material.snackbar.Snackbar

class DetailProgramActivity : AppCompatActivity() {
    companion object {
        fun buka(context: Context, id: Long, foto: View? = null) {
            val opsi = if (context is Activity && foto != null && ValueAnimator.areAnimatorsEnabled()) {
                ActivityOptions.makeSceneTransitionAnimation(context, foto, "program-$id").toBundle()
            } else null
            val intent = Intent(context, DetailProgramActivity::class.java).putExtra("programId", id)
            context.startActivity(intent, opsi)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityDetailProgramBinding.inflate(layoutInflater)
        setContentView(b.root)
        pasangInset(b.root)
        val id = intent.getLongExtra("programId", -1)
        b.foto.transitionName = "program-$id"
        b.kembali.setOnClickListener { finishAfterTransition() }
        b.langkah.layoutManager = LinearLayoutManager(this)
        fun tombol() = b.ikuti.setText(if (id.toString() in ProgramDiikuti.ids(this))
            R.string.berhenti_program else R.string.ikuti_program)
        b.ikuti.setOnClickListener { ProgramDiikuti.ubah(this, id); tombol() }
        KatalogRepository.katalog.observe(this) { katalog ->
            val program = katalog.program.find { it.id == id }
            b.ikuti.isEnabled = program != null
            b.mulai.isEnabled = program != null
            b.mulai.setOnClickListener {
                if (program == null) return@setOnClickListener
                val langkah = program.gerakanBerurutan.mapNotNull { gerakan ->
                    TargetLatihan.baca(gerakan.setRep)?.let { target ->
                        Langkah(gerakan.nama, gerakan.gambar, gerakan.deskripsi, target)
                    }
                }
                if (langkah.isEmpty() || langkah.size != program.jumlahGerakan) {
                    Snackbar.make(b.root, R.string.sesi_tidak_valid, Snackbar.LENGTH_LONG).show()
                } else {
                    LatihanActivity.buka(this, program.nama, langkah)
                }
            }
            b.level.isVisible = program != null
            b.foto.isVisible = program != null
            if (program != null) {
                b.level.tampilkanLevel(program.level)
                b.foto.setImageResource(program.sampul)
            }
            b.judul.text = program?.nama ?: getString(R.string.program_tidak_tersedia)
            b.info.text = program?.let { getString(R.string.program_info, it.durasi, it.jumlahGerakan) }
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
        foto.setImageResource(gerakan.gambar)
        target.text = gerakan.setRep
        root.setOnClickListener { DetailActivity.buka(it.context, gerakan) }
    }
}
