package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class ErrorStatus(
    @SerializedName("Message")
    val message: String,
    @SerializedName("Status")
    val status: Boolean
)

data class Status2(
    @SerializedName("MESSAGES")
    val message: String,
    @SerializedName("SUCCESS")
    val status: Boolean
)
