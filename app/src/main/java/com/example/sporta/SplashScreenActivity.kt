package com.example.sporta

import com.example.sporta.data.Sesi
import android.content.Intent
import com.example.sporta.ui.pasangInset
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sporta.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pasangInset(binding.root, bilahGelap = true)

        lifecycleScope.launch {
            delay(600)
            val isLogin = Sesi.pemilik(this@SplashScreenActivity) != null
            val target = if (isLogin) {
                BaseActivity::class.java
            } else {
                LoginActivity::class.java
            }

            startActivity(Intent(this@SplashScreenActivity, target))
            finish()
        }
    }
}