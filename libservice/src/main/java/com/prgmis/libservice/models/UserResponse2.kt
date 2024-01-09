package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName


data class UserResponse2(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val users: List<User>
)

data class User(
    @SerializedName("SESSION_MKS")
    val session: String,
    @SerializedName("USER_DATA")
    val userData: List<UserData>,
    @SerializedName("USER_ID")
    val userId: String,
    @SerializedName("USER_NAME")
    val userName: String,
    @SerializedName("VERSION_MKS")
    val version: String,
    @SerializedName("VERSION_SMS")
    val versionSms: String
)




