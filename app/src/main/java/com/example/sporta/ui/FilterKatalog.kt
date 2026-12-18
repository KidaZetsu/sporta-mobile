package com.example.sporta.ui

import android.view.LayoutInflater
import android.view.View
import android.widget.HorizontalScrollView
import com.example.sporta.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

fun ChipGroup.pasangFilter(opsi: List<String>, aktif: String, pilih: (String) -> Unit) {
    removeAllViews()
    opsi.forEach { nama ->
        val chip = LayoutInflater.from(context).inflate(R.layout.item_filter, this, false) as Chip
        chip.id = View.generateViewId()
        chip.text = nama
        addView(chip)
        chip.isChecked = nama == aktif
        if (chip.isChecked) chip.post {
            val area = parent as? HorizontalScrollView ?: return@post
            area.scrollTo(chip.left - (area.width - chip.width) / 2, 0)
        }
        chip.setOnClickListener { pilih(nama) }
    }
}
