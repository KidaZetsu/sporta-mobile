package com.example.sporta.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Header

internal interface KatalogApi {
    @GET("rest/v1/gerakan?select=*&order=id")
    suspend fun gerakan(@Header("Authorization") auth: String?): List<BarisGerakan>

    @GET("rest/v1/program?select=*&order=id")
    suspend fun program(@Header("Authorization") auth: String?): List<BarisProgram>

    @GET("rest/v1/program_gerakan?select=*&order=urutan")
    suspend fun urutan(@Header("Authorization") auth: String?): List<BarisUrutan>
}

internal data class BarisGerakan(
    val id: Long?, val nama: String?, val otot: String?, val level: String?,
    @SerializedName("set_rep") val setRep: String?, val deskripsi: String?,
    @SerializedName("gambar_key") val gambar: String?
)

internal data class BarisProgram(
    val id: Long?, val nama: String?, val durasi: String?, val level: String?,
    @SerializedName("jumlah_gerakan") val jumlahGerakan: Int?, val deskripsi: String?
)

internal data class BarisUrutan(
    @SerializedName("program_id") val programId: Long?,
    @SerializedName("gerakan_id") val gerakanId: Long?, val urutan: Int?
)
