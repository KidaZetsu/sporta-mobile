package com.example.sporta

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sporta.data.Sesi
import com.example.sporta.databinding.ActivityLoginBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel(app: Application) : AndroidViewModel(app) {
    val sibuk = MutableLiveData(false)
    val pesan = MutableLiveData<Int?>()
    val selesai = MutableLiveData(false)
    var daftar = false

    fun kirim(email: String, sandi: String, nama: String?) {
        if (sibuk.value == true) return
        sibuk.value = true
        pesan.value = null
        viewModelScope.launch {
            try {
                Sesi.autentikasi(getApplication(), email, sandi, nama)
                selesai.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                pesan.value = when (e.code()) {
                    429 -> R.string.auth_limit
                    in 400..499 -> if (daftar) R.string.auth_daftar_gagal else R.string.auth_ditolak
                    else -> R.string.auth_gagal
                }
            } catch (e: IOException) {
                pesan.value = R.string.auth_jaringan
            } catch (e: Exception) {
                pesan.value = R.string.auth_gagal
            } finally {
                sibuk.value = false
            }
        }
    }
}

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val model by lazy { ViewModelProvider(this)[LoginViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.btnMode.setOnClickListener {
            model.daftar = !model.daftar
            model.pesan.value = null
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            binding.tilUsername.error = null
            render()
        }
        binding.btnLogin.setOnClickListener { kirim() }
        binding.btnGuest.setOnClickListener {
            Sesi.tamu(this)
            bukaBeranda()
        }
        model.sibuk.observe(this) { render() }
        model.pesan.observe(this) { render() }
        model.selesai.observe(this) { if (it) bukaBeranda() }
    }

    private fun render() = with(binding) {
        val sibuk = model.sibuk.value == true
        val pesanId = if (!Sesi.tersedia) R.string.auth_offline else model.pesan.value
        pesan.isVisible = pesanId != null
        if (pesanId != null) pesan.setText(pesanId)
        tvTitle.setText(if (model.daftar) R.string.m4_daftar_judul else R.string.auth_judul)
        tvSubtitle.setText(if (model.daftar) R.string.m4_daftar_info else R.string.auth_info)
        tilUsername.isVisible = model.daftar
        btnLogin.setText(when {
            sibuk -> R.string.auth_sibuk
            model.daftar -> R.string.auth_daftar
            else -> R.string.auth_masuk
        })
        btnMode.setText(if (model.daftar) R.string.auth_sudah else R.string.auth_buat)
        btnLogin.isEnabled = !sibuk && Sesi.tersedia
        btnMode.isEnabled = btnLogin.isEnabled
        btnGuest.isEnabled = !sibuk
        listOf(edtEmail, edtPassword, edtUsername).forEach { it.isEnabled = !sibuk }
    }

    private fun kirim() = with(binding) {
        val email = edtEmail.text.toString().trim()
        val sandi = edtPassword.text.toString()
        val nama = edtUsername.text.toString().trim()
        tilUsername.error = if (model.daftar && nama.isBlank()) getString(R.string.auth_invalid_nama) else null
        tilEmail.error = if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) getString(R.string.auth_invalid_email) else null
        tilPassword.error = when {
            sandi.isEmpty() -> getString(R.string.auth_invalid_sandi)
            model.daftar && sandi.length < 6 -> getString(R.string.auth_lemah)
            else -> null
        }
        if (tilUsername.error == null && tilEmail.error == null && tilPassword.error == null) {
            model.kirim(email, sandi, nama.takeIf { model.daftar })
        }
    }

    private fun bukaBeranda() {
        startActivity(Intent(this, BaseActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
