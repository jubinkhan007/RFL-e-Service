package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class ComplainTypeResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val types: List<ComplainType>
)

data class ComplainType(
    @SerializedName("CTypeId")
    val id: String,
    @SerializedName("ComTypeName")
    val name: String
)