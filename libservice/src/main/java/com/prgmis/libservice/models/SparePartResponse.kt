package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class SparePartResponse(
    @SerializedName("spare_parts") val spareParts: MutableList<SparePart>
)

data class SparePart(
    @SerializedName("Name") val name: String,
    @SerializedName("SparePartsId") val id: String,
    @SerializedName("UnitRate") val rate: Double,
    @SerializedName("Qty") var qty: Int
)
