package com.example.sporta.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.sporta.BuildConfig
import com.example.sporta.Gerakan.GerakanModel
import com.example.sporta.Latihan.GerakanData
import com.example.sporta.Latihan.ProgramData
import com.example.sporta.Latihan.ProgramModel
import com.example.sporta.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class Katalog(
    val gerakan: List<GerakanModel>,
    val program: List<ProgramModel>,
    val status: Int
)

object KatalogRepository {
    private val lokal = Katalog(GerakanData.semua, ProgramData.semua, R.string.katalog_lokal)
    private val hasil = MutableLiveData(lokal)
    val katalog: LiveData<Katalog> = hasil
    private val mutex = Mutex()
    private val api by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.SUPABASE_URL.trimEnd('/') + "/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(KatalogApi::class.java)
    }

    // Dipanggil dari lifecycleScope di main thread. Retrofit suspend mengerjakan HTTP secara asinkron.
    suspend fun muat() = mutex.withLock {
        val key = BuildConfig.SUPABASE_KEY
        if (key.isEmpty() || BuildConfig.SUPABASE_URL.isEmpty()) {
            hasil.value = lokal
            return@withLock
        }
        hasil.value = try {
            val gerakan = api.gerakan(key)
            val program = api.program(key)
            gabungkan(gerakan, program, api.urutan(key))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            lokal.copy(status = R.string.katalog_gagal)
        }
    }

    private fun gabungkan(
        daftarGerakan: List<BarisGerakan>,
        daftarProgram: List<BarisProgram>,
        urutan: List<BarisUrutan>
    ): Katalog {
        val gerakan = daftarGerakan.associate { baris ->
            val gambar = when (baris.gambar) {
                "pushup" -> R.drawable.gerakan_pushup
                "diamond" -> R.drawable.gerakan_diamond
                "plank" -> R.drawable.gerakan_plank
                "pistol" -> R.drawable.gerakan_pistol
                else -> R.drawable.ic_gerakan
            }
            requireNotNull(baris.id) to GerakanModel(
                requireNotNull(baris.nama), requireNotNull(baris.otot), requireNotNull(baris.setRep),
                requireNotNull(baris.level), gambar, requireNotNull(baris.deskripsi)
            )
        }
        val perProgram = urutan.groupBy { requireNotNull(it.programId) }
        val program = daftarProgram.map { baris ->
            val langkah = perProgram[requireNotNull(baris.id)].orEmpty()
            require(langkah.size == baris.jumlahGerakan)
            // Respons sudah diurutkan oleh server. Gerakan yang sama boleh muncul beberapa kali.
            val isi = langkah.map { gerakan.getValue(requireNotNull(it.gerakanId)) }
            ProgramModel(
                requireNotNull(baris.nama), requireNotNull(baris.durasi), requireNotNull(baris.level),
                isi.size, requireNotNull(baris.deskripsi), gerakanBerurutan = isi
            )
        }
        return Katalog(gerakan.values.toList(), program, R.string.katalog_supabase)
    }
}
