package com.prgmis.libservice.models


import com.google.gson.annotations.SerializedName

data class PickupPendingResponse(
    @SerializedName("error_status")
    val errorStatus: Status,
    @SerializedName("pickupapply_model")
    val pickups: MutableList<Pickup>
)

data class Pickup(
    @SerializedName("ActualProblemId")
    val actualProblemId: Int,
    @SerializedName("AssignDate")
    val assignDate: String,
    @SerializedName("AssignZoneId")
    val assignZoneId: Int,
    @SerializedName("ContactNo")
    val contactNo: String,
    @SerializedName("CustomerName")
    val customerName: String,
    @SerializedName("DepotName")
    val depotName: String,
    @SerializedName("EntryDate")
    val entryDate: String,
    @SerializedName("FeedbackId")
    val feedbackId: Int,
    @SerializedName("Location")
    val location: String,
    @SerializedName("PSMode")
    val pSMode: String,
    @SerializedName("PSNote")
    val pSNote: String,
    @SerializedName("PrModelId")
    val prModelId: Int,
    @SerializedName("PrModelName")
    val prModelName: String,
    @SerializedName("ProblemName")
    val problemName: String,
    @SerializedName("ProductId")
    val productId: Int,
    @SerializedName("ProductName")
    val productName: String,
    @SerializedName("ProductQty")
    val productQty: Int,
    @SerializedName("Ps1stAppDate")
    val ps1stAppDate: String,
    @SerializedName("Ps1stApv")
    val ps1stApv: String,
    @SerializedName("PsApplyDate")
    val psApplyDate: String,
    @SerializedName("PsDelFrDepo")
    val psDelFrDepo: Any,
    @SerializedName("PsDepoId")
    val psDepoId: Int,
    @SerializedName("PsDepoRecDate")
    val psDepoRecDate: String,
    @SerializedName("PsFinalApv")
    val psFinalApv: Any,
    @SerializedName("PsServcRecDate")
    val psServcRecDate: Any,
    @SerializedName("PsTranToDepoDate")
    val psTranToDepoDate: Any,
    @SerializedName("PurchaseDate")
    val purchaseDate: String,
    @SerializedName("SerialNo")
    val serialNo: String,
    @SerializedName("StatusId")
    val statusId: Int,
    @SerializedName("StatusName")
    val statusName: String,
    @SerializedName("TechId1")
    val techId1: Int,
    @SerializedName("TicketID")
    val ticketId: String,
    @SerializedName("ZoneName")
    val zoneName: String
)

data class Status(
    @SerializedName("Message")
    val message: String,
    @SerializedName("Status")
    val status: Boolean
)