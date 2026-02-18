package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class TaskStatusResponse(
    @SerializedName("Result")
    val result: Result,
    @SerializedName("Table")
    val status: List<TaskStatus>
)

data class TaskStatus(
    @SerializedName("StatusId")
    val id: String,
    @SerializedName("StatusName")
    val name: String
)