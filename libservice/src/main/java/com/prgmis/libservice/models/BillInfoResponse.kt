package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class BillInfoResponse(
    @SerializedName("Results")
    val results: Result?,
    @SerializedName("SmsData")
    val billInfo: BillInfo?
)

data class BillInfo(
    @SerializedName("Address")
    val address: String,
    @SerializedName("ContactNo")
    val customerContactNo: String,
    @SerializedName("CustomerName")
    val customerName: String,
    @SerializedName("ProblemName")
    val problemName: String?,
    @SerializedName("ProductName")
    val productName: String,
    @SerializedName("TicketId")
    val ticketId: String
)