package com.example.sporta.data

import android.content.Context
import com.example.sporta.R
import com.example.sporta.Workout.TargetLatihan
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// Gunakan ID sesi, bukan nama tampilan. Penyimpanan target U1 tetap dipakai.
class Pengaturan(context: Context, private val pemilik: String) {
    private val target = context.getSharedPreferences("target_mingguan", Context.MODE_PRIVATE)
    private val profil = context.getSharedPreferences("pengaturan_sporta", Context.MODE_PRIVATE)

    val hari get() = target.getInt(pemilik, 4)
    var nama: String?
        get() = profil.getString("nama_$pemilik", null)
        set(value) { profil.edit().putString("nama_$pemilik", value).apply() }
    var istirahat: Int
        get() = profil.getInt("istirahat_$pemilik", TargetLatihan.ISTIRAHAT)
        set(value) { profil.edit().putInt("istirahat_$pemilik", value).apply() }
    var getaran: Boolean
        get() = profil.getBoolean("getaran_$pemilik", true)
        set(value) { profil.edit().putBoolean("getaran_$pemilik", value).apply() }

    fun pilihTarget(context: Context, perbarui: () -> Unit) {
        val opsi = Array(7) { context.getString(R.string.jumlah_hari, it + 1) }
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.target_dialog)
            .setSingleChoiceItems(opsi, hari - 1) { dialog, posisi ->
                target.edit().putInt(pemilik, posisi + 1).apply()
                perbarui()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }
}
