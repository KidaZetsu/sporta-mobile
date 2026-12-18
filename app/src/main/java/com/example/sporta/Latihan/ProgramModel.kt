package com.example.sporta.Latihan

import com.example.sporta.Gerakan.GerakanModel
import com.example.sporta.R

data class ProgramModel(
    val nama: String,
    val durasi: String,
    val level: String,
    val jumlahGerakan: Int,
    val deskripsi: String,
    val diikuti: Boolean = false,
    val id: Long = 0,
    val gerakanBerurutan: List<GerakanModel> = emptyList()
) {
    val sampul: Int
        get() = when (id) {
            1L -> R.drawable.login_atlet
            2L -> R.drawable.program_pagi
            3L -> R.drawable.banner_program
            4L -> R.drawable.program_perut
            5L -> R.drawable.program_kaki
            else -> R.drawable.program_tubuh
        }
}

// Sumber data program latihan
object ProgramData {

    private val berdasarkanNama = GerakanData.semua.associateBy { it.nama }
    private fun urutan(vararg nama: String) = nama.map(berdasarkanNama::getValue)

    val semua = listOf(
        ProgramModel(
            "Spartan Pemula", "7 hari · 15 menit per hari", "Pemula", 6,
            "Pengenalan gerakan dasar: push up lutut, squat, plank, dan lunge. Cocok untuk memulai kebiasaan latihan.",
            id = 1, gerakanBerurutan = urutan("Push Up Lutut", "Squat", "Plank", "Lunge", "Push Up Klasik", "Side Plank")
        ),
        ProgramModel(
            "Peregangan Pagi", "7 hari · 10 menit per hari", "Pemula", 5,
            "Rutinitas ringan setiap pagi untuk melemaskan badan dan mengurangi kaku sebelum beraktivitas.",
            id = 2, gerakanBerurutan = urutan("Squat", "Lunge", "Plank", "Push Up Lutut", "Side Plank")
        ),
        ProgramModel(
            "Dada dan Lengan Kuat", "14 hari · 20 menit per hari", "Menengah", 5,
            "Variasi push up dari klasik sampai diamond untuk membentuk dada, bahu, dan trisep.",
            id = 3, gerakanBerurutan = urutan("Push Up Lutut", "Push Up Klasik", "Diamond Push Up", "Pike Push Up", "Archer Push Up")
        ),
        ProgramModel(
            "Perut Baja", "10 hari · 15 menit per hari", "Menengah", 4,
            "Kombinasi plank dan variasinya untuk menguatkan otot inti dan perut.",
            id = 4, gerakanBerurutan = urutan("Plank", "Side Plank", "Plank Angkat Kaki", "Plank")
        ),
        ProgramModel(
            "Kaki Spartan", "14 hari · 25 menit per hari", "Menengah", 5,
            "Squat, lunge, dan jump squat bergantian untuk kaki yang kuat dan seimbang.",
            id = 5, gerakanBerurutan = urutan("Squat", "Lunge", "Jump Squat", "Pistol Squat", "Squat")
        ),
        ProgramModel(
            "Full Body Mahir", "30 hari · 40 menit per hari", "Mahir", 10,
            "Program lengkap seluruh tubuh untuk yang sudah terbiasa, termasuk pistol squat dan archer push up.",
            id = 6, gerakanBerurutan = urutan("Push Up Klasik", "Diamond Push Up", "Archer Push Up", "Pike Push Up", "Plank", "Plank Angkat Kaki", "Pistol Squat", "Jump Squat", "Lunge", "Side Plank")
        )
    )
}