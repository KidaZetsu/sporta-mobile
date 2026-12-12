package com.example.sporta.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

internal data class Kredensial(val email: String, val password: String, val data: Metadata? = null)
internal data class Metadata(val username: String?)
internal data class Pengguna(val id: String?, val email: String?, @SerializedName("user_metadata") val metadata: Metadata?)
internal data class TokenBaru(@SerializedName("refresh_token") val token: String)
internal data class ResponsSesi(
    @SerializedName("access_token") val akses: String?,
    @SerializedName("refresh_token") val refresh: String?,
    @SerializedName("expires_in") val masaBerlaku: Long?,
    val user: Pengguna?
)

internal interface AuthApi {
    @POST("auth/v1/signup")
    suspend fun daftar(@Body data: Kredensial): ResponsSesi

    @POST("auth/v1/token?grant_type=password")
    suspend fun masuk(@Body data: Kredensial): ResponsSesi

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun perbarui(@Body data: TokenBaru): ResponsSesi

    @POST("auth/v1/logout?scope=local")
    suspend fun keluar(@Header("Authorization") auth: String)
}
