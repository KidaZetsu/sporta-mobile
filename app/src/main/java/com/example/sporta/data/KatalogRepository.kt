package com.example.sporta.data

import android.content.Context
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
    private val api by lazy { Sesi.retrofit.create(KatalogApi::class.java) }

    // Dipanggil dari lifecycleScope di main thread. Retrofit suspend mengerjakan HTTP secara asinkron.
    suspend fun muat(context: Context) = mutex.withLock {
        val key = BuildConfig.SUPABASE_KEY
        if (key.isEmpty() || BuildConfig.SUPABASE_URL.isEmpty()) {
            hasil.value = lokal
            return@withLock
        }
        hasil.value = try {
            val auth = Sesi.authorization(context)
            val gerakan = api.gerakan(auth)
            val program = api.program(auth)
            gabungkan(gerakan, program, api.urutan(auth))
        } catch (e: SesiBerakhir) {
            throw e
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
            // Beberapa gerakan di server masih berbagi gambar_key yang sama.
            val gambar = GerakanData.semua.find { it.nama == baris.nama }?.gambar ?: when (baris.gambar) {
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
                isi.size, requireNotNull(baris.deskripsi), id = requireNotNull(baris.id), gerakanBerurutan = isi
            )
        }
        return Katalog(gerakan.values.toList(), program, R.string.katalog_supabase)
    }
}
