package com.example.sporta.Home.tutorial

import com.example.sporta.ui.pasangInset
import androidx.viewpager2.widget.ViewPager2
import com.example.sporta.R
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sporta.databinding.ActivityTutorialHomeBinding

class TutorialHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTutorialHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        pasangInset(binding.root)

        // Setup ViewPager dengan adapter
        val fragmentsList = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )
        val adapter = TutorialFragmentAdapter(this, fragmentsList)
        binding.tutorialViewPager.adapter = adapter

        val pager = binding.tutorialViewPager
        fun tampilkan(posisi: Int) {
            binding.sebelumnya.isEnabled = posisi > 0
            binding.halaman.text = getString(R.string.halaman_panduan, posisi + 1, adapter.itemCount)
            binding.lanjut.setText(if (posisi + 1 == adapter.itemCount) R.string.selesai else R.string.berikutnya)
        }
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = tampilkan(position)
        })
        binding.sebelumnya.setOnClickListener { pager.currentItem -= 1 }
        binding.lanjut.setOnClickListener {
            if (pager.currentItem + 1 == adapter.itemCount) finish() else pager.currentItem += 1
        }
        tampilkan(pager.currentItem)
    }
}
