package com.example.sporta.data

import android.content.Context

object ProgramDiikuti {
    private fun prefs(c: Context) = c.getSharedPreferences("program_diikuti", Context.MODE_PRIVATE)

    fun ids(c: Context): Set<String> {
        val pemilik = Sesi.pemilik(c) ?: return emptySet()
        return prefs(c).getStringSet(pemilik, emptySet()).orEmpty().toSet()
    }

    fun ubah(c: Context, id: Long) {
        val pemilik = Sesi.pemilik(c) ?: return
        val daftar = ids(c).toMutableSet()
        if (!daftar.add(id.toString())) daftar.remove(id.toString())
        prefs(c).edit().putStringSet(pemilik, daftar).apply()
    }
}
