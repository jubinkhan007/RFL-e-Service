package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class OtherPartResponse(
    @SerializedName("otherspare_parts") val otherParts: MutableList<OtherPart>
)

data class OtherPart(
    @SerializedName("Name") val name: String,
    @SerializedName("Id") val id: String,
    @SerializedName("UnitRate") val rate: Double,
    @SerializedName("Qty") var qty: Int
)