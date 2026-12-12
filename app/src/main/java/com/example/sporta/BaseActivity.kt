package com.example.sporta

import com.example.sporta.data.muatKatalogAktif
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import android.content.Intent
import com.example.sporta.Latihan.DaftarGerakanFragment
import com.example.sporta.Home.HomeFragment
import com.example.sporta.Latihan.ProgramLatihanFragment
import com.example.sporta.Profil.ProfilFragment
import com.example.sporta.Progress.ProgressFragment
import com.example.sporta.databinding.ActivityBaseBinding

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { muatKatalogAktif() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0) // bottom = 0
            insets
        }

        if (savedInstanceState == null) replaceFragment(HomeFragment())
        binding.bottomNavView.setOnItemSelectedListener { item ->
            val layar = when (item.itemId) {
                R.id.home -> HomeFragment()
                R.id.gerakan -> DaftarGerakanFragment()
                R.id.program -> ProgramLatihanFragment()
                R.id.progress -> ProgressFragment()
                R.id.profil -> ProfilFragment()
                else -> return@setOnItemSelectedListener false
            }
            replaceFragment(layar)
            true
        }
        if (savedInstanceState == null) bukaTujuan(intent)
    }

    fun bukaGerakan(otot: String? = null) {
        supportFragmentManager.setFragmentResult("filterOtot", Bundle().apply { putString("otot", otot) })
        binding.bottomNavView.selectedItemId = R.id.gerakan
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        bukaTujuan(intent)
    }

    private fun bukaTujuan(intent: Intent) {
        if (intent.getBooleanExtra("bukaProgress", false)) binding.bottomNavView.selectedItemId = R.id.progress
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            // .addToBackStack(null) sengaja dinonaktifkan: saat Back langsung keluar aplikasi
            .commit()
    }
}