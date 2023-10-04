package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class ErrorStatus(
    @SerializedName("Message")
    val message: String,
    @SerializedName("Status")
    val status: Boolean
)