package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class DepotResponse(
    /*@SerializedName("depot_name")
    val depots: MutableList<DepotName>,*/
    @SerializedName("unsolve_count")
    val unSolveCount: Int,
    @SerializedName("pendingunsolve_count")
    val pendingCount: Int = 0,
    @SerializedName("solve_count")
    val solveCount: Int = 0,
    @SerializedName("pendingpickup_count")
    val pickupPendingCount: Int = 0,
    val link: String?
)

/*
data class DepotName(
    @SerializedName("Id")
    val id: Int,
    @SerializedName("Name")
    val name: String
)*/
