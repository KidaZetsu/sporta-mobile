package com.example.sporta.ui

import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun ComponentActivity.pasangInset(root: View, bilahGelap: Boolean = false, saatIme: (Boolean) -> Unit = {}) {
    val gaya = if (bilahGelap) SystemBarStyle.dark(Color.TRANSPARENT)
        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
    val kiri = root.paddingLeft
    val atas = root.paddingTop
    val kanan = root.paddingRight
    val bawah = root.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
        val batas = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
        view.setPadding(kiri + batas.left, atas + batas.top, kanan + batas.right, bawah + batas.bottom)
        saatIme(insets.isVisible(WindowInsetsCompat.Type.ime()))
        WindowInsetsCompat.CONSUMED
    }
    ViewCompat.requestApplyInsets(root)
}
