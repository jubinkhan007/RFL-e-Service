package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class ProblemResponse(
    @SerializedName("problem_name")
    val problems: MutableList<Problem>
)

data class Problem(
    @SerializedName("problemId")
    val id: String,
    @SerializedName("problemName")
    val name: String
)