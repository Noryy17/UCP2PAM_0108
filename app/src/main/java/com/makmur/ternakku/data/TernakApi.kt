package com.makmur.ternakku.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Header

data class LoginBody(
    val email: String,
    val password: String
)

data class LoginResult(
    val token: String
)

interface TernakApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginBody): LoginResult
    @GET("hewan")
    suspend fun daftarHewan(
        @Header("Authorization") authorization: String
    ): DaftarHewanResponse
}

class TernakRepository {
    private val api = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3000/api/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TernakApi::class.java)

    suspend fun login(email: String, sandi: String): String {
        return api.login(LoginBody(email, sandi)).token
    }
    suspend fun ambilDaftarHewan(token: String): List<Hewan> {
        return api.daftarHewan("Bearer $token").data
    }
}