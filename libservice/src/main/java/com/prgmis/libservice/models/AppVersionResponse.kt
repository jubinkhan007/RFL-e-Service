package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class AppVersionResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val appVersions: List<AppVersion>
)

data class AppVersion(
    @SerializedName("AVAILABLE_VERSION")
    val versions: String,
    @SerializedName("CODE")
    val code: Double,
    @SerializedName("IN_MAINTAIN")
    val isMaintain: Double,
    @SerializedName("NAME")
    val name: String,
    @SerializedName("UPDATE_LINK")
    val updateLink: String
)