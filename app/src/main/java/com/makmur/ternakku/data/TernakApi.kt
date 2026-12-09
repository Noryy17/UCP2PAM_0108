package com.makmur.ternakku.data

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class LoginBody(
    val email: String,
    val password: String
)

data class LoginResult(val token: String)

data class RegisterBody(
    val username: String,
    val email: String,
    val password: String
)

data class AkunTerdaftar(val email: String)

data class RegisterResult(val data: AkunTerdaftar)

interface TernakApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterBody): RegisterResult

    @POST("auth/login")
    suspend fun login(@Body body: LoginBody): LoginResult

    @GET("hewan")
    suspend fun daftarHewan(
        @Header("Authorization") authorization: String
    ): DaftarHewanResponse

    @GET("hewan/{id}")
    suspend fun detailHewan(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int
    ): DetailHewanResponse

    @POST("hewan")
    suspend fun tambahHewan(
        @Header("Authorization") authorization: String,
        @Body hewan: HewanBaru
    ): DetailHewanResponse

    @PUT("hewan/{id}")
    suspend fun ubahHewan(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int,
        @Body hewan: HewanBaru
    ): DetailHewanResponse

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(
        @Header("Authorization") authorization: String,
        @Path("id") id: Int
    )
}

class TernakRepository {
    private val api = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3000/api/v1/")
        .addConverterFactory(
            GsonConverterFactory.create(GsonBuilder().serializeNulls().create())
        )
        .build()
        .create(TernakApi::class.java)

    suspend fun daftar(username: String, email: String, sandi: String): String =
        api.register(RegisterBody(username, email, sandi)).data.email

    suspend fun login(email: String, sandi: String): String =
        api.login(LoginBody(email, sandi)).token

    suspend fun ambilDaftarHewan(token: String): List<Hewan> =
        api.daftarHewan("Bearer $token").data

    suspend fun ambilDetailHewan(token: String, id: Int): Hewan =
        api.detailHewan("Bearer $token", id).data

    suspend fun tambahHewan(token: String, hewan: HewanBaru): Hewan =
        api.tambahHewan("Bearer $token", hewan).data

    suspend fun ubahHewan(token: String, id: Int, hewan: HewanBaru): Hewan =
        api.ubahHewan("Bearer $token", id, hewan).data

    suspend fun hapusHewan(token: String, id: Int) =
        api.hapusHewan("Bearer $token", id)
}