package com.example.sporta.data

import android.content.Context
import android.widget.ImageButton
import com.example.sporta.R

object Favorit {
    private fun prefs(context: Context) = context.getSharedPreferences("gerakan_favorit", Context.MODE_PRIVATE)

    fun daftar(context: Context): Set<String> {
        val pemilik = Sesi.pemilik(context) ?: return emptySet()
        return prefs(context).getStringSet(pemilik, emptySet()).orEmpty()
    }

    fun pasang(tombol: ImageButton, nama: String, saatBerubah: () -> Unit = {}) {
        val context = tombol.context
        fun perbarui() {
            val aktif = nama in daftar(context)
            tombol.setImageResource(if (aktif) R.drawable.ic_disimpan else R.drawable.ic_simpan)
            tombol.contentDescription = context.getString(
                if (aktif) R.string.hapus_favorit else R.string.simpan_favorit, nama
            )
        }
        perbarui()
        tombol.setOnClickListener {
            val pemilik = Sesi.pemilik(context) ?: return@setOnClickListener
            val pilihan = daftar(context).toMutableSet()
            if (!pilihan.add(nama)) pilihan.remove(nama)
            prefs(context).edit().putStringSet(pemilik, pilihan).apply()
            perbarui()
            saatBerubah()
        }
    }
}
