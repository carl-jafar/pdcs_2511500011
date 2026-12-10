package com.a2511500011.mahasiswa.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("status")
    val status: Boolean,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("data")
    val data: T? = null
)

data class Mahasiswa(
    @SerializedName("id")
    val id: String,
    @SerializedName("nama")
    val nama: String,
    @SerializedName("nim")
    val nim: String,
    @SerializedName("jurusan")
    val jurusan: String?,
    @SerializedName("jurusan_id")
    val jurusanId: String? = null
)
