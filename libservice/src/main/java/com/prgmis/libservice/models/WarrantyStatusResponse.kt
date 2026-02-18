package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class WarrantyStatusResponse (
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val status: List<WarrantyStatus>
)

data class WarrantyStatus(
    @SerializedName("WacId")
    val id: String,
    @SerializedName("WaName")
    val name: String
)