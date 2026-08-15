package com.smartai.assistant.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Body request untuk POST/PUT ke endpoint dummy JSONPlaceholder (`/posts`).
 *
 * JSONPlaceholder memakai skema title/body, dipetakan ke domain
 * [com.smartai.assistant.ui.demo.DemoItem] sebagai nama/deskripsi. Kolom
 * `tanggal` tidak dikirim karena JSONPlaceholder tidak punya kolom itu.
 */
data class ItemRequest(
    @SerializedName("userId") val userId: Int = 1,
    @SerializedName("title")  val nama: String,
    @SerializedName("body")   val deskripsi: String
)
