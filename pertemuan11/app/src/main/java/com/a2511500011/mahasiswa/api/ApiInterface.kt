package com.a2511500011.mahasiswa.api

import com.a2511500011.mahasiswa.model.ApiResponse
import com.a2511500011.mahasiswa.model.Mahasiswa
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiInterface {
    @GET("mahasiswa.php")
    suspend fun getMahasiswa(): Response<ApiResponse<List<Mahasiswa>>>

    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(
        @Query("search") keyword: String
    ): Response<ApiResponse<List<Mahasiswa>>>

    @GET("mahasiswa.php")
    suspend fun getMahasiswaById(
        @Query("id") id: String
    ): Response<ApiResponse<Mahasiswa>>

    @POST("mahasiswa.php")
    suspend fun addMahasiswa(
        @Body fields: Map<String, String>
    ): Response<ApiResponse<JsonObject>>

    @PUT("mahasiswa.php")
    suspend fun updateMahasiswa(
        @Query("id") id: String,
        @Body fields: Map<String, String>
    ): Response<ApiResponse<JsonObject>>

    @DELETE("mahasiswa.php")
    suspend fun deleteMahasiswa(
        @Query("id") id: String
    ): Response<ApiResponse<JsonObject>>
}
