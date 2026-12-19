package com.example.sporta.data

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sporta.BuildConfig
import com.example.sporta.LoginActivity
import com.example.sporta.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

object Sesi {
    const val TAMU = "guest"
    private val kunciRefresh = Mutex()
    private val tugasKeluar = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val tersedia get() = BuildConfig.SUPABASE_KEY.isNotEmpty() && BuildConfig.SUPABASE_URL.isNotEmpty()
    internal val retrofit by lazy {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("apikey", BuildConfig.SUPABASE_KEY).build())
        }.build()
        Retrofit.Builder().baseUrl(BuildConfig.SUPABASE_URL.trimEnd('/') + "/")
            .client(client).addConverterFactory(GsonConverterFactory.create()).build()
    }
    private val api by lazy { retrofit.create(AuthApi::class.java) }
    private fun prefs(c: Context) = c.getSharedPreferences("sesi_sporta", Context.MODE_PRIVATE)
    fun pemilik(c: Context): String? = prefs(c).getString("id", null)
    fun nama(c: Context): String {
        val panggilan = pemilik(c)?.let { Pengaturan(c, it).nama }
        return panggilan ?: prefs(c).getString("nama", null) ?: c.getString(R.string.auth_tamu)
    }

    fun tamu(c: Context) {
        prefs(c).edit().clear().putString("id", TAMU).apply()
    }

    suspend fun autentikasi(c: Context, email: String, password: String, nama: String?) {
        val data = Kredensial(email, password, nama?.let { Metadata(it) })
        val sesi = if (nama == null) api.masuk(data) else api.daftar(data)
        simpan(c, sesi)
    }

    private fun simpan(c: Context, sesi: ResponsSesi) {
        val user = requireNotNull(sesi.user)
        val id = UUID.fromString(requireNotNull(user.id)).toString()
        require(!sesi.akses.isNullOrBlank() && !sesi.refresh.isNullOrBlank())
        prefs(c).edit().clear().putString("id", id)
            .putString("nama", user.metadata?.username?.takeIf { it.isNotBlank() } ?: user.email)
            .putString("akses", sesi.akses).putString("refresh", sesi.refresh)
            .putLong("kedaluwarsa", System.currentTimeMillis() + (sesi.masaBerlaku ?: 3600) * 1000L)
            .apply()
    }

    // Satu refresh sekaligus karena Supabase merotasi refresh token.
    internal suspend fun authorization(c: Context): String? = kunciRefresh.withLock {
        val id = pemilik(c) ?: throw SesiBerakhir()
        if (id == TAMU) return@withLock null
        val p = prefs(c)
        val refresh = requireNotNull(p.getString("refresh", null))
        if (p.getLong("kedaluwarsa", 0) < System.currentTimeMillis() + 60000) {
            try {
                val baru = api.perbarui(TokenBaru(refresh))
                if (p.getString("refresh", null) != refresh) throw CancellationException()
                require(baru.user?.id == id)
                simpan(c, baru)
            } catch (e: HttpException) {
                if (e.code() in listOf(400, 401, 403) && p.getString("refresh", null) == refresh) {
                    p.edit().clear().apply()
                    throw SesiBerakhir()
                }
                throw e
            }
        }
        "Bearer " + requireNotNull(p.getString("akses", null))
    }

    fun keluar(c: Context) {
        val akses = prefs(c).getString("akses", null)
        prefs(c).edit().clear().apply()
        if (akses != null && tersedia) tugasKeluar.launch {
            // Logout lokal tetap selesai ketika server tidak dapat dijangkau.
            try { api.keluar("Bearer $akses") } catch (e: java.io.IOException) {
                return@launch
            } catch (e: HttpException) { return@launch }
        }
    }
}

internal class SesiBerakhir : Exception()

internal suspend fun AppCompatActivity.muatKatalogAktif() {
    try {
        if (Sesi.pemilik(this) == null) throw SesiBerakhir()
        KatalogRepository.muat(this)
    } catch (e: SesiBerakhir) {
        Toast.makeText(this, R.string.auth_sesi_berakhir, Toast.LENGTH_LONG).show()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
