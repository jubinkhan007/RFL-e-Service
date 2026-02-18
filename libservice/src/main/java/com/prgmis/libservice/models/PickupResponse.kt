package com.prgmis.libservice.models

import com.google.gson.annotations.SerializedName

data class PickupResponse(
    @SerializedName("error_status")
    val errorStatus: ErrorStatus,
    @SerializedName("pickup_list")
    val pickups: MutableList<Pickup2>
)

data class Pickup2(
    @SerializedName("Address")
    val address: String,
    @SerializedName("ContactNo")
    val contactNo: String,
    @SerializedName("CustomerName")
    val customerName: String,
    @SerializedName("ModelName")
    val modelName: String,
    @SerializedName("ProblemName")
    val problemName: String,
    @SerializedName("ProductName")
    val productName: String,
    @SerializedName("PurchaseDate")
    val purchaseDate: String,
    @SerializedName("SerialNo")
    val serialNo: String,
    @SerializedName("TicketId")
    val ticketId: String,
    @SerializedName("FeedbackId")
    val feedbackId: String
)