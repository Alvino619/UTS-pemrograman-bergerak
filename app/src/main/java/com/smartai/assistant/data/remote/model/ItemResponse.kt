package com.smartai.assistant.data.remote.model

import com.google.gson.annotations.SerializedName

/** Body response GET/POST/PUT dari endpoint dummy JSONPlaceholder (`/posts`). */
data class ItemResponse(
    @SerializedName("id")     val id: Int,
    @SerializedName("userId") val userId: Int,
    @SerializedName("title")  val nama: String,
    @SerializedName("body")   val deskripsi: String
)
