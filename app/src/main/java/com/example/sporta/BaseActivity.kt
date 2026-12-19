package com.example.sporta

import com.example.sporta.data.muatKatalogAktif
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.sporta.ui.pasangInset
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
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

        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pasangInset(binding.root) { terlihat ->
            binding.bottomNavView.visibility = if (terlihat) android.view.View.GONE else android.view.View.VISIBLE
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
        binding.bottomNavView.setOnItemReselectedListener { }
        if (savedInstanceState == null) bukaTujuan(intent)
    }

    fun bukaProfil() {
        binding.bottomNavView.selectedItemId = R.id.profil
    }

    fun bukaProgramDiikuti() {
        supportFragmentManager.setFragmentResult("programDiikuti", Bundle())
        binding.bottomNavView.selectedItemId = R.id.program
    }

    fun bukaGerakan(otot: String? = null, favorit: Boolean = false) {
        supportFragmentManager.setFragmentResult("filterOtot", Bundle().apply {
            putString("otot", otot)
            putBoolean("favorit", favorit)
        })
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
        val transaksi = supportFragmentManager.beginTransaction().setReorderingAllowed(true)
        if (binding.fragmentContainer.childCount > 0 && android.animation.ValueAnimator.areAnimatorsEnabled()) {
            transaksi.setCustomAnimations(R.animator.tab_masuk, R.animator.tab_keluar)
        }
        transaksi.replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}