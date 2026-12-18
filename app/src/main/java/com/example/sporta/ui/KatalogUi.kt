package com.example.sporta.ui

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.sporta.R

val ikonOtot = mapOf(
    "Dada" to R.drawable.otot_dada,
    "Perut" to R.drawable.otot_perut,
    "Kaki" to R.drawable.otot_kaki,
    "Lengan" to R.drawable.otot_lengan,
    "Bahu" to R.drawable.otot_bahu,
    "Bokong" to R.drawable.otot_bokong
)

fun TextView.tampilkanLevel(level: String) {
    val (warna, latar) = when (level) {
        "Pemula" -> R.color.level_pemula_teks to R.color.latar_pemula
        "Menengah" -> R.color.level_menengah_teks to R.color.sporta_orange_soft
        else -> R.color.sporta_deep_red to R.color.latar_mahir
    }
    text = level
    setTextColor(ContextCompat.getColor(context, warna))
    backgroundTintList = ContextCompat.getColorStateList(context, latar)
}
