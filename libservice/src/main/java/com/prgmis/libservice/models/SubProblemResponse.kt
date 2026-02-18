package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class SubProblemResponse(
    @SerializedName("subproblem_name") val subProblems: List<SubProblem>
)

data class SubProblem(
    @SerializedName("Name") val name: String, @SerializedName("SubProbId") val id: String, val isChecked: Boolean = false
)