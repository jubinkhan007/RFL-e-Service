package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class Result(
    @SerializedName("MESSAGES")
    val message: String,
    @SerializedName("ROWS")
    val rows: Int,
    @SerializedName("SUCCESS")
    val success: Boolean
)

