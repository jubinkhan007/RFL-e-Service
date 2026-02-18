package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class Common(
    @SerializedName("USER_ID")
    val userId: String,
    @SerializedName("VERSION_NO")
    val versionNo: String,
    @SerializedName("SF_NAME")
    val pId: String,
    @SerializedName("SF_RETN")
    val returnType: String, // 'Y' or 'N'
    @SerializedName("PARAM_LIST")
    val data: MutableList<Data>
)

data class Common2(
    @SerializedName("SF_NAME")
    val pId: String,
    @SerializedName("SF_RETN")
    val returnType: String, // 'Y' or 'N'
    @SerializedName("PARAM_LIST")
    val data: MutableList<Data>
)

data class Data(
    @SerializedName("TEXT")
    val key: String,
    @SerializedName("VALUE")
    val value: String
)

